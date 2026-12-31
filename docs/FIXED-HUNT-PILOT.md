# Personal hunt pilot

[Economy #52](https://github.com/Tyr-Development/Tyr-Economy/issues/52) is an opt-in source experiment for [the TMM contract workstream](https://github.com/Tyr-Development/Too-Much-Magic-Modpack/issues/365). This module ships no catalog. Targets, pricing, decree content and activation belong to the pack. No roster or release is approved here.

## Contract

The server reads `config/tyr_economy/bounties.json` at startup. Schema 1 has exactly `schema` and `offers`. Supply zero to two fixed hunt staples. Each entry requires the following fields.

| Field | Meaning |
| --- | --- |
| `id`, `target` | Unique namespaced offer and exact registered entity IDs |
| `decree` | Existing Bountiful decree ID |
| `kind`, `slot` | Exactly `hunt` and `staple` |
| `count`, `coins`, `minutes` | Integers from 1 to 1,000, 1,000,000 and 240 respectively |
| `hint` | Short source hint, up to 80 characters |

Use an empty `offers` array to retire posting while letting existing jobs finish at their original price. Removing the file disables the pilot, including payment. Marked slips stay protected at the board on the supported Bountiful build if the wallet or prey provider is absent. Keep all three providers and the empty catalog installed until outstanding assignments expire. Existing unmarked slips remain native.

## Native behavior and evidence

Minecraft 1.21.1, NeoForge 21.1.265, Java 21, Mojang names. Bountiful NeoForge 8.0.0-beta.2 verified locally against the [pack pin](https://github.com/Tyr-Development/Too-Much-Magic-Modpack/blob/a7f0d202b1b2a6ea46699697a798bb4352baf067/mods/bountiful.pw.toml) by SHA-512 and inspected with Java 21 javap. No upstream code or binaries are vendored.

* The board builds a per-viewer menu from a masked clone. Eligible players see jobs in vacant slots first. A full menu temporarily hides up to two ordinary postings for that viewer. The persistent board, its generation, existing reputation and other viewers are untouched. Reopen after changing decrees or completing a job. The server verifies the decree again at pickup. Ordinary click and successful shift-click both bind one random server-issued ticket. A full inventory cannot accept a shift-click job.
* A native `criteria` objective uses a unique entry ID outside the pool map. It has no trigger. The native entity handler compares the logic ID against its own entity type. The objective label shows the fixed wallet reward and hint, with an empty native item reward list. No operator command, item grant or additional XP. Native counters and alerts mirror the server record.
* A single bounded assignment in persisted player data holds the quote, ticket, expiry and counter. Only a matching carried slip advances. At tick end, discard cancelled or rescued deaths. Require an online survival player's killing blow via direct player attack, vanilla arrow, spectral arrow or trident. Reuse Progression’s [prey and ownership checks](https://github.com/Tyr-Development/Tyr-Progression/blob/36d9e8cb3c742a1a97eadbefd9f4b66ac292631a/src/main/java/io/github/heatwaveqc/tyr/progression/runtime/HunterExperience.java) without checking Path membership. Attributed spells, delayed spell damage, Gates, deliveries and larger rotations are outside this pilot. No automatic assumptions about provider-owned damage.
* The board calls `BountyItem.tryCashIn` before its success-only completion stats, reputation and item consumption. Only marked slips enter the wallet path. The [pinned Q Shop 1.8.5](../dependencies/economy-source/mods/q-shop.pw.toml) [CurrencyService](https://github.com/QLNPLUS/Q-shop/blob/v1.8.5-neoforge-1.21.1/src/main/java/com/qshop/api/CurrencyService.java) deposits registered `coins` to the personal wallet and owns sync. Missing wallets and unchanged failures allow retry. A thrown notification with the exact expected balance still completes. An ambiguous changed balance consumes the server authorization, logs the player, ticket and amount, and leaves the slip for operator review. A consumed ticket or duplicate copy cannot pay again. No crash-atomic guarantee across external provider saves.

## Acceptance before any activation

1. Run module CI and verify optional-provider absence, exact versions, parser rejection, bounded state, wallet failures and reentry tests. Check native type IDs and saved-slip decode on server and client.
2. On an authorized test instance, take the same staple independently with two survival accounts. Check vacant and full menus, click and shift-click, a full inventory, decree removal, cross-board exclusivity, timers, relog, death and a carried slip after restart or config retirement.
3. Compare one valid melee, bow and trident kill each against a bystander, machine finish, pet, fake player, cancellation, rescue and copied slip. Check only the final attacker progresses once. Require separate manual spell provenance and Ars and Iron’s tests before expanding to full hunts.
4. At another board verify the displayed amount, wallet delta, sync, single reputation increment, one native completion, Rōnin observation and consumption. Check expired, transferred, replayed and failed turn-ins yield neither money nor vow progress. Verify old unmarked contracts still complete under native rules.

Server boot, gameplay and pack activation remain pending separate approval.
