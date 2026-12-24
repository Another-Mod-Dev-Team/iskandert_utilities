---
navigation:
  title: Shadow's Monocle
  icon: iska_utils:shadows_monocle
  parent: hubs/artifacts.md
  position: 20
item_ids:
  - iska_utils:shadows_monocle
categories:
    - Artifacts
---
# Shadow's Monocle

<ItemImage id="iska_utils:shadows_monocle" />

## What it does

An **arcane artifact** worn in a **Curios slot** (rendered on the player model when equipped).

- Saves you from **lethal damage only**: when a hit would kill you (your health is lower than or equal to the incoming damage), the damage is **fully negated** and you survive with your current health.
- Non-lethal hits are ignored: the monocle does nothing for them.
- Like all arcane artifacts, it only works while **equipped in its Curios slot** — held in hands or kept in the inventory it has no effect.

## Recharge

After a save the monocle needs a **grace window** of consecutive **time without taking any damage** to recharge. **Any damage taken resets the timer** — even reduced or partially negated damage. While recharging the monocle is inert.

## How to obtain

- Sometimes found inside <ItemImage id="iska_utils:suspicious_delivery" /> **Suspicious Delivery** parcels.
- Can be recycled into **three** <ItemImage id="iska_utils:drop_of_entropy" /> **Drops of Entropy** at a crafting table or **Factory**, like other delivery artifacts.

## Note

Artifact classification is **data-driven**: membership of the arcane artifact set comes from the item tag `#iska_utils:arcane_artifacts` (default members ship with the mod). Packmakers can extend or override the tag with a datapack.
