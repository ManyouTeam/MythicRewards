# Match Entity Rules

Use `match-entity` in a reward rule file to filter eligible entities. All active filters at the same level must match. In this example, the entity must be a zombie or skeleton and have at least 10 health when checked.

```yaml
match-entity:
  entity-types:
    - ZOMBIE
    - SKELETON
  entity-health: 10
```

Use [Any](any.md) for alternatives, [Not](not.md) to exclude matches, or [None](none.md) to make a reward rule match no entities. Omitting `match-entity` or using `match-entity: {}` allows all eligible entities through the filter.

MythicRewards checks these filters when it processes player damage and caches the first matching reward rule for the entity. The death event uses the cached rule.

Filters provided by integrations are registered only when their respective plugins are enabled. An unavailable integration's filter is skipped, which can broaden a match.
