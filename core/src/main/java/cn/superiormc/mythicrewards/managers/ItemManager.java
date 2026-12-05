package cn.superiormc.mythicrewards.managers;

import cn.superiormc.mythicrewards.MythicRewards;
import cn.superiormc.mythicrewards.methods.BuildItem;
import cn.superiormc.mythicrewards.methods.DebuildItem;
import cn.superiormc.mythicrewards.utils.SchedulerUtil;
import cn.superiormc.mythicrewards.utils.TextUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ItemManager {

    private final Map<String, ItemStack> savedItemMap = new HashMap<>();

    private final Map<String, ConfigurationSection> savedItemFormatMap = new HashMap<>();

    public static ItemManager itemManager;

    public ItemManager() {
        itemManager = this;
        initSavedItems();
    }

    public void initSavedItems() {
        savedItemMap.clear();
        savedItemFormatMap.clear();
        File dir = new File(MythicRewards.instance.getDataFolder() + "/items");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            ErrorManager.errorManager.sendErrorMessage("§cError: Can not create saved item directory " + dir);
            return;
        }
        File[] files = dir.listFiles(file -> file.isFile() && file.getName().endsWith(".yml"));
        if (files == null) {
            ErrorManager.errorManager.sendErrorMessage("§cError: Can not list saved item directory " + dir);
            return;
        }
        for (File file : files) {
            String key = file.getName().substring(0, file.getName().length() - 4);
            try {
                YamlConfiguration section = new YamlConfiguration();
                section.load(file);
                Object object = section.get("item");
                if (section.getKeys(false).size() == 1 && object != null) {
                    ItemStack item = MythicRewards.methodUtil.getItemObject(object);
                    if (item == null) {
                        throw new IllegalArgumentException("Unsupported saved item object");
                    }
                    savedItemMap.put(key, item);
                    TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fLoaded Bukkit Saved Item: " + key + ".yml!");
                } else {
                    savedItemFormatMap.put(key, section);
                    TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fLoaded ItemFormat Saved Item: " + key + ".yml!");
                }
            } catch (Throwable error) {
                ErrorManager.errorManager.sendErrorMessage("§cError: Failed to load Saved Item: " + key + ". "
                        + error.getMessage());
            }
        }
    }

    public void saveMainHandItem(Player player, String key) {
        ItemStack item = player.getInventory().getItemInMainHand();
        File dir = new File(MythicRewards.instance.getDataFolder() + "/items");
        if (!dir.exists()) {
            dir.mkdir();
        }
        YamlConfiguration briefcase = new YamlConfiguration();
        briefcase.set("item", MythicRewards.methodUtil.makeItemToObject(item));
        String yaml = briefcase.saveToString();
        SchedulerUtil.runTaskAsynchronously(() -> {
            Path path = new File(dir.getPath(), key + ".yml").toPath();
            try {
                Files.write(path, yaml.getBytes(StandardCharsets.UTF_8));
            } catch (IOException error) {
                SchedulerUtil.runSync(() -> ErrorManager.errorManager.sendErrorMessage(
                        "§cError: Failed to save Saved Item: " + key + ". " + error.getMessage()));
            }
        });
        savedItemMap.put(key, item);
    }

    public void saveMainHandItemFormat(Player player, String key) {
        File dir = new File(MythicRewards.instance.getDataFolder() + "/items");
        if (!dir.exists()) {
            dir.mkdir();
        }
        YamlConfiguration briefcase = new YamlConfiguration();
        DebuildItem.debuildItem(player.getInventory().getItemInMainHand(), briefcase);
        String yaml = briefcase.saveToString();
        SchedulerUtil.runTaskAsynchronously(() -> {
            Path path = new File(dir.getPath(), key + ".yml").toPath();
            try {
                Files.write(path, yaml.getBytes(StandardCharsets.UTF_8));
            } catch (IOException error) {
                SchedulerUtil.runSync(() -> ErrorManager.errorManager.sendErrorMessage(
                        "§cError: Failed to save Saved Item: " + key + ". " + error.getMessage()));
            }
        });
        savedItemFormatMap.put(key, briefcase);
    }

    public ItemStack getItemByKey(Player player, String key) {
        if (savedItemMap.containsKey(key)) {
            return savedItemMap.get(key).clone();
        }
        if (savedItemFormatMap.containsKey(key) && player != null) {
            return BuildItem.buildItemStack(player, savedItemFormatMap.get(key));
        }
        return null;
    }

    public Map<String, ItemStack> getSavedItemMap() {
        return savedItemMap;
    }

    public Map<String, ConfigurationSection> getSavedItemFormatMap() {
        return savedItemFormatMap;
    }
}
