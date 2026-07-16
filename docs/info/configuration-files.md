---
description: >-
  The plugin generates the following configuration files, some of which will
  only be generated after you first use this feature.
---

# 🛠️Configuration files

* `items`: The location for storing saved item files. It will only be generated after save any item with `/mc saveitem` command. <mark style="color:red;">Do not modify any content here</mark>.
* `languages`: The location for storing language files. You can set the language file used by the plugin through the `config-files.language` option in the `config.yml` file. You can customize various messages within the plugin game through language files. It is not supported to display the corresponding language file based on the player client language. You can only display the same language for all players.
* `rules`: The location for storing **reward rule** configuration files.
* `config.yml` file: The location for main common settings for plugins.
* `generated-item-format.yml` file: When using the `/mr generateeitemformat` command, we will parse the item you are holding into an **ItemFormat** and store the parsed **ItemFormat** content in this file.
* `XX_xx.json` file: Localized files automatically generated through [Localized Item Name](/broken/pages/kHobouLr87YLYg8FXG4w) feature. The name of this file is determined based on the localized language you have set for this feature, but it usually ends in `. json`.

## Config.yml file content

```yaml
# MythicRewards by @PQguanfang
#
# Read the Wiki here: https://manyou.gitbook.io/mythicrewards

debug: false

# Support value:
# NORL = The number of rules limited (up to 8 reward rules)
# ATL = Action types limited (you can not use drop_item and give_item action)
# FULL = All features without any limits (require server install PREMIUM version of UltimateShop or MythicTotem or MythicPrefixes)
license-type: NORL

config-files:
  force-parse-mini-message: true
  language: 'en_US'

placeholders:
  result:
    unknown-player: 'Unknown'
    damage-format: "%.0f"
    percentage-format: "%.1f"
```
