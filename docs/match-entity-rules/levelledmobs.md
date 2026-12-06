# LevelledMobs

With LevelledMobs loaded, use `levelled-mobs` to match a mob by level:

```yaml
match-entity:
  levelled-mobs: "10~20"
```

Use one value: `15` for exactly level 15, `"10~20"` for levels 10 through 20, `">=10"` for level 10 or higher, or `"<=20"` for level 20 or lower. Mobs with no LevelledMobs level do not match. A malformed expression, including a YAML list, is reported as a configuration error and does not match.
