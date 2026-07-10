# 📝ItemFormat™

The **Item Format** provided by **MythicRewards** are almost identical to those in UltimateShop. Therefore, they will not be elaborated on in this wiki. Please refer to UltimateShop's wiki for a detailed introduction about them. Click [here](https://ultimateshop.superiormc.cn/format) to view.

## Random Amount

You can use random number in `amount` option, format is `min number~max number`, for example:

```yaml
  2:
    type: chance
    rate: '{percentage}'
    actions:
      1:
        type: give_item
        item:
          material: apple
          name: 'test'
          amount: 64~128 # <--- Random number
```

