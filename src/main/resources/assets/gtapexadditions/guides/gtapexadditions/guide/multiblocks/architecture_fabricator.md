---
navigation:
  title: "Architecture Fabricator"
  parent: multiblocks/multiblocks-index.md
  position: 104
  icon: gtapexadditions:architecture_fabricator
categories:
- automation
item_ids:
- gtapexadditions:architecture_fabricator
---

# Architecture Fabricator

<Multiblock id="gtapexadditions:architecture_fabricator" />

**Tier:** IV · **Kind:** Automation · **From:** GTAA (numbers from GT++'s Amazon Warehousing Depot)

Mass-produces RE:Architecture Craft shapes and Chipped block variants. Pick the target in the controller: a shape (the same ratios as the sawbench) or a Chipped variant. It cuts every block in its input buses, ME Stocking Input Buses included. An ME Pattern Buffer works too: each pattern makes the shape, Face Panel or variant it outputs, whatever the controller's target.

16 parallels per voltage tier, +100% speed per Item Pipe Casing tier, 75% EU. Needs RE:Architecture Craft (its sawbenches are part of the structure).

It is built as three fluted, twisting needle spires (58, 50 and 43 blocks high) round a domed workshop, on a round
plaza 37 blocks across:

- the **plaza**: a two-step deck of Solid Steel Machine Casings with a ring of lights and lamp posts; the hatches and
  buses go anywhere on the deck (input and output bus, energy hatch, maintenance);
- the **spires**: fins of Clean Stainless Steel Casings over grooves of Solid Steel Machine Casings, twisting as they
  rise, with light strips in the grooves and a Tungstensteel frame needle with a light on each tip;
- the **workshop** in the middle: Clean Stainless walls with a glass band and Robust Tungstensteel rings, a Frost Proof
  dome, the controller in its front wall between Supply Depot Casings; inside, four RE:Architecture Craft
  **sawbenches** round a ring of **Item Pipe Casings** (all one tier; the tier sets the speed) on a Titanium Gearbox;
- **lights**: any full block that gives light (sea lanterns, glowstone, froglights, lit lamps).

The inside of the spires and the workshop is free space. The Multiblock Configurator builds the whole thing from your
inventory or an ME system.

## The screen

The controller opens a drafting sheet instead of GregTech's usual panel:

- **Catalogue** (left): a tab per sawbench page plus a Chipped tab. The shapes are drawn in the block the machine is
  about to cut. Click one to make it, right-click the picked one to clear it. The search line (click it or press
  Ctrl+F) looks through every page; Enter on a single match picks it. The scroll wheel scrolls the grid, or flips the
  tabs over the tab row.
- **Elevation** (right): the picked shape turning in that material. Drag it to turn it by hand. Under it: the sawbench
  ratio, the block it uses and how many shapes a second the machine makes right now.
- **Status strip**: what it is doing, the recipe and the time left, or why it waits.
- **Buttons**: power (P), voiding (V), batch (B), statistics (S), hatches and buses (H); the spec card shows the
  voltage, parallels, column tier and speed.

## Recipe viewer and patterns

JEI (and NEI Rewrite) and EMI have an Architecture Fabricator page per shape: about 117 pages instead of a recipe for
every block and shape. JEI's pages cycle through common blocks, input and output in step, so looking up the uses of a
block shows its shapes. Any other block works the same way, like AE2's facades: look up its uses in JEI or NEI and
its shapes show up, made only for that lookup, and looking up a shape shows the page that makes it. Nothing is added to
the item list or the game's recipes. Move a page into an AE2 Pattern Encoding Terminal to encode the shape in the block shown, or
put any other block in the pattern: in an ME Pattern Buffer each pattern makes its own output from the block it gets.

Servers that turn GTAA's screens off (`gui.gtnhScreens = OFF`) get GregTech's panel with a Target tab instead.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Controller recipe

<GTRecipesFor id="gtapexadditions:architecture_fabricator" limit="1" fallbackText="See JEI for the controller recipe." />
