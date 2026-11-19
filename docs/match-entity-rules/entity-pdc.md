# Entity PDC

`entity-pdc` matches values in the entity's Persistent Data Container (PDC). At least one configured key and value pair must match.

```yaml
match-entity:
  entity-pdc:
    "myplugin:rank": "10~20"        # Numeric range match
    "myplugin:power": ">=100"       # Numeric comparison
    "myplugin:elite": true          # Boolean match
    "myplugin:type": "boss*"        # Fuzzy match (starts with "boss")
    "myplugin:category": "*elite*"  # Fuzzy match (contains "elite")
```

| Match | Example | Behavior |
| --- | --- | --- |
| Numeric equality | `10`, `"=10"` | Compares the stored number with the configured value. |
| Numeric range | `"10~20"` | Includes both endpoints. |
| Numeric comparison | `">=5"`, `"<10"` | Supports `>`, `<`, `>=`, and `<=`. |
| String contains | `"Boss"` | Matches any string containing `Boss`, ignoring case. |
| String wildcard | `"boss*"`, `"*boss"`, `"*boss*"` | Matches the full string, ignoring case. `*` can match zero or more characters. |
| Boolean | `true`, `false` | Treats a stored byte of `0` as `false` and any other byte as `true`. |

Use namespaced keys such as `myplugin:rank`. Numeric comparisons support values stored as `INTEGER`, `LONG`, `FLOAT`, or `DOUBLE`.
