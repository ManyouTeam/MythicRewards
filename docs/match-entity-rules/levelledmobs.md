# LevelledMobs

The `levelled-mobs` filter requires the LevelledMobs plugin. The current implementation checks for a list before evaluating the filter and reads the value as text. As a result, a scalar such as `levelled-mobs: "10~20"` is skipped, and a YAML list does not provide a valid level expression. This key currently cannot reliably filter mobs by level.
