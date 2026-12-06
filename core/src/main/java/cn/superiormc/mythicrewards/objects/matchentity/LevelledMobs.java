package cn.superiormc.mythicrewards.objects.matchentity;

import cn.superiormc.mythicrewards.managers.ErrorManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class LevelledMobs extends AbstractMatchEntityRule {

    public LevelledMobs() {
        super();
    }

    @Override
    public boolean getMatch(ConfigurationSection section, LivingEntity entity) {
        String rankSetting = section.getString("levelled-mobs");
        if (rankSetting == null) {
            return true;
        }
        rankSetting = rankSetting.trim();
        int min = Integer.MIN_VALUE;
        int max = Integer.MAX_VALUE;
        try {
            if (rankSetting.contains("~")) {
                String[] parts = rankSetting.split("~", 2);
                min = Integer.parseInt(parts[0].trim());
                max = Integer.parseInt(parts[1].trim());
            } else if (rankSetting.startsWith("<=")) {
                max = Integer.parseInt(rankSetting.substring(2).trim());
            } else if (rankSetting.startsWith(">=")) {
                min = Integer.parseInt(rankSetting.substring(2).trim());
            } else {
                min = Integer.parseInt(rankSetting);
                max = min;
            }
        } catch (NumberFormatException exception) {
            ErrorManager.errorManager.sendErrorMessage("§cError: Invalid levelled-mobs expression '" + rankSetting +
                    "' in " + section.getCurrentPath() + ". Expected an integer, min~max, >=min, or <=max.");
            return false;
        }
        Integer rank = getMobLevel(entity);
        return rank != null && rank >= min && rank <= max;
    }

    @Override
    public boolean configNotContains(ConfigurationSection section) {
        return !section.contains("levelled-mobs");
    }

    private Integer getMobLevel(LivingEntity livingEntity) {
        Plugin levelledMobsPlugin = Bukkit.getPluginManager().getPlugin("LevelledMobs");
        if (levelledMobsPlugin == null) {
            return null;
        }
        NamespacedKey levelKey = new NamespacedKey(levelledMobsPlugin, "level");
        return livingEntity.getPersistentDataContainer().get(levelKey, PersistentDataType.INTEGER);
    }
}
