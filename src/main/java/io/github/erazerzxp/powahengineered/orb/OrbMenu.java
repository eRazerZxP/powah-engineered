package io.github.erazerzxp.powahengineered.orb;

import io.github.erazerzxp.powahengineered.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.lib.logistics.energy.Energy;

import javax.annotation.Nullable;

public class OrbMenu extends AbstractContainerMenu implements OrbView {
    // ContainerData layout (values are sent as shorts, so item ids are split into 2 parts)
    public static final int DATA_BATCH = 0;
    public static final int DATA_SIDES = 1;   // 1..6
    public static final int DATA_STORED = 7;    // 7..10: stored FE (4 x 15 bits)
    public static final int DATA_CAPACITY = 11; // 11..14: FE required for the current recipe
    public static final int DATA_FILTERS = 15;     // 15..26: active filter item id per slot, lo/hi
    public static final int DATA_FILTER_MODE = 27; // filter mode on/off
    public static final int DATA_EXPORT = 28;      // auto export on/off
    public static final int DATA_FILTER_RESULT = 29; // 29..30: item id of the recipe the filters form, lo/hi
    public static final int DATA_IMPORT = 31;      // auto import on/off
    public static final int DATA_COUNT = 32;

    // Button ids for clickMenuButton (no custom network packet needed)
    public static final int BTN_BATCH = 0;
    public static final int BTN_FILTER_MODE = 1;
    public static final int BTN_EXPORT = 2;
    public static final int BTN_IMPORT = 3;
    public static final int BTN_SIDE = 10; // + Direction#get3DDataValue
    public static final int BTN_SIDE_ALL = 20;

    public static final int ORB_SLOTS = 7;       // menu slots 0..5 = inputs, 6 = output
    public static final int PLAYER_START = ORB_SLOTS;
    private static final int PLAYER_END = PLAYER_START + 36;

    private final Container orb;
    private final ContainerData data;
    private final BlockPos pos;
    @Nullable private final EnergizingOrbTile tile;

    /** Client: the initial state arrives with the open packet so nothing visibly pops in. */
    public OrbMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        // same order as writeOpenData (Java evaluates arguments left to right)
        this(id, playerInv, readItems(buf), readData(buf), buf.readBlockPos(), null);
    }

    /** Server: writes slot contents, all GUI data and the position into the open packet. */
    public static void writeOpenData(EnergizingOrbTile tile, RegistryFriendlyByteBuf buf) {
        for (int i = 0; i < ORB_SLOTS; i++) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, tile.getInventory().getStackInSlot(i));
        }
        ServerData data = new ServerData(tile);
        for (int i = 0; i < DATA_COUNT; i++) buf.writeVarInt(data.get(i));
        buf.writeBlockPos(tile.getBlockPos());
    }

    private static Container readItems(RegistryFriendlyByteBuf buf) {
        SimpleContainer container = new SimpleContainer(ORB_SLOTS);
        for (int i = 0; i < ORB_SLOTS; i++) container.setItem(i, ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        return container;
    }

    private static ContainerData readData(RegistryFriendlyByteBuf buf) {
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        for (int i = 0; i < DATA_COUNT; i++) data.set(i, buf.readVarInt());
        return data;
    }

    /** Server */
    public OrbMenu(int id, Inventory playerInv, EnergizingOrbTile tile) {
        this(id, playerInv, new OrbContainer(tile), new ServerData(tile), tile.getBlockPos(), tile);
    }

    private OrbMenu(int id, Inventory playerInv, Container orb, ContainerData data, BlockPos pos, @Nullable EnergizingOrbTile tile) {
        super(ModMenus.ENERGIZING_ORB.get(), id);
        checkContainerSize(orb, ORB_SLOTS);
        checkContainerDataCount(data, DATA_COUNT);
        this.orb = orb;
        this.data = data;
        this.pos = pos;
        this.tile = tile;

        for (int i = 0; i < 6; i++) {
            addSlot(new InputSlot(orb, i + 1, 30 + (i % 3) * 18, 19 + (i / 3) * 18));
        }
        addSlot(new OutputSlot(orb, OrbLogic.OUTPUT, 129, 29));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    // ------------------------------------------------------------------ OrbView (Client + Server)

    @Override
    public ItemStack stack(int slot) {
        return orb.getItem(slot);
    }

    /** Active filter of inventory slot 1-6 (AIR if none or filter mode is off). */
    @Override
    public Item filter(int slot) {
        if (slot < OrbLogic.FIRST_INPUT || slot > OrbLogic.LAST_INPUT) return Items.AIR;
        int base = DATA_FILTERS + (slot - 1) * 2;
        int id = (data.get(base) & 0x7FFF) | ((data.get(base + 1) & 0x7FFF) << 15);
        return BuiltInRegistries.ITEM.byId(id);
    }

    /** @param slot inventory slot 1-6 */
    public boolean hasFilter(int slot) {
        return filter(slot) != Items.AIR;
    }

    @Override
    public boolean batch() {
        return data.get(DATA_BATCH) != 0;
    }

    public boolean autoExport() {
        return data.get(DATA_EXPORT) != 0;
    }

    public boolean autoImport() {
        return data.get(DATA_IMPORT) != 0;
    }

    /** Server: called by the network payload when a JEI ghost item is dropped on (or removed from) a slot. */
    public void setFilter(int slot, ItemStack stack) {
        if (tile != null) OrbLogic.setFilter(tile, slot, stack);
    }

    /** Result of the recipe the filters form, shown as a ghost item in the output (AIR = none). */
    public Item filterResult() {
        int id = (data.get(DATA_FILTER_RESULT) & 0x7FFF) | ((data.get(DATA_FILTER_RESULT + 1) & 0x7FFF) << 15);
        return BuiltInRegistries.ITEM.byId(id);
    }

    public boolean filterMode() {
        return data.get(DATA_FILTER_MODE) != 0;
    }

    public SideMode side(Direction dir) {
        return SideMode.byId(data.get(DATA_SIDES + dir.get3DDataValue()));
    }

    public long storedEnergy() {
        return readLong(DATA_STORED);
    }

    public long requiredEnergy() {
        return readLong(DATA_CAPACITY);
    }

    /** Progress of the current cycle, 0..1 */
    public float progress() {
        long cap = requiredEnergy();
        return cap > 0 ? Math.min(1f, (float) ((double) storedEnergy() / cap)) : 0f;
    }

    private long readLong(int base) {
        long v = 0;
        for (int i = 0; i < 4; i++) v |= ((long) (data.get(base + i) & 0x7FFF)) << (15 * i);
        return v;
    }

    private static int longPart(long value, int part) {
        return (int) ((value >>> (15 * part)) & 0x7FFF);
    }

    // ------------------------------------------------------------------ Buttons

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (tile == null) return false;
        Level level = tile.getLevel();
        OrbSettings s = OrbLogic.settings(tile);

        if (id == BTN_BATCH) {
            OrbLogic.setSettings(tile, s.withBatch(!s.batch()));
        } else if (id == BTN_FILTER_MODE) {
            OrbLogic.setSettings(tile, s.withFilterMode(!s.filterMode()));
        } else if (id == BTN_EXPORT) {
            OrbLogic.setSettings(tile, s.withAutoExport(!s.autoExport()));
        } else if (id == BTN_IMPORT) {
            OrbLogic.setSettings(tile, s.withAutoImport(!s.autoImport()));
        } else if (id >= BTN_SIDE && id < BTN_SIDE + 6) {
            Direction dir = Direction.from3DDataValue(id - BTN_SIDE);
            OrbLogic.setSettings(tile, s.withSide(dir, s.side(dir).next()));
        } else if (id == BTN_SIDE_ALL) {
            SideMode next = s.side(Direction.UP).next();
            for (Direction dir : Direction.values()) s = s.withSide(dir, next);
            OrbLogic.setSettings(tile, s);
        } else {
            return false;
        }
        if (level != null) level.invalidateCapabilities(pos);
        return true;
    }

    // ------------------------------------------------------------------ Shift-click

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < ORB_SLOTS) {
            if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) return ItemStack.EMPTY;
        } else if (!moveIntoOrb(stack)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    /** Distributes items with the same rules as pipes so recipes don't break by spreading over all slots. */
    private boolean moveIntoOrb(ItemStack stack) {
        boolean moved = false;
        while (!stack.isEmpty()) {
            int target = -1;
            int accept = 0;
            for (int s = OrbLogic.FIRST_INPUT; s <= OrbLogic.LAST_INPUT; s++) {
                accept = OrbLogic.acceptAmount(this, s, stack);
                if (accept > 0) { target = s; break; }
            }
            if (target < 0) break;
            int n = Math.min(accept, stack.getCount());
            Slot menuSlot = slots.get(target - 1);
            ItemStack current = menuSlot.getItem();
            menuSlot.setByPlayer(current.isEmpty() ? stack.copyWithCount(n) : current.copyWithCount(current.getCount() + n));
            stack.shrink(n);
            moved = true;
            if (!batch()) break; // normal mode: 1 item per shift-click, like right-clicking in Powah
        }
        return moved;
    }

    @Override
    public boolean stillValid(Player player) {
        return orb.stillValid(player);
    }

    // ------------------------------------------------------------------ Slots

    private class InputSlot extends Slot {
        InputSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            ItemStack current = getItem();
            Item filter = filter(getContainerSlot());
            if (filter != Items.AIR && filter != stack.getItem()) return false; // filtered slot: only its item
            if (batch()) return current.isEmpty() || ItemStack.isSameItemSameComponents(current, stack);
            return current.isEmpty() && orb.getItem(OrbLogic.OUTPUT).isEmpty();
        }

        @Override
        public int getMaxStackSize() {
            return batch() ? OrbLogic.BATCH_LIMIT : 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return Math.min(getMaxStackSize(), stack.getMaxStackSize());
        }
    }

    private static class OutputSlot extends Slot {
        OutputSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    // ------------------------------------------------------------------ Server data

    private static class ServerData implements ContainerData {
        private final EnergizingOrbTile tile;
        // cache: the recipe lookup only runs again when the filters change
        private OrbSettings cachedFor;
        private int cachedResultId;

        ServerData(EnergizingOrbTile tile) {
            this.tile = tile;
        }

        private int filterResultId(OrbSettings s) {
            if (!s.equals(cachedFor)) {
                cachedFor = s;
                Level level = tile.getLevel();
                ItemStack result = level == null ? ItemStack.EMPTY : OrbLogic.filterRecipeResult(level, s);
                cachedResultId = BuiltInRegistries.ITEM.getId(result.isEmpty() ? Items.AIR : result.getItem());
            }
            return cachedResultId;
        }

        @Override
        public int get(int index) {
            OrbSettings s = OrbLogic.settings(tile);
            if (index == DATA_BATCH) return s.batch() ? 1 : 0;
            if (index == DATA_FILTER_MODE) return s.filterMode() ? 1 : 0;
            if (index == DATA_EXPORT) return s.autoExport() ? 1 : 0;
            if (index == DATA_IMPORT) return s.autoImport() ? 1 : 0;
            if (index == DATA_FILTER_RESULT) return filterResultId(s) & 0x7FFF;
            if (index == DATA_FILTER_RESULT + 1) return (filterResultId(s) >> 15) & 0x7FFF;
            if (index >= DATA_SIDES && index < DATA_SIDES + 6) {
                return s.side(Direction.from3DDataValue(index - DATA_SIDES)).ordinal();
            }
            Energy buffer = tile.getBuffer();
            if (index >= DATA_STORED && index < DATA_STORED + 4) return longPart(buffer.getStored(), index - DATA_STORED);
            if (index >= DATA_CAPACITY && index < DATA_CAPACITY + 4) return longPart(buffer.getCapacity(), index - DATA_CAPACITY);
            if (index >= DATA_FILTERS && index < DATA_FILTERS + 12) {
                int slot = (index - DATA_FILTERS) / 2 + 1;
                int id = BuiltInRegistries.ITEM.getId(s.filter(slot));
                return (index - DATA_FILTERS) % 2 == 0 ? id & 0x7FFF : (id >> 15) & 0x7FFF;
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    }
}
