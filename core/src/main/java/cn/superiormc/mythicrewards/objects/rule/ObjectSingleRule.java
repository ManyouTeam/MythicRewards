package cn.superiormc.mythicrewards.objects.rule;

import cn.superiormc.mythicrewards.listeners.DamageTracker;
import cn.superiormc.mythicrewards.listeners.TrackerResult;
import cn.superiormc.mythicrewards.managers.ErrorManager;
import cn.superiormc.mythicrewards.managers.MatchEntityManager;
import cn.superiormc.mythicrewards.objects.ObjectAction;
import cn.superiormc.mythicrewards.objects.ObjectCondition;
import cn.superiormc.mythicrewards.utils.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ObjectSingleRule implements Comparable<ObjectSingleRule> {

    private static final Pattern ID_PART = Pattern.compile("[0-9]+|[^0-9]");

    private final String id;

    private final YamlConfiguration config;

    private final ObjectAction generalActions;

    private final ObjectAction allActions;

    private final ObjectAction firstHitActions;

    private final ObjectAction lastHitActions;

    private final String hitRewardMode;

    private Collection<ObjectAction> packActions;

    private final ObjectCondition conditions;

    private final boolean hasConditions;

    private final DamageTracker damageTracker;

    private final boolean override;

    private final double minDamage;

    private final double minPercentage;

    private final long timeOutTicks;

    private final boolean preventVanillaDrops;

    private final int dropExp;

    public ObjectSingleRule(String id, YamlConfiguration config) {
        this.id = id;
        this.config = config;
        this.generalActions = new ObjectAction(config.getConfigurationSection("general-actions"));
        this.allActions = new ObjectAction(config.getConfigurationSection("all-actions"));
        this.firstHitActions = new ObjectAction(config.getConfigurationSection("first-hit-actions"));
        this.lastHitActions = new ObjectAction(config.getConfigurationSection("last-hit-actions"));
        String hitRewardMode = config.getString("hit-reward-mode", "both");
        if (!hitRewardMode.equals("both") && !hitRewardMode.equals("prefer-first") && !hitRewardMode.equals("prefer-last")) {
            ErrorManager.errorManager.sendErrorMessage("§cError: Invalid hit-reward-mode in reward rule " + id +
                    ". Use both, prefer-first, or prefer-last. Using both.");
            hitRewardMode = "both";
        }
        this.hitRewardMode = hitRewardMode;
        ConfigurationSection conditionsSection = config.getConfigurationSection("conditions");
        this.conditions = new ObjectCondition(conditionsSection);
        this.hasConditions = conditionsSection != null
                && conditionsSection.getKeys(false).stream().anyMatch(conditionsSection::isConfigurationSection);
        this.damageTracker = new DamageTracker(this);
        this.override = config.getBoolean("override", true);
        this.minDamage = config.getDouble("min-damage", 0);
        this.minPercentage = Math.min(config.getDouble("min-percentage", 0), 100);
        this.timeOutTicks = config.getLong("time-out-ticks", 6000);
        this.preventVanillaDrops = config.getBoolean("prevent-vanilla-drops");
        this.dropExp = config.getInt("drop-exp", -1);
        initPackActions();
    }

    private void initPackActions() {
        packActions = new ArrayList<>();
        ConfigurationSection packActionsSection = config.getConfigurationSection("pack-actions");
        if (packActionsSection == null) {
            return;
        }
        for (String key : packActionsSection.getKeys(false)) {
            if (key.equals("amount")) {
                continue;
            }
            if (packActionsSection.isConfigurationSection(key)) {
                ConfigurationSection actionSection = packActionsSection.getConfigurationSection(key);
                if (actionSection != null && !actionSection.contains("type")) {
                    ObjectAction action = new ObjectAction(actionSection);
                    packActions.add(action);
                }
            }
        }
        if (packActions.isEmpty()) {
            ObjectAction tempVal1 = new ObjectAction(config.getConfigurationSection("pack-actions"));
            packActions.add(tempVal1);
        }
        TextUtil.sendMessage(null, TextUtil.pluginPrefix() + " §fPack actions enabled for rule: " + id + ", total action amount: " + packActions.size() + ".");

    }

    public boolean getMatchEntity(LivingEntity entity) {
        ConfigurationSection section = config.getConfigurationSection("match-entity");
        return MatchEntityManager.matchEntityManager.getMatch(section, entity);
    }

    public void addDamage(LivingEntity entity, Player player, double damage) {
        damageTracker.addDamage(entity, player, damage);
    }

    public void addExternalDamage(LivingEntity entity, Player player, double damage) {
        damageTracker.addDamage(entity, player, damage, false);
    }

    public void startGiveAction(LivingEntity entity) {
        TrackerResult trackerResult;
        try {
            trackerResult = getTrackerResult(entity);
        } finally {
            clearDamage(entity);
        }
        if (meetsConditions(trackerResult)) {
            runRewardActions(trackerResult);
        }
    }

    public boolean hasTrackedDamage(UUID entityId) {
        return damageTracker.hasTrackedDamage(entityId);
    }

    public TrackerResult getTrackerResult(LivingEntity entity) {
        return new TrackerResult(damageTracker, entity);
    }

    public boolean meetsConditions(TrackerResult result) {
        if (!hasConditions()) {
            return true;
        }
        List<Player> players = result.getAllPlayers();
        return !players.isEmpty() && conditions.getAllBoolean(players.get(0), result);
    }

    public void runRewardActions(TrackerResult trackerResult) {
        UUID killingPlayerId = lastHitActions.isEmpty() ? null : DamageTracker.getKillingPlayerFromLastDamage(trackerResult.getEntity());
        runRewardActions(trackerResult, killingPlayerId);
    }

    public void runRewardActions(TrackerResult trackerResult, UUID killingPlayerId) {
        List<Player> eligiblePlayers = trackerResult.getAllPlayers().stream()
                .filter(player -> trackerResult.meetsDamageThresholds(player, minDamage, minPercentage))
                .toList();

        for (Player tempVal1 : eligiblePlayers) {
            generalActions.runAllActions(tempVal1, trackerResult);
        }

        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        for (Player tempVal2 : players) {
            if (trackerResult.meetsDamageThresholds(tempVal2, minDamage, minPercentage)) {
                allActions.runAllActions(tempVal2, trackerResult);
            }
        }

        Player firstHitPlayer = firstHitActions.isEmpty() ? null : trackerResult.getFirstHitPlayer();
        Player lastHitPlayer = lastHitActions.isEmpty() ? null : trackerResult.getLastHitPlayer(killingPlayerId);
        boolean rewardFirst = firstHitPlayer != null && trackerResult.meetsDamageThresholds(firstHitPlayer, minDamage, minPercentage);
        boolean rewardLast = lastHitPlayer != null && trackerResult.meetsDamageThresholds(lastHitPlayer, minDamage, minPercentage);
        if (hitRewardMode.equals("prefer-first")) {
            rewardFirst = rewardFirst && firstHitActions.hasActionForRank(trackerResult.getPlayerRank(firstHitPlayer));
            rewardLast = rewardLast && !rewardFirst;
        } else if (hitRewardMode.equals("prefer-last")) {
            rewardLast = rewardLast && lastHitActions.hasActionForRank(trackerResult.getPlayerRank(lastHitPlayer));
            rewardFirst = rewardFirst && !rewardLast;
        }
        if (rewardFirst) {
            firstHitActions.runAllActions(firstHitPlayer, trackerResult);
        }
        if (rewardLast) {
            lastHitActions.runAllActions(lastHitPlayer, trackerResult);
        }

        for (ObjectAction action : packActions) {
            int amount = action.getAmount();
            if (amount <= 0 || eligiblePlayers.isEmpty()) {
                continue;
            }

            List<Player> availablePlayers = new ArrayList<>(eligiblePlayers);

            for (int i = 0; i < amount && !availablePlayers.isEmpty(); i++) {
                Player selected = weightedRandomPick(availablePlayers, trackerResult);
                if (selected != null) {
                    action.runAllActions(selected, trackerResult);

                    availablePlayers.remove(selected);
                }
            }
        }
    }

    private Player weightedRandomPick(List<Player> players, TrackerResult trackerResult) {
        double totalWeight = 0.0;
        for (Player p : players) {
            totalWeight += trackerResult.getPlayerPercentage(p);
        }
        if (totalWeight <= 0) {
            return null;
        }

        double rand = new Random().nextDouble() * totalWeight;
        double cumulative = 0.0;

        for (Player p : players) {
            cumulative += trackerResult.getPlayerPercentage(p);
            if (rand <= cumulative) {
                return p;
            }
        }

        // 万一没有选中，返回最后一个
        return players.get(players.size() - 1);
    }

    public void clearDamage(LivingEntity entity) {
        damageTracker.clearDamage(entity);
    }

    public void clearDamage(UUID entityId) {
        damageTracker.clearDamage(entityId);
    }

    public String getId() {
        return id;
    }

    public int getWeight() {
        return config.getInt("weight", 0);
    }

    public boolean isOverride() {
        return override;
    }

    public boolean hasConditions() {
        return hasConditions;
    }

    public long getTimeOutTicks() {
        return timeOutTicks;
    }

    public boolean isPreventVanillaDrops() {
        return preventVanillaDrops;
    }

    public int getDropExp() {
        return dropExp;
    }

    @Override
    public int compareTo(@NotNull ObjectSingleRule other) {
        int weightOrder = Integer.compare(getWeight(), other.getWeight());
        if (weightOrder != 0) {
            return weightOrder;
        }
        Matcher left = ID_PART.matcher(id);
        Matcher right = ID_PART.matcher(other.id);
        while (left.find()) {
            if (!right.find()) {
                return 1;
            }
            String a = left.group();
            String b = right.group();
            int order;
            if (a.charAt(0) >= '0' && a.charAt(0) <= '9' && b.charAt(0) >= '0' && b.charAt(0) <= '9') {
                order = new BigInteger(a).compareTo(new BigInteger(b));
            } else {
                order = a.compareTo(b);
            }
            if (order != 0) {
                return order;
            }
        }
        return right.find() ? -1 : id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return getId();
    }
}
