# ⚖️Condition Format

The condition format will consist of several options.

## Supported Placeholders

MythicRewards supports those placeholders in ActionFormat and ConditionFormat.

* {world}
* {player-x}
* {player-y}
* {player-z}
* {player-pitch}
* {player-yaw}
* {player} - Player Name
* `{entity-world}` - World containing the defeated mob.
* {entity-x}
* {entity-y}
* {entity-z}
* {entity-pitch}
* {entity-yaw}
* {entity} - Entity Name
* {total-damage}
* {rank}
* {damage}&#x20;
* {percentage}
* {player\_\<rank>}, like `{player_1}`. representing the top ranked player.
* {damage\_\<rank>}, like `{damage_1}`.
* {percentage\_\<rank>}, like `{percentage_1}`.

## World

Player must be in the world.

<pre class="language-yaml"><code class="lang-yaml"><strong>  conditions:
</strong>    1:
      type: world
      world: lobby
</code></pre>

## Biome

Player must be in the biome.

```yaml
  conditions:
    1:
      type: biome
      biome: oraxen
```

## Permission

Player must has the permission.

**Remember that OP players will always have all permissions unless plugin set it not by default, so if you want to test this condition, you have to deop yourself.**

```yaml
  conditions:
    1:
      type: permission
      permission: 'group.vip'
```

## Placeholder

Player must be meet the placeholder condition.

Rule can be set to:

* \>=
* <=
* \>
* <
* \== (String)
* \= (Number)
* != (Number or string)
* !\*= (Number or string) Not contains.
* \*= (String) Contains, for example, str \*= string is true, but example \*= ple is false.

```yaml
  conditions:
    1:
      type: placeholder
      placeholder: '%player_health%'
      rule: '<='
      value: 5
```

## Any&#x20;

```yaml
  conditions:
    1:
      type: any
      conditions:
        1:
          type: placeholder
          placeholder: '%eco_balance%'
          rule: '>='
          value: 200
        2:
          type: placeholder
          placeholder: '%player_points%'
          rule: '>='
          value: 400
```

## Not&#x20;

```yaml
  conditions:
    1:
      type: not
      conditions:
        1:
          type: placeholder
          placeholder: '%eco_balance%'
          rule: '>='
          value: 200
```

