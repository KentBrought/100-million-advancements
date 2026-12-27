# How 100 million unlocks fit in one world

[Player wiki](Home.md) / Catalog

The first 320,000 entries use individual advancements. Try looking at a cow through a spyglass, then taking one for a boat ride. The remaining entries combine actions, items and blocks. Each combination has its own progress bit.

| Family | Calculation | Total |
|---|---|---:|
| Base entries | 320,000 | 320,000 |
| Hand pairs | 60 actions × 1,000 main-hand choices × 1,000 offhand choices | 60,000,000 |
| Stations | 40 actions × 31 floors × 32 neighboring blocks × 1,000 offhand choices | 39,680,000 |

**Pairs.** Read the tooltip from top to bottom. Equip the main-hand item, put the second item in your offhand and perform the action. Swapping hands changes the pairing.

**Stations.** Stand on the specified floor. Place the requested block one block east at foot level and equip the offhand item. East means positive X, regardless of which way you face. Perform the requested action in that position.

<details>
<summary>Finale spoilers</summary>

1. Reach a default world border in each dimension.
2. After all three, glide at or above Y 12,000 in the Overworld.
3. Get credit for killing a Wither while grounded at Overworld X 0, Z 0.

</details>

## Under the hood

The generator also writes 109 internal event advancements. These never add to the displayed total. The mod reconstructs combination titles and icons from the same ordered data the generator uses. Changing that order can change what an old save’s bits mean. Read [save compatibility](../testing.md) before editing the catalog.
