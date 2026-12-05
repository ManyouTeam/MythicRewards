package cn.superiormc.mythicrewards.listeners;

import cn.superiormc.mythicrewards.MythicRewards;
import cn.superiormc.mythicrewards.managers.ConfigManager;
import cn.superiormc.mythicrewards.objects.rule.ObjectSingleRule;
import cn.superiormc.mythicrewards.utils.SchedulerUtil;
import cn.superiormc.mythicrewards.utils.TextUtil;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DamageTracker {

    private final Map<UUID, Map<UUID, Double>> bossDamageMap = new ConcurrentHashMap<>();

    private final Map<UUID, SchedulerUtil> bossCacheClearMap = new ConcurrentHashMap<>();

    private final Map<UUID, String> bossNameMap = new ConcurrentHashMap<>();

    private final Map<UUID, UUID> firstHitPlayers = new ConcurrentHashMap<>();

    private final Map<UUID, UUID> lastHitPlayers = new ConcurrentHashMap<>();

    private final ObjectSingleRule singleRule;

    public DamageTracker(ObjectSingleRule singleRule) {
        this.singleRule = singleRule;
    }

    public void addDamage(LivingEntity boss, Player player, double damage) {
        addDamage(boss, player, damage, true);
    }

    public void addDamage(LivingEntity boss, Player player, double damage, boolean expires) {
        UUID bossId = boss.getUniqueId();
        UUID playerId = player.getUniqueId();
        String bossName = MythicRewards.methodUtil.getEntityName(boss);
        bossNameMap.put(bossId, bossName);
        bossDamageMap
                .computeIfAbsent(bossId, k -> new ConcurrentHashMap<>())
                .merge(playerId, damage, Double::sum);
        if (damage > 0) {
            firstHitPlayers.putIfAbsent(bossId, playerId);
            lastHitPlayers.put(bossId, playerId);
        }
        SchedulerUtil schedulerUtil = bossCacheClearMap.remove(bossId);
        if (schedulerUtil != null) {
            schedulerUtil.cancel();
        }
        if (expires) {
            bossCacheClearMap.put(bossId, SchedulerUtil.runTaskLater(boss, () -> {
                clearDamage(bossId, false);
                ConfigManager.configManager.expireEntityMatchRule(bossId, singleRule);
                if (ConfigManager.configManager.getBoolean("debug")) {
                    TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fRemoved damage cache for entity: " +
                            bossName + " (" + bossId + ")!");
                    TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fNow damage cache amount: " + bossDamageMap.size() + "!");
                }
            }, singleRule.getTimeOutTicks()));
        }
        if (ConfigManager.configManager.getBoolean("debug")) {
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fAdded damage cache for entity: " +
                    bossName + " (" + bossId + "), damage value: " + damage + "!");
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fNow damage cache amount: " + bossDamageMap.size() + "!");
        }
    }

    public Map<UUID, Double> getDamageMap(LivingEntity boss) {
        return bossDamageMap.getOrDefault(boss.getUniqueId(), new HashMap<>());
    }

    public boolean hasTrackedDamage(UUID bossId) {
        return bossDamageMap.containsKey(bossId);
    }

    public UUID getFirstHitPlayer(UUID bossId) {
        return firstHitPlayers.get(bossId);
    }

    public UUID getLastHitPlayer(UUID bossId) {
        return lastHitPlayers.get(bossId);
    }

    public static UUID getKillingPlayerFromLastDamage(LivingEntity boss) {
        if (!(boss.getLastDamageCause() instanceof EntityDamageByEntityEvent hit)
                || hit.isCancelled() || !(hit.getFinalDamage() > 0)) {
            return null;
        }
        Player player = MythicRewards.methodUtil.getDamager(hit.getDamager());
        return player == null ? null : player.getUniqueId();
    }

    public void clearDamage(LivingEntity boss) {
        clearDamage(boss.getUniqueId());
    }

    public void clearDamage(UUID bossId) {
        clearDamage(bossId, true);
    }

    private void clearDamage(UUID bossId, boolean cancelTask) {
        bossNameMap.remove(bossId);
        bossDamageMap.remove(bossId);
        firstHitPlayers.remove(bossId);
        lastHitPlayers.remove(bossId);
        SchedulerUtil schedulerUtil = bossCacheClearMap.remove(bossId);
        if (cancelTask && schedulerUtil != null) {
            schedulerUtil.cancel();
        }
    }

    public String getName(LivingEntity boss) {
        return bossNameMap.get(boss.getUniqueId());
    }
}
