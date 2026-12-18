# Changelog
# 1.1.0 - Added auto import for the Energizing Orb

## 1.0.0 – Minecraft 1.21.1 (NeoForge)

First release.

### Reactor
- Coolant is now consumed while the reactor generates power (base rate + extra per degree of temperature).
- Coolant tank holds 64,000 mB instead of 1,000 mB.
- Fixed Powah's coolant formula: cold coolant fluids and solid coolants now add up instead of cancelling each other out (no change with water).
- Optional: the reactor can shut down completely when it runs out of coolant.
- Optional Mekanism integration (off by default): burning fuel produces Spent Nuclear Waste into a dedicated tank.
  - The reactor GUI adapts: the water tank moves next to the FE storage, the waste tank takes its old place.
  - Waste is pushed into adjacent Mekanism tubes/tanks and can be extracted from any reactor block.
  - The reactor shuts down when the waste tank is full.
- Sneak + right-click the reactor with an empty hand to show its status in chat.

### Energizing Orb
- New GUI in Powah style (opened by right-clicking the orb).
- Per-side I/O configuration for pipes and hoppers (Rec/Ext, Extract, Receive, Off), using Powah's own labels and icons.
- Batch mode: up to 64 items per input slot, processed one after another.
- Filter toggle: while on, drag items from JEI onto input slots (or right-click a slot while holding an item) to lock each slot to one item (works in every mode, click to remove). If the filters form a valid recipe, the output shows the result as a ghost item. Off: filters hidden, slots accept anything.
- Auto export: pushes finished items into adjacent inventories on Extract / Rec-Ext sides, like a hopper (configurable interval and amount).
- A broken orb keeps its settings (batch, filters, auto export, sides) on the item.
- The progress of the current cycle is kept as long as the recipe still matches (refilling inputs, taking out spare items, output changes). Vanilla Powah reset it on every slot change.
- JEI: click the progress bar to see energizing recipes; recipe transfer via the "+" button.

### Jade
- Reactor tooltip: status (running/idle/stopped and why), coolant usage, waste tank.
- Energizing Orb tooltip: current recipe, progress, batch mode, filter, auto export, filtered slots, I/O mode of the looked-at side.
