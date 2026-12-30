# Authored diamond equipment

A server pack can supply `config/tyr_economy/diamond_stock.json`. Economy reads the file at server startup. Without a file, existing standalone equipment generation continues. The file supplies builds only. The existing marked Q Shop tab, currency, ordinary iron inventory and food policy stay separate.

Schema 1 requires a `schema` integer and a `slots` object with exactly seven keys. Use `sword`, `axe`, `pickaxe`, `helmet`, `chestplate`, `leggings` and `boots`. Each value is a nonempty array of alternatives for the corresponding vanilla diamond item. A single sword alternative looks like this.

```json
{
  "name": "The Watch",
  "multiplier": 2,
  "enchantments": {
    "minecraft:sharpness": 3,
    "minecraft:unbreaking": 2,
    "minecraft:knockback": 1
  }
}
```

Use distinct names and builds within a slot. Specify all enchantment IDs with namespaces and positive integer levels. Choose an appraisal multiplier of 2 or 4. Economy quotes the base item using that band, the live coin value and the existing purchase efficiency. The pack decides how many variants to author, their relative value, progression access and whether each effect works without extra configuration. Registry membership alone cannot establish those gameplay conditions.

The server preflights every alternative, including future weeks. It checks item support, native level limits, pairwise compatibility, exact applied levels and the Q Shop stack round trip. Unconfigured `ars_nouveau:reactive` is rejected. A broken catalog never falls back to random gear. Invalid data or an invalid selected quote withdraws only the managed diamond offers. Check the server error, fix the file and restart. A tab containing manual entries remains untouched.

Each slot has a stable world-seeded order. All alternatives appear once before the slot repeats. Seven played days advance one position. Restocking keeps the existing ten-second empty-tab interval during play. Matching persisted offers survive a restart. A changed file or a prior generated snapshot with matching offer IDs is checked against the expected components and price. Q Shop displays the named stack it sells.

For a separately authorized server and client test, check the seven previews against purchased items, a single matching debit, unchanged iron stock and identical offers after reconnect and restart. Cross a weekly boundary with two viewers and check the restocking interval. Test an unsupported future alternative in a disposable copy and confirm unrelated tabs remain available.
