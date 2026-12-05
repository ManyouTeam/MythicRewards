package cn.superiormc.mythicrewards.managers;

import cn.superiormc.mythicrewards.MythicRewards;
import cn.superiormc.mythicrewards.objects.rule.ObjectSingleRule;
import cn.superiormc.mythicrewards.utils.TextUtil;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class ConfigManager {

    public static ConfigManager configManager;

    public FileConfiguration config;

    public Map<String, ObjectSingleRule> ruleMap = new TreeMap<>();

    private final Map<UUID, List<ObjectSingleRule>> entityMatchMap = new ConcurrentHashMap<>();

    public Collection<ObjectSingleRule> ruleCaches = new TreeSet<>();

    private final Map<Plugin, Predicate<World>> externalMobWorlds = new ConcurrentHashMap<>();

    private final Map<UUID, ObjectSingleRule> externalRules = new ConcurrentHashMap<>();

    public ConfigManager() {
        configManager = this;
        config = MythicRewards.instance.getConfig();
        initRulesConfigs();
    }

    private void initRulesConfigs() {
        File dir = new File(MythicRewards.instance.getDataFolder(), "rules");
        if (!dir.exists()) {
            dir.mkdir();
        }
        loadRules(dir);
    }

    private void loadRules(File folder) {
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                loadRules(file); // 递归调用以加载子文件夹内的文件
            } else {
                String fileName = file.getName();
                if (fileName.endsWith(".yml")) {
                    String substring = fileName.substring(0, fileName.length() - 4);
                    if (ruleMap.containsKey(substring)) {
                        ErrorManager.errorManager.sendErrorMessage("§cError: Already loaded a rule config called: " +
                                fileName + "!");
                        continue;
                    }
                    ObjectSingleRule rule = new ObjectSingleRule(substring, YamlConfiguration.loadConfiguration(file));
                    ruleCaches.add(rule);
                    ruleMap.put(substring, rule);
                    if (ruleMap.size() >= 8 && MythicRewards.freeVersion) {
                        TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §cError: Free version only allows you create up to 8 reward rules, ignored excess rules!");
                        break;
                    }
                    TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fLoaded reward rule: " + fileName + "!");
                }
            }
        }
    }

    public List<ObjectSingleRule> getEntityMatchRules(LivingEntity entity) {
        UUID entityId = entity.getUniqueId();
        if (externalRules.containsKey(entityId) || isExternalMobWorld(entity.getWorld())) {
            return List.of();
        }
        List<ObjectSingleRule> cached = entityMatchMap.get(entityId);
        if (cached != null) {
            return cached;
        }
        List<ObjectSingleRule> matches = new ArrayList<>();
        for (ObjectSingleRule rule : ruleCaches) {
            if (!rule.getMatchEntity(entity)) {
                continue;
            }
            matches.add(rule);
            if (rule.isOverride() && !rule.hasConditions()) {
                break;
            }
        }
        if (matches.isEmpty()) {
            return List.of();
        }
        List<ObjectSingleRule> rules = List.copyOf(matches);
        entityMatchMap.put(entityId, rules);
        if (getBoolean("debug")) {
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fAdded rule cache for entity: " +
                    MythicRewards.methodUtil.getEntityName(entity) + " (" + entityId + "), match rules: " + rules + "!");
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fNow entity cache amount: " + entityMatchMap.size() + "!");
        }
        return rules;
    }

    public List<ObjectSingleRule> takeEntityMatchRules(LivingEntity entity) {
        UUID entityId = entity.getUniqueId();
        List<ObjectSingleRule> rules = entityMatchMap.remove(entityId);
        if (rules == null) {
            return List.of();
        }
        if (getBoolean("debug")) {
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fRemoved rule cache for entity: " +
                    MythicRewards.methodUtil.getEntityName(entity) + " (" + entityId + ")!");
            TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fNow entity cache amount: " + entityMatchMap.size() + "!");
        }
        if (externalRules.containsKey(entityId) || isExternalMobWorld(entity.getWorld())) {
            for (ObjectSingleRule rule : rules) {
                rule.clearDamage(entityId);
            }
            return List.of();
        }
        return rules;
    }

    public void registerExternalMobWorlds(Plugin owner, Predicate<World> worlds) {
        externalMobWorlds.put(owner, worlds);
    }

    public void unregisterExternalMobWorlds(Plugin owner) {
        externalMobWorlds.remove(owner);
    }

    public boolean isExternalMobWorld(World world) {
        return externalMobWorlds.entrySet().stream()
                .anyMatch(entry -> entry.getKey().isEnabled() && entry.getValue().test(world));
    }

    public void bindExternalRule(LivingEntity entity, ObjectSingleRule rule) {
        UUID entityId = entity.getUniqueId();
        ObjectSingleRule previous = externalRules.putIfAbsent(entityId, rule);
        if (previous != null && previous != rule) {
            throw new IllegalStateException("Entity " + entityId + " already has an external reward rule");
        }
        List<ObjectSingleRule> automaticRules = entityMatchMap.remove(entityId);
        if (automaticRules != null) {
            for (ObjectSingleRule automatic : automaticRules) {
                automatic.clearDamage(entityId);
            }
        }
    }

    public ObjectSingleRule getExternalRule(LivingEntity entity) {
        return externalRules.get(entity.getUniqueId());
    }

    public void unbindExternalRule(UUID entityId) {
        ObjectSingleRule rule = externalRules.remove(entityId);
        if (rule != null) {
            rule.clearDamage(entityId);
        }
    }

    public void settleExternalRule(LivingEntity entity) {
        ObjectSingleRule rule = externalRules.remove(entity.getUniqueId());
        if (rule != null) {
            rule.startGiveAction(entity);
        }
    }

    public void clearExternalMobState() {
        for (UUID entityId : externalRules.keySet()) {
            unbindExternalRule(entityId);
        }
        externalMobWorlds.clear();
    }

    public void expireEntityMatchRule(UUID entityId, ObjectSingleRule rule) {
        entityMatchMap.computeIfPresent(entityId, (id, rules) -> {
            if (!rules.contains(rule)) {
                return rules;
            }
            for (ObjectSingleRule match : rules) {
                if (match.hasTrackedDamage(id)) {
                    return rules;
                }
            }
            return null;
        });
    }

    public boolean getBoolean(String path) {
        return config.getBoolean(path, false);
    }

    public boolean getBoolean(String path, boolean defaultValue) {
        return config.getBoolean(path, defaultValue);
    }

    public String getString(String path, String... args) {
        String s = config.getString(path);
        if (s == null) {
            if (args.length == 0) {
                return null;
            }
            s = args[0];
        }
        for (int i = 1 ; i < args.length ; i += 2) {
            String var = "{" + args[i] + "}";
            if (args[i + 1] == null) {
                s = s.replace(var, "");
            }
            else {
                s = s.replace(var, args[i + 1]);
            }
        }
        return s.replace("{plugin_folder}", String.valueOf(MythicRewards.instance.getDataFolder()));
    }

    public int getInt(String path, int defaultValue) {
        return config.getInt(path, defaultValue);
    }

    public ConfigurationSection getSection(String path) {
        if (config.getConfigurationSection(path) == null) {
            return new MemoryConfiguration();
        }
        return config.getConfigurationSection(path);
    }
}
