# 📌Reward Rules

Reward rules define which mobs grant rewards and what happens when they die.

{% hint style="danger" %}
Free version can only use up to 8 reward rules. For more info, please view [here](../info/compare.md).
In the free version, `give_item` and `drop_item` are unavailable when more than four reward rule files are loaded from `rules/`.
{% endhint %}

## Rule Configs

All reward rules are existed at `rules` folder, you can copy any of them and then try to rename it to other words to create a new rule.

<pre class="language-yaml"><code class="lang-yaml">weight: 15
override: true
<strong>
</strong>match-entity:
  mythicmobs:
    - 'Example'

# Means 5 minutes, 20 ticks = 1 second
time-out-ticks: 6000

prevent-vanilla-drops: false
drop-exp: -1

general-actions:
  1:
    type: message
    messages:
      - '&#x26;#FFEE00======================='
      - '&#x26;#FF5555⚔ &#x26;l{entity-name} &#x26;r&#x26;#FF4444has been defeated! ⚔'
      - '&#x26;#00FFAA✨TOP DAMAGE DEALERS✨'
      - '@1 &#x26;#FF4500🥇 &#x26;lFirst: &#x26;#FF69B4{player_1} &#x26;#FFFFFF(&#x26;#32CD32{damage_1}&#x26;#FFFFFF | &#x26;#1E90FF{percentage_1}%&#x26;#FFFFFF)'
      - '@2 &#x26;#1E90FF🥈 &#x26;lSecond: &#x26;#00FFFF{player_2} &#x26;#FFFFFF(&#x26;#32CD32{damage_2}&#x26;#FFFFFF | &#x26;#FF69B4{percentage_2}%&#x26;#FFFFFF)'
      - '@3 &#x26;#32CD32🥉 &#x26;lThird: &#x26;#FFD700{player_3} &#x26;#FFFFFF(&#x26;#32CD32{damage_3}&#x26;#FFFFFF | &#x26;#FF4500{percentage_3}%&#x26;#FFFFFF)'
      - '&#x26;#FFAA00✨Your Rank: &#x26;#FF00FF {rank} &#x26;#FFFFFF(&#x26;#32CD32{damage}/{total-damage}&#x26;#FFFFFF | &#x26;#1E90FF{percentage}%&#x26;#FFFFFF)'
      - '&#x26;#FFEE00======================='
  2:
    type: message
    message: TEST
  3:
    type: message
    message: TEST2
  4:
    type: message
    message: TEST3
</code></pre>

## General Options

* `weight` sets the priority. Lower values run first; the default is `0`. Ties are ordered by rule ID, with numbers sorted numerically (for example, `Boss2` before `Boss10`).
* `override` defaults to `true`: once this rule triggers, lower-priority rules do not run. Set it to `false` to run this rule and continue. A rule that fails its conditions never blocks another rule.
* `match-entity` filters which entities can trigger this rule. See [Match Entity Rules](../match-entity-rules/README.md).
* `conditions` uses the [Condition Format](../format/condition-format.md). All conditions must pass at death, before any reward actions run. Player-based conditions (including `world`, permissions and PlaceholderAPI variables) use the highest-ranked damage dealer who is still online for that rule. A rule with conditions skips the reward if no damage dealer is online. Use `{entity-world}` for the defeated mob's world.
* `min-damage` and `min-percentage` set inclusive minimums for reward recipients and pack draws. Put them at the top level of the rule, beside `weight`. Both default to zero; when both are set, a player must meet both. The percentage uses all damage tracked by that rule, so filtering does not change the leaderboard or damage shares. These options filter recipients, not whether the rule triggers.
* `time-out-ticks` clears this rule's damage history after that many ticks without player damage. Other matching rules keep their own history. A timed-out rule does not trigger unless a player deals damage again.

* `prevent-vanilla-drops`  option reprensent should we prevent the items that MOB was supposed to drop.

{% hint style="warning" %}
Only valid for the vanilla mobs. Some poorly designed plugins did not follow the expected process to set drops for mob, and MythicRewards cannot prevent drops from them. \
Some plugins may also modify mob drops or listen to them, such as dropping items directly into inventorys. In some cases, MythicRewards cannot prevent drops from them too.
{% endhint %}

* `drop-exp` sets the mob's dropped experience when positive; zero or a negative value leaves it unchanged. With stacked rules, the first positive value wins, and any triggered rule can suppress vanilla drops.
* `all-actions` option represents the action will executed to all players online. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.
* `general-actions` option represents the action will executed to all players who damage the entity. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.
* `pack-actions` option represents players the action will executed to "packed" players. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.

For a working example of `weight`, `override`, and `conditions` together, see [Holiday Bonus](reward-rule-example-holiday.md).

## First-Hit and Last-Hit Actions

Add either group at the top level of the rule. Both use the [Action Format](../format/action-format.md) and run when the mob dies:

* `first-hit-actions` goes to the first player who dealt positive damage in the rule's current damage history.
* `last-hit-actions` goes to the tracked player who dealt the killing blow. If the environment or a non-player kills the mob, this group does not run.

Both recipients must be online and meet the rule's damage thresholds. A damage timeout resets the first and last hit records along with the rest of the rule's damage history.

Set `hit-reward-mode` at the top level of the rule to choose whether both groups can run:

* `both` (default): Each eligible group runs, even if the same player lands both hits.
* `prefer-first`: Run only the first-hit group when eligible; otherwise try the last-hit group.
* `prefer-last`: Run only the last-hit group when eligible; otherwise try the first-hit group.

Priority applies per rule, even if two different players land the hits. The preferred group needs at least one action whose `rank-limit` allows its recipient. Once a group is selected, a failed `chance` or `conditional` action inside it does not switch to the other group.

```yaml
hit-reward-mode: prefer-last
first-hit-actions:
  opener:
    type: message
    message: 'You landed the first hit on {entity-name}!'
last-hit-actions:
  announce:
    type: console_command
    command: 'minecraft:say {player} landed the killing blow on {entity-name}!'
```

## Pack Actions

Pack actions represent automatic execution of actions based on the player's damage percentage.

Set `amount` to the maximum number of winners in each pack. Only players who meet the rule's top-level `min-damage` and `min-percentage` enter the draw. Each draw uses the eligible players' original damage shares as weights, without replacement.

Pack actions support 2 formats:

### Simplify format

This means that you have only set one set of actions, and the `amount` option represents how many players will execute this set of actions.

```yaml
pack-actions:
  amount: 1
  1:
    type: message
    message: TEST
  2:
    type: message
    message: TEST2
  3:
    type: message
    message: TEST3
  4:
    type: message
    message: TEST4
  5:
    type: message
    message: TEST5
  6:
    type: message
    message: TEST6
```

This example represents that all **6** sub actions will be randomly assigned as a whole to the same player. for example:

* Player A deals 50% damage.
* Player B deals 30% damage.
* Player C deals 20% damage.

Randomly based on player damage:

* All actions: 50% chance to be executed by player A, 30% chance to be executed by player B, and 20% chance to be executed by player C.

If you set the value of amount to be different from 1: All actions will be taken as a whole, and the damage percentage will be used as the weight. Select **Amount** for players that you set in `amount` option and execute it multiple times. for example:

* Player A deals 40% damage.
* Player B deals 30% damage.
* Player C deals 20% damage.
* Player D deals 10% damage.
* You set `amount` option value to `3`.

When selecting the first person, player A is selected on 4/10, player B is selected on 3/10, player C is selected on 2/10, and player D is selected on 1/10.\
If the first person is B, the total damage caused by the remaining players changes from 100% to 70%, then:

When selecting the second person, player A is selected on 4/7, player C is selected on 2/7, and player D is selected on 1/7.\
If the second person is D, the total damage caused by the remaining players changes from 70% to 60%, then:\
When selecting a third party, player A is selected on 4/6, player C is selected on 2/6, and player D is selected on 1/6.

### Standard format

The standard format consists of multiple sets of actions. Each action has an amount option representing how many players will be selected. Each group of actions is independent of each other, and the rules of each group of actions are the same as those mentioned above, so I will not repeat them here.

```yaml
pack-actions:
  1:
    amount: 1
    1:
      type: drop_item
      item:
        material: apple
    2:
      type: give_item
      item: 
        material: apple
    3:
      type: message
      message: TEST1-1
    4:
      type: message
      message: TEST1-2
  2:
    amount: 1
    1:
      type: message
      message: TEST2-1
    2:
      type: message
      message: TEST2-2
  3:
    amount: 1
    1:
      type: message
      message: TEST3-1
    2:
      type: message
      message: TEST3-2
  4:
    amount: 1
    1:
      type: message
      message: TEST4-1
    2:
      type: message
      message: TEST4-2
  5:
    amount: 1
    1:
      type: message
      message: TEST5-1
    2:
      type: message
      message: TEST5-2
  6:
    amount: 1
    1:
      type: message
      message: TEST6-1
    2:
      type: message
      message: TEST6-2
```

A showcase provided here:

<figure><img src="../.gitbook/assets/1f64a3f87fcd85c84f238405fea31170.png" alt=""><figcaption></figcaption></figure>
