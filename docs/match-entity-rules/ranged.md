# Ranged

`ranged: true` checks for a bow, crossbow, or trident in the entity's main hand. When MythicRewards runs in Paper mode, the entity must also implement Paper's `RangedEntity` interface.

`ranged: false` matches entities that fail the ranged check.

```yaml
match-entity:
  ranged: true
```
