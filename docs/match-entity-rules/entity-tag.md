# Entity Tag

`entity-tag` matches entities whose type belongs to any listed Minecraft entity type tag. An unqualified tag such as `undead` uses the `minecraft` namespace. Choose tags available on your server version.

```yaml
match-entity:
  entity-tag:
    - minecraft:undead
    - raiders
```

The unqualified value `monster` is a special case that checks Bukkit's `Monster` category and ends the tag check when reached. Use a separate [Monster](monster.md) filter, or use [Any](any.md) to make it an alternative to the tag filter.
