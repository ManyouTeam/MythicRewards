package cn.superiormc.mythicrewards.listeners;

import cn.superiormc.mythicrewards.managers.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * 存储一次战斗实体的伤害统计结果
 * 包括排行榜、总伤害、百分比等数据（构造时计算一次，后续查询直接缓存）
 */
public class TrackerResult {

    private final LivingEntity entity;

    private final double totalDamage;

    private final UUID firstHitPlayer;

    private final UUID lastHitPlayer;

    private String entityName;

    private final List<SinglePlayerResult> results;

    private final Map<UUID, SinglePlayerResult> playerResultCache = new HashMap<>();

    public TrackerResult(DamageTracker damageTracker, LivingEntity entity) {
        this.entity = entity;
        UUID entityId = entity.getUniqueId();
        this.firstHitPlayer = damageTracker.getFirstHitPlayer(entityId);
        this.lastHitPlayer = damageTracker.getLastHitPlayer(entityId);

        Map<UUID, Double> damageMap = damageTracker.getDamageMap(entity);
        this.totalDamage = damageMap.values().stream().mapToDouble(Double::doubleValue).sum();
        this.entityName = damageTracker.getName(entity);

        List<Map.Entry<UUID, Double>> sorted = damageMap.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .toList();

        List<SinglePlayerResult> list = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            int rank = i + 1;
            UUID uuid = sorted.get(i).getKey();
            double dmg = sorted.get(i).getValue();
            double percent = totalDamage > 0 ? dmg * 100.0 / totalDamage : 0.0;

            Player player = Bukkit.getPlayer(uuid);
            String name = player != null
                    ? player.getName()
                    : ConfigManager.configManager.getString("placeholders.result.unknown-player");

            SinglePlayerResult spr = new SinglePlayerResult(rank, uuid, name, dmg, percent);
            list.add(spr);

            if (player != null) {
                playerResultCache.put(uuid, spr);
            }
        }

        this.results = Collections.unmodifiableList(list);
    }

    public double getTotalDamage() {
        return totalDamage;
    }

    public String getEntityName() {
        return entityName;
    }

    public List<SinglePlayerResult> getResults() {
        return results;
    }

    public SinglePlayerResult getPlayerByRank(int rank) {
        if (rank <= 0 || rank > results.size()) {
            return null;
        }
        return results.get(rank - 1);
    }

    public String getPlayerNameByRank(int rank) {
        SinglePlayerResult r = getPlayerByRank(rank);
        return r != null ? r.playerName() : ConfigManager.configManager.getString("placeholders.result.unknown-player");
    }

    public double getDamageByRank(int rank) {
        SinglePlayerResult r = getPlayerByRank(rank);
        return r != null ? r.damage() : 0.0;
    }

    public double getPercentageByRank(int rank) {
        SinglePlayerResult r = getPlayerByRank(rank);
        return r != null ? r.percentage() : 0.0;
    }

    public int getPlayerRank(Player player) {
        if (player == null) {
            return -1;
        }
        SinglePlayerResult r = playerResultCache.get(player.getUniqueId());
        return r != null ? r.rank() : -1;
    }

    public double getPlayerDamage(Player player) {
        if (player == null) {
            return 0.0;
        }
        SinglePlayerResult r = playerResultCache.get(player.getUniqueId());
        return r != null ? r.damage() : 0.0;
    }

    public double getPlayerPercentage(Player player) {
        if (player == null) {
            return 0.0;
        }
        SinglePlayerResult r = playerResultCache.get(player.getUniqueId());
        return r != null ? r.percentage() : 0.0;
    }

    public boolean meetsDamageThresholds(Player player, double minDamage, double minPercentage) {
        return getPlayerDamage(player) >= minDamage && getPlayerPercentage(player) >= minPercentage;
    }

    public Player getFirstHitPlayer() {
        return firstHitPlayer == null ? null : Bukkit.getPlayer(firstHitPlayer);
    }

    public Player getLastHitPlayer(UUID killingPlayerId) {
        return killingPlayerId != null && killingPlayerId.equals(lastHitPlayer) ? Bukkit.getPlayer(lastHitPlayer) : null;
    }

    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        for (SinglePlayerResult r : results) {
            Player player = Bukkit.getPlayer(r.playerUUID());
            if (player != null) {
                players.add(player);
            }
        }
        return players;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public String parseResultPlaceholders(String content) {
        if (content == null) {
            return "";
        }
        for (SinglePlayerResult r : results) {
            int rank = r.rank();
            content = content.replace("{player_" + rank + "}", r.playerName());
            content = content.replace("{damage_" + rank + "}", String.format(ConfigManager.configManager.getString("placeholders.result.damage-format"), r.damage()));
            content = content.replace("{percentage_" + rank + "}", String.format(ConfigManager.configManager.getString("placeholders.result.percentage-format"), r.percentage()));
        }
        if (entityName != null) {
            content = content.replace("{entity-name}", entityName);
        }
        return content;
    }
}

record SinglePlayerResult(
        int rank,
        UUID playerUUID,
        String playerName,
        double damage,
        double percentage
) {
}
