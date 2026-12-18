# Powah: Engineered

An addon for [Powah](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected) on **Minecraft 1.21.1 (NeoForge)** that makes the reactor more demanding and gives the Energizing Orb a proper GUI.

> **Unofficial addon.** Not affiliated with or endorsed by the Powah team.
>
> **Made with AI assistance.** This mod was created by eRazerZxP with the help of AI (Claude by Anthropic).

Everything is done with mixins into Powah. The addon adds no new blocks and works in existing worlds.

## Features

### Reactor

- **Coolant is consumed.** In vanilla Powah the coolant in the reactor never runs out. With Powah: Engineered the reactor drains
  `base + temperature × factor` mB per second while it is running (default: 10 mB + 0.1 mB per °C).
  If the tank runs dry, the usual Powah rule applies: the reactor gets hot and inefficient. Optionally it can shut down completely instead.
- **Bigger coolant tank:** 64,000 mB instead of 1,000 mB.
- **Fixed coolant formula:** in Powah a cold coolant fluid (registered with a negative temperature in the `powah:fluid_coolant` data map) and a solid coolant cancelled each other out. Now they add up: the target temperature is divided by `|fluid| + |solid coolant| + 1`. With water (0) nothing changes.
- **Status in chat:** sneak + right-click the reactor with an empty hand.

### Nuclear waste (optional, requires Mekanism, off by default)

Enable it with `mekanism_waste.enabled = true` in the server config.

- Burning fuel produces Mekanism's **Spent Nuclear Waste** (default 0.5 mB per fuel unit).
- The reactor GUI adapts: the water tank moves into its own panel next to the FE storage, and the waste tank takes its old place.
- The reactor shuts down when the waste tank is full (default 64,000 mB).
- Waste is pushed into adjacent Mekanism tubes or tanks automatically, and tubes can pull it from any reactor block. Nothing can be pumped in.
- Spent Nuclear Waste is an end product in Mekanism. Store it in a Radioactive Waste Barrel, where it slowly decays.

Without Mekanism, or with the option disabled, no waste is produced and the GUI looks exactly like Powah's.

### Energizing Orb

Right-click the orb to open its GUI. Holding Powah's wrench keeps the normal wrench behaviour.

- **Inputs and output:** 6 input slots, a progress bar and a large output slot. Items can be put in and taken out freely, shift-click included.
- **Side configuration:** the side cross on the right works like on Powah's energy cells. Each click cycles through
  Rec/Ext → Extract → Receive → Off, with the same labels and icons as Powah. The button above it changes all sides at once.
- **Batch mode** (left, styled like the reactor's gen-mode button): each input slot holds up to 64 items.
  The orb processes one set after another and stacks the result.
  - An item that is already in one slot is not spread into other empty slots, so a pipe never breaks a recipe by filling all 6 slots.
- **Filter** (second button on the left, funnel icon): while it is on, lock each input slot to exactly one item: drag the item from JEI onto the slot, or right-click the slot while holding the item (it stays on your cursor, nothing is placed). Pipes, hoppers, shift-click and your hand then always put that item into its slot, in every mode. Filtered slots show the item greyed out with a blue corner, and if the filters form a valid energizing recipe, the empty output shows its result as a ghost item. If a recipe needs the same item in several slots, give those slots the same filter: pipes then fill the one with the fewest items first. Click an empty filtered slot to remove its filter. Switching the button off hides the filters and every slot takes anything again; the filters are kept and come back when you switch it on.
- **Auto export** (third button on the left, orange arrow = on): pushes finished items into adjacent inventories on Extract or Rec/Ext sides, like a hopper. Default: up to 64 items every 8 ticks (configurable).
- **Settings stay on the item:** a broken orb keeps batch mode, filter mode, filters, auto export and side configuration when you place it again. Orbs with default settings still stack.
- **Progress is kept** as long as the current recipe still matches: refilling inputs, taking out spare items, pipes pulling from the output or auto export never interrupt a running cycle. (Vanilla Powah resets the progress on every slot change.)
- **JEI:** click the progress bar to see all energizing recipes. JEI's "+" button moves the ingredients straight from your inventory into the orb.

### Jade

Looking at a block with Jade installed shows:

- **Reactor** (core or casing): status (running, idle, stopped and why), current coolant usage and, if enabled, the waste tank.
- **Energizing Orb:** the item being made, progress, batch mode, filter, auto export, number of filtered slots and the I/O mode of the side you are looking at.

Both can be toggled in Jade's plugin settings.

Each cycle consumes exactly one item per input slot instead of clearing all slots like vanilla Powah. Outside batch mode this changes nothing in practice.

## Requirements

| Mod | Required | Version |
|---|---|---|
| NeoForge | yes | 21.1.x |
| Powah! (Rearchitected) | yes | 6.2.x |
| JEI | optional | 19.x |
| Jade | optional | 15.x |
| Mekanism | optional | 10.7.x |

Needed on **both client and server**.

## Configuration

`<world>/serverconfig/powahengineered-server.toml`. Every option has a comment in the file.

| Section | Options |
|---|---|
| `coolant` | `tankCapacity`, `enabled`, `baseDrainPerSecond`, `drainPerDegreePerSecond`, `shutdownWithoutCoolant` |
| `mekanism_waste` | `enabled` (default `false`), `tankCapacity`, `wastePerFuel`, `autoEject`, `ejectPerSecond` |
| `energizing_orb` | `enabled`, `exportInterval`, `exportAmount` |

## Building

Requires Java 21.

```bash
./gradlew build
```

The jar ends up in `build/libs/`. `./gradlew runClient` starts a dev client with Powah and JEI.
To test with Mekanism, uncomment the `runtimeOnly` Mekanism line in `build.gradle`.

## How it works

- `mixin/ReactorTileMixin` and `ReactorLogic`: coolant, tank size, waste production and shutdown.
- `compat/mekanism/`: everything Mekanism-related. `MekanismCompat` contains no Mekanism classes, the rest is only loaded when Mekanism is present. Compiled against the Mekanism API only.
- `mixin/client/ReactorScreenMixin`: the adaptive reactor GUI. Waste amounts are synced with Powah's own block sync.
- `mixin/EnergizingOrbTileMixin`, `orb/`, `client/OrbScreen`, `compat/jei/`: Energizing Orb GUI, side configuration, batch mode and JEI.
- `compat/jade/`: Jade tooltips for the reactor and the orb.
- Extra data is stored as NeoForge data attachments on Powah's block entities.
- The orb GUI texture is generated by `tools/make_gui_texture.py` (original artwork in Powah's style). Button textures are Powah's own, loaded from Powah at runtime.

## Modpacks

You may use this mod in **any modpack**, no need to ask. It was originally developed for my own custom modpack.

## License

MIT, see [LICENSE](LICENSE). In short: **everyone may use, modify and copy this code, including into their own mods**, also commercially. The only condition is to keep the copyright and license notice.

Powah is © its authors and licensed under LGPL-3.0. Powah: Engineered contains no code or assets from Powah, JEI, Jade or Mekanism.
