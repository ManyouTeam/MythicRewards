package cn.superiormc.mythicrewards.listeners;

import cn.superiormc.mythicrewards.MythicRewards;
import cn.superiormc.mythicrewards.managers.ConfigManager;
import cn.superiormc.mythicrewards.objects.rule.ObjectSingleRule;
import cn.superiormc.mythicrewards.utils.CommonUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DamageListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBossDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity boss)) {
            return;
        }

        Player player = MythicRewards.methodUtil.getDamager(event.getDamager());
        if (player == null) {
            return;
        }

        double damage = event.getFinalDamage();
        for (ObjectSingleRule rule : ConfigManager.configManager.getEntityMatchRules(boss)) {
            rule.addDamage(boss, player, damage);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExternalMobDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        ObjectSingleRule rule = ConfigManager.configManager.getExternalRule(entity);
        if (rule == null) {
            return;
        }
        Player player = MythicRewards.methodUtil.getDamager(event.getDamager());
        double damage = event.getFinalDamage();
        if (player != null && damage > 0) {
            rule.addExternalDamage(entity, player, damage);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBossDeath(EntityDeathEvent event) {
        LivingEntity boss = event.getEntity();

        List<ObjectSingleRule> candidates = ConfigManager.configManager.takeEntityMatchRules(boss);
        if (candidates.isEmpty()) {
            return;
        }

        UUID bossId = boss.getUniqueId();
        Map<ObjectSingleRule, TrackerResult> rewards = new LinkedHashMap<>();
        try {
            for (ObjectSingleRule rule : candidates) {
                if (!rule.hasTrackedDamage(bossId)) {
                    continue;
                }
                TrackerResult result = rule.getTrackerResult(boss);
                if (!rule.meetsConditions(result)) {
                    continue;
                }
                rewards.put(rule, result);
                if (rule.isOverride()) {
                    break;
                }
            }
        } finally {
            for (ObjectSingleRule rule : candidates) {
                rule.clearDamage(bossId);
            }
        }
        if (rewards.isEmpty()) {
            return;
        }

        UUID killingPlayerId;
        if (CommonUtil.getMinorVersion(21, 0)) {
            Entity damageDealer = event.getDamageSource().getDirectEntity();
            Player killingPlayer = damageDealer == null ? null : MythicRewards.methodUtil.getDamager(damageDealer);
            killingPlayerId = killingPlayer == null ? null : killingPlayer.getUniqueId();
        } else {
            killingPlayerId = DamageTracker.getKillingPlayerFromLastDamage(boss);
        }

        boolean preventVanillaDrops = false;
        int dropExp = -1;
        for (Map.Entry<ObjectSingleRule, TrackerResult> reward : rewards.entrySet()) {
            ObjectSingleRule rule = reward.getKey();
            rule.runRewardActions(reward.getValue(), killingPlayerId);
            preventVanillaDrops |= rule.isPreventVanillaDrops();
            if (dropExp <= 0 && rule.getDropExp() > 0) {
                dropExp = rule.getDropExp();
            }
        }
        if (preventVanillaDrops) {
            event.getDrops().clear();
        }
        if (dropExp > 0) {
            event.setDroppedExp(dropExp);
        }
    }
}
