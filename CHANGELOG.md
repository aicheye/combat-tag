# Changelog

## Unreleased

- The first time a player is in combat, a private chat message says what quitting will cost.
  Set `EnableQuitWarning` to `false` to turn it off.
- When `HealthRemainingPunish` is 0, a player who quits in combat now dies right away and
  drops their items, instead of when they next log in.
- Hits that cannot hurt no longer tag anyone: PvP off, friendly fire off, or a target in creative.
- The combat tag now stays when a player leaves the End through the portal.
- Quitting in combat no longer heals a player who had less than `HealthRemainingPunish`.
- `EnableInstantNotchApplePunish` now works when `EnableInstantTpPunish` is off.

## 1.6.0 (2026-12-24)

- One jar now runs on every Minecraft version from 1.21.4 to 26.4.1.
- Red names no longer use a real team, so `/team` and `/teammsg` work again and
  players keep their own team, prefix and suffix during combat.
- Red names no longer disappear for everyone when one player leaves combat.
- `CommandBlacklist` now also blocks commands that carry chat text, such as `/msg`.
- The settings `DisableTeamCommand` and `DisableTeamMsgCommand` are gone. To block
  team chat in combat, add `"teammsg"` and `"tm"` to `CommandBlacklist`.
