package cn.superiormc.mythicrewards.objects.matchentity;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Animals;
import org.bukkit.entity.LivingEntity;

public final class Animal extends AbstractMatchEntityRule {

    @Override
    public boolean getMatch(ConfigurationSection section, LivingEntity entity) {
        boolean result = entity instanceof Animals;
        return section.getBoolean("animal") == result;
    }

    @Override
    public boolean configNotContains(ConfigurationSection section) {
        return !section.contains("animal");
    }
}