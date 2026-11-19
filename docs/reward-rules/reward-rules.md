# 📌Reward Rules

Reward Rules determines determine which mobs will trigger what rewards after being killed.

{% hint style="danger" %}
Please pay attention to your license type. If your license is **NORL**, you can only use up to 8 reward rules. For more info, please view [here](../info/compare.md).
{% endhint %}

## Rule Configs

All reward rules are existed at `rules` folder, you can copy any of them and then try to rename it to other words to create a new rule.

<pre class="language-yaml"><code class="lang-yaml">weight: 15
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

* `weight` option represents this rule apply weight.
* `match-entity` filters which entities can trigger this rule. See [Match Entity Rules](../match-entity-rules/README.md).

{% hint style="warning" %}
Each entity can only trigger one reward rule! If the entity matches multiple reward rules, only the first detected reward rule will be triggered, and this setting will not be adjusted in subsequent updates.
{% endhint %}

* `time-out-ticks` option represents how long it has been since this mob was not damaged and clears all previous recorded data.

{% hint style="warning" %}
Sometimes, this timer may not reset after causing damage.
{% endhint %}

* `prevent-vanilla-drops`  option reprensent should we prevent the items that MOB was supposed to drop.

{% hint style="warning" %}
Only valid for the vanilla mobs. Some poorly designed plugins did not follow the expected process to set drops for mob, and MythicRewards cannot prevent drops from them. \
Some plugins may also modify mob drops or listen to them, such as dropping items directly into inventorys. In some cases, MythicRewards cannot prevent drops from them too.
{% endhint %}

* `drop-exp` option  reprensent the exp dropped after kill this mob. Set to value less than `0` means we will not modify the mob exp drop value.
* `all-actions` option represents the action will executed to all players online. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.
* `general-actions` option represents the action will executed to all players who damage the entity. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.
* `pack-actions` option represents players the action will executed to "packed" players. Use **Action Format** here, for more info, please view [Format](../format/action-format.md) page.

## Pack Actions

Pack actions represent automatic execution of actions based on the player's damage percentage.

Each pack action requires setting an `amount` option to determine how many players will be selected to perform the action.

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
