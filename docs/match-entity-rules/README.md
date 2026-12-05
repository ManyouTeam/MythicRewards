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

MythicRewards checks these filters when it processes player damage and caches the matching reward rules for the fight. At death, the rules that still have recorded damage are checked in priority order. See [Reward Rules](../reward-rules/reward-rules.md) for how `conditions` and `override` control which rules trigger.

Filters provided by integrations are registered only when their respective plugins are enabled. An unavailable integration's filter is skipped, which can broaden a match.
