package dev.rosewood.rosestacker.hook;

import de.Keyle.MyPet.MyPetApi;
import dev.rosewood.rosegarden.utils.StringPlaceholders;
import dev.rosewood.rosestacker.config.SettingKey;
import io.hotmail.com.jacob_vejvoda.infernal_mobs.infernal_mobs;
import io.lumine.mythic.bukkit.MythicBukkit;
import net.bestemor.villagermarket.VillagerMarketAPI;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

public class NPCsHook {

    private static Boolean mythicMobsEnabled;

    private static Boolean bossEnabled;
    private static Boolean proCosmeticsEnabled;
    private static Boolean infernalMobsEnabled;
    private static Boolean levelledMobsEnabled;
    private static Boolean villagerMarketEnabled;
    private static Boolean mypetEnabled;

    private static final NamespacedKey LEVELLEDMOBS_KEY = new NamespacedKey("levelledmobs", "level");

    /**
     * @return true if MythicMobs is enabled, false otherwise
     */
    public static boolean mythicMobsEnabled() {
        if (mythicMobsEnabled != null)
            return mythicMobsEnabled;

        return mythicMobsEnabled = Bukkit.getPluginManager().isPluginEnabled("MythicMobs");
    }

    /**
     * @return true if Boss is enabled, false otherwise
     */
    public static boolean bossEnabled() {
        if (bossEnabled != null)
            return bossEnabled;

        return bossEnabled = Bukkit.getPluginManager().isPluginEnabled("Boss");
    }

    /**
     * @return true if ProCosmetics is enabled, false otherwise
     */
    public static boolean proCosmeticsEnabled() {
        if (proCosmeticsEnabled != null)
            return proCosmeticsEnabled;

        return proCosmeticsEnabled = Bukkit.getPluginManager().isPluginEnabled("ProCosmetics");
    }

    /**
     * @return true if InfernalMobs is enabled, false otherwise
     */
    public static boolean infernalMobsEnabled() {
        if (infernalMobsEnabled != null)
            return infernalMobsEnabled;

        return infernalMobsEnabled = Bukkit.getPluginManager().isPluginEnabled("InfernalMobs");
    }

    /**
     * @return true if LevelledMobs is enabled, false otherwise
     */
    public static boolean levelledMobsEnabled() {
        if (levelledMobsEnabled != null)
            return levelledMobsEnabled;

        return levelledMobsEnabled = Bukkit.getPluginManager().isPluginEnabled("LevelledMobs");
    }

    /**
     * @return true if VillagerMarket is enabled, false otherwise
     */
    public static boolean villagerMarketEnabled() {
        if (villagerMarketEnabled != null)
            return villagerMarketEnabled;

        return villagerMarketEnabled = Bukkit.getPluginManager().isPluginEnabled("VillagerMarket");
    }

    public static boolean mypetEnabled() {
        if (mypetEnabled != null)
            return mypetEnabled;

        boolean enabled = Bukkit.getPluginManager().isPluginEnabled("MyPet");
        if (!enabled)
            return mypetEnabled = false;

        try {
            Class.forName("de.Keyle.MyPet.api.repository.PetManager");
        } catch (ClassNotFoundException e) {
            return mypetEnabled = false;
        }

        return mypetEnabled = true;
    }

    /**
     * @return true if any NPC plugin is enabled, false otherwise
     */
    public static boolean anyEnabled() {
        return mythicMobsEnabled()
                || bossEnabled()
                || proCosmeticsEnabled()
                || infernalMobsEnabled()
                || levelledMobsEnabled()
                || villagerMarketEnabled()
                || mypetEnabled();
    }

    /**
     * Checks if a LivingEntity is considered an NPC
     *
     * @param entity The LivingEntity to check
     * @return true if the given LivingEntity is considered an NPC, false otherwise
     */
    public static boolean isNPC(LivingEntity entity) {
        boolean npc = false;

        if (mythicMobsEnabled() && !SettingKey.MISC_MYTHICMOBS_ALLOW_STACKING.get())
            npc = MythicBukkit.inst().getAPIHelper().isMythicMob(entity);

        if (!npc && bossEnabled())
            npc = entity.hasMetadata("Boss_V4");

        if (!npc && proCosmeticsEnabled())
            npc = entity.hasMetadata("PROCOSMETICS_ENTITY");

        if (!npc && infernalMobsEnabled() && !SettingKey.MISC_INFERNALMOBS_ALLOW_STACKING.get()) {
            infernal_mobs plugin = ((infernal_mobs) Bukkit.getPluginManager().getPlugin("InfernalMobs"));
            npc = plugin != null && plugin.idSearch(entity.getUniqueId()) >= 0;
        }

        if (!npc && levelledMobsEnabled() && !SettingKey.MISC_LEVELLEDMOBS_ALLOW_STACKING.get())
            npc = entity.getPersistentDataContainer().has(LEVELLEDMOBS_KEY, PersistentDataType.INTEGER);

        if (!npc && villagerMarketEnabled())
            npc = VillagerMarketAPI.getShopManager().isShop(entity);

        if (!npc && mypetEnabled() && MyPetApi.isReady())
            npc = MyPetApi.getPetManager().getPetFromEntity(entity) != null;

        return npc;
    }

    public static void addCustomPlaceholders(LivingEntity entity, StringPlaceholders.Builder placeholders) {
        if (levelledMobsEnabled()) {
            Integer level = entity.getPersistentDataContainer().get(LEVELLEDMOBS_KEY, PersistentDataType.INTEGER);
            placeholders.add("levelledmobs_level", level == null ? 0 : level);
        }
    }

}
