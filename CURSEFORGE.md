# Powah: Engineered

**An addon for Powah that makes the reactor more demanding and gives the Energizing Orb a proper GUI.**

Minecraft 1.21.1 · NeoForge · Requires Powah! (Rearchitected) · Optional: JEI, Jade, Mekanism

*Unofficial addon, not affiliated with or endorsed by the Powah team.*

*Made with AI assistance: this mod was created by eRazerZxP with the help of AI (Claude by Anthropic).*

---

## ⚛ Reactor

- **Coolant is consumed** while the reactor runs. Hotter reactors use more.
- **64,000 mB coolant tank** instead of 1,000 mB.
- Optional: the reactor **shuts down** when it runs out of coolant.
- **Sneak + right-click** with an empty hand shows the reactor status in chat.

## ☢ Nuclear waste (with Mekanism, off by default)

- Burning fuel produces Mekanism's **Spent Nuclear Waste**.
- The reactor GUI adapts automatically and shows a dedicated waste tank.
- A full waste tank **stops the reactor**, so you need to pipe the waste away.
- Works with Mekanism tubes: auto-output to adjacent tubes/tanks, or pull from any reactor block.

## 🔮 Energizing Orb

- **Proper GUI** in Powah's style: put items in, take them out, shift-click.
- **Side configuration** for pipes and hoppers, just like Powah's energy cells: Rec/Ext, Extract, Receive or Off per side.
- **Batch mode:** up to 64 items per slot, processed one after another.
- **Filter:** switch it on and drag items from JEI onto the input slots (or right-click a slot with the item in hand) to lock each slot to exactly one item, ideal for automation. The output previews the recipe result.
- **Auto export:** finished items are pushed into adjacent inventories like a hopper.
- **JEI:** click the progress bar to see recipes, and fill the orb with JEI's "+" button.

## 🔍 Jade

- Reactor: status (and why it stopped), coolant usage and waste tank at a glance.
- Energizing Orb: current recipe, progress, batch mode and the mode of the side you are looking at.

---

## Configuration

Everything is configurable in `serverconfig/powahengineered-server.toml`: coolant usage, tank sizes, waste production, and each feature can be turned off.

## Modpacks

You may use this mod in **any modpack**, no need to ask. It was originally developed for my own custom modpack.

## License

MIT: everyone may use, modify and copy the code, including into their own mods. Just keep the copyright and license notice.

## Source & issues

GitHub: https://github.com/eRazerZxP/powah-engineered
