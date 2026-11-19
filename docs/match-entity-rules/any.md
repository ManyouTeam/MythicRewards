# Any

## Individual filters

Place filters directly under `any` to match when at least one succeeds. This example matches a zombie or an entity with at least 50 health.

```yaml
match-entity:
  any:
    entity-types:
      - ZOMBIE
    entity-health: 50
```

## Filter groups

Start with group `1` and place each group's filters under its own key. At least one group must match, and every active filter inside that group must pass. This example matches a zombie with at least 50 health, or any skeleton.

```yaml
match-entity:
  any:
    1:
      entity-types:
        - ZOMBIE
      entity-health: 50
    2:
      entity-types:
        - SKELETON
```
