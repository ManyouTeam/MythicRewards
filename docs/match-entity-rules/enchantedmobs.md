# EnchantedMobs

These filters require the EnchantedMobs plugin. Use `entity-powers` to check power names and `entity-powers-amount` to check the total number of powers on the entity.

## `entity-powers`

Power names are matched without regard to case. Both examples check for either `Archer` or `Sprint`.

1. **Legacy list (default = `any`)**

```yml
match-entity:
  entity-powers:
    - Archer
    - Sprint
```

2. **Mode section (`any` or `all`)**

```yml
match-entity:
  entity-powers:
    mode: any # any | all
    powers:
      - Archer
      - Sprint
```

* With `mode: any`, the entity must have at least one listed power. This is the default.
* With `mode: all`, the entity must have every listed power.

## `entity-powers-amount`

Match by the total number of powers. An entity with no assigned powers has a count of `0`.

```yml
match-entity:
  entity-powers-amount: 2
```

| Match | Example |
| --- | --- |
| Exact count | `2` |
| Inclusive range | `"1~3"` |
| Comparison | `">=2"`, `"<=4"`, `">1"`, `"<5"` |
| Any listed count | `[1, 3, 5]` |
