# Not

`not` succeeds only when none of its active child filters match. This example excludes every zombie and every entity with at least 50 health.

```yaml
match-entity:
  not:
    entity-types:
      - ZOMBIE
    entity-health: 50
```

To exclude only zombies that also have at least 50 health, put both filters in one numbered [Any](any.md) group under `not`.

```yaml
match-entity:
  not:
    any:
      1:
        entity-types:
          - ZOMBIE
        entity-health: 50
```
