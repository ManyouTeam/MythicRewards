# Entity Contains Name

`entity-contains-name` matches when the entity's name contains any listed text. It uses the custom name when present and falls back to the default entity name. The comparison is case-sensitive and strips supported color and formatting codes.

```yaml
match-entity:
  entity-contains-name:
    - 'test1'
```
