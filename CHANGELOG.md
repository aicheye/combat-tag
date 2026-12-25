# Changelog

## 1.6.0 (2026-12-24)

- One jar now runs on every Minecraft version from 1.21.4 to 26.4.1.
- Red names no longer use a real team, so `/team` and `/teammsg` work again and
  players keep their own team, prefix and suffix during combat.
- Red names no longer disappear for everyone when one player leaves combat.
- `CommandBlacklist` now also blocks commands that carry chat text, such as `/msg`.
- The settings `DisableTeamCommand` and `DisableTeamMsgCommand` are gone. To block
  team chat in combat, add `"teammsg"` and `"tm"` to `CommandBlacklist`.
