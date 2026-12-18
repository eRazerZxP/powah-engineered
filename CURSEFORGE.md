# Powah: Engineered

**Take your power generation and item automation to the next level!**

Powah: Engineered is an addon for [Powah! (Rearchitected)](https://www.curseforge.com/minecraft/mc-mods/powah-rearchitected) that expands and improves some of its core mechanics. Make your reactor management more challenging with coolant consumption and nuclear waste, while enjoying a fully functional GUI for the Energizing Orb with advanced automation features.

Designed to give Powah a little more depth, more meaningful resource management, and better automation possibilities.

**Minecraft:** 1.21.1  
**Mod Loader:** NeoForge  
**Required:** Powah! (Rearchitected)  
**Optional Integrations:** JEI, Jade, Mekanism

*This is an unofficial addon and is not affiliated with, endorsed by, or associated with the Powah development team.*

---

## Reactor – More Than Just Power Generation

Running a reactor now requires more attention and resource management. Keep an eye on your coolant supply to ensure continuous power generation.

- **Coolant Consumption:** Reactors consume coolant while running. The hotter the reactor gets, the more coolant it uses.
- **Expanded Coolant Storage:** The coolant tank has been increased from 1,000 mB to 64,000 mB.
- **Automatic Shutdown:** Optionally shut down the reactor when its coolant supply runs out.
- **Reactor Status:** Sneak + right-click with an empty hand to display detailed reactor information directly in chat.

## Nuclear Waste – Handle With Care

*Requires Mekanism. Disabled by default.*

Power generation comes with a cost. When enabled, reactors produce Mekanism's **Spent Nuclear Waste** while burning fuel.

- **Waste Production:** Running the reactor generates Spent Nuclear Waste.
- **Dedicated Waste Tank:** The reactor GUI automatically adapts and displays an additional waste tank.
- **Waste Management:** A full waste tank automatically shuts down the reactor.
- **Automation Support:** Compatible with Mekanism's chemical transport system. Waste can be automatically output into adjacent tubes and tanks, or extracted directly from any reactor block.

Don't forget to manage your waste, or your reactor won't be running for long!

## Energizing Orb – Finally, a Proper GUI!

The Energizing Orb receives a completely new GUI, designed to fit seamlessly into Powah's existing visual style while adding features that make automation much easier.

- **Full Inventory GUI:** Insert and retrieve items, with full shift-click support.
- **Side Configuration:** Configure each side individually for automation:
    - **Rec/Ext:** Receive and extract.
    - **Extract:** Output only.
    - **Receive:** Input only.
    - **Off:** Disable interaction.
- **Batch Processing:** Process up to 64 items per slot, one after another.
- **Item Filters:** Lock individual input slots to specific items. Enable filtering and drag items from JEI into the slots, or right-click a slot while holding an item.
- **Recipe Preview:** Filtered input slots display the expected recipe result.
- **Automatic Export:** Completed items are automatically pushed into adjacent inventories.
- **JEI Integration:** Browse available recipes by clicking the progress bar and fill the Energizing Orb directly using JEI's "+" button.

Whether you prefer manual crafting or fully automated production lines, the new Energizing Orb GUI has you covered.

## Jade Integration

Get important machine information without opening its GUI.

**Reactor:**
- Current reactor status.
- Reason for shutdown, if applicable.
- Coolant consumption.
- Nuclear waste information.

**Energizing Orb:**
- Currently processing recipe.
- Crafting progress.
- Batch mode status.
- Side configuration of the inspected side.

## Configuration

Want a different experience? No problem!

Almost every feature can be customized through:

`serverconfig/powahengineered-server.toml`

Available settings include:
- Coolant consumption and tank capacity.
- Nuclear waste production and storage.
- Individual feature toggles.
- Reactor shutdown behavior.

Customize the experience to fit your modpack and playstyle.

## Modpack Usage

**Feel free to include Powah: Engineered in any modpack!**

No permission or prior request is necessary. The mod was originally developed for my own custom modpack, so making it available for others to use was a natural next step.

## License

**MIT License**

You are free to use, modify, distribute, and copy the source code, including incorporating it into your own mods.

## Source Code & Issues

[GitHub – Powah: Engineered](https://github.com/eRazerZxP/powah-engineered)

Found a bug or have a suggestion? Feel free to open an issue on GitHub!

---

Made by **eRazerZxP** with AI (Claude by Anthropic)