# EnchantedMobs

You can now match mobs by their assigned powers in `match-entity`:

#### `entity-powers`

Supports two configuration styles:

1. **Legacy list (default = `any`)**

```yml
match-entity:
  entity-powers:
    - Archer
    - Sprint
```

2. **Mode section (`any` / `all`)**

```yml
match-entity:
  entity-powers:
    mode: any # any | all
    powers:
      - Archer
      - Sprint
```

* `mode: any`: mob matches if it has **at least one** listed power.
* `mode: all`: mob matches only if it has **all** listed powers.

#### `entity-powers-amount`

Match by how many powers a mob already has:

```yml
match-entity:
  entity-powers-amount: 2
```

Supported formats:

* exact: `2`
* range: `1~3`
* compare: `>=2`, `<=4`, `>1`, `<5`
* list: `[1, 3, 5]`

***
