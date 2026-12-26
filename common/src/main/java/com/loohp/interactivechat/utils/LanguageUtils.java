/*
 * This file is part of InteractiveChat4.
 *
 * Copyright (C) 2020 - 2025. LoohpJames <jamesloohp@gmail.com>
 * Copyright (C) 2020 - 2025. Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.loohp.interactivechat.utils;

import com.cryptomorin.xseries.XMaterial;
import com.loohp.interactivechat.InteractiveChat;
import com.loohp.interactivechat.nms.NMS;
import com.loohp.interactivechat.objectholders.ICMaterial;
import com.loohp.platformscheduler.Scheduler;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Banner;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LanguageUtils {

    private static final Map<String, Map<String, String>> translations = new HashMap<>();
    private static final Map<Plugin, Map<String, Map<String, String>>> pluginTranslations = new ConcurrentHashMap<>();
    private static final AtomicBoolean lock = new AtomicBoolean(false);

    public static void loadTranslations(String language) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "[InteractiveChat] 正在加载中文语言文件...");
        Scheduler.runTaskAsynchronously(InteractiveChat.plugin, () -> {
            while (lock.get()) {
                try {
                    TimeUnit.MILLISECONDS.sleep(1);
                } catch (InterruptedException ignored) {
                }
            }
            lock.set(true);
            try {
                File langFolder = new File(InteractiveChat.plugin.getDataFolder(), "lang");
                langFolder.mkdirs();
                File langFileFolder = new File(langFolder, "languages");
                langFileFolder.mkdirs();

                translations.clear();
                loadLocalTranslations(langFileFolder);
                if (!translations.containsKey("zh_cn")) {
                    loadBundledTranslation(langFileFolder);
                }
                if (translations.isEmpty()) {
                    Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] 找不到可用的 zh_cn 中文语言文件");
                } else {
                    Map<String, String> chinese = translations.get("zh_cn");
                    for (Map<String, Map<String, String>> pluginLanguageMapping : pluginTranslations.values()) {
                        Map<String, String> mapping = pluginLanguageMapping.get("zh_cn");
                        if (mapping != null) {
                            chinese.putAll(mapping);
                        }
                    }
                    Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "[InteractiveChat] 中文语言文件加载完成，共 " + chinese.size() + " 项。");
                }
            } catch (Exception e) {
                Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] 加载中文语言文件失败");
                e.printStackTrace();
            }
            lock.set(false);
        });
    }

    private static void loadLocalTranslations(File langFileFolder) {
        File chineseJson = new File(langFileFolder, "zh_cn.json");
        File chineseLang = new File(langFileFolder, "zh_cn.lang");
        if (chineseJson.exists()) {
            loadMappingFile(chineseJson);
        } else if (chineseLang.exists()) {
            loadMappingFile(chineseLang);
        }
    }

    private static void loadMappingFile(File file) {
        try {
            Map<String, String> mapping = new HashMap<>();
            if (file.getName().endsWith(".json")) {
                try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    JSONObject json = (JSONObject) new JSONParser().parse(reader);
                    for (Object obj : json.keySet()) {
                        try {
                            String key = (String) obj;
                            mapping.put(key, (String) json.get(key));
                        } catch (Exception e) {
                        }
                    }
                }
            } else {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                    br.lines().forEach(line -> {
                        if (line.contains("=")) {
                            mapping.put(line.substring(0, line.indexOf("=")), line.substring(line.indexOf("=") + 1));
                        }
                    });
                }
            }
            if (!mapping.isEmpty()) {
                translations.put("zh_cn", mapping);
            }
        } catch (Exception e) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] 无法读取中文语言文件 " + file.getName());
            e.printStackTrace();
        }
    }

    private static void loadBundledTranslation(File langFileFolder) {
        File target = new File(langFileFolder, "zh_cn.json");
        try (java.io.InputStream input = LanguageUtils.class.getClassLoader().getResourceAsStream("lang/languages/zh_cn.json")) {
            if (input == null) {
                return;
            }
            FileUtils.copy(input, target);
            loadLocalTranslations(langFileFolder);
        } catch (Exception e) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] 无法释放内置中文语言文件");
            e.printStackTrace();
        }
    }
    public synchronized static void clearPluginTranslations(Plugin plugin) {
        pluginTranslations.remove(plugin);
    }

    public synchronized static void loadPluginTranslations(Plugin plugin, String language, Map<String, String> mapping) {
        Map<String, String> existingMapping = translations.get(language);
        if (existingMapping == null) {
            translations.put(language, new HashMap<>(mapping));
        } else {
            existingMapping.putAll(mapping);
        }
        Map<String, Map<String, String>> existingPluginMapping = pluginTranslations.get(plugin);
        if (existingPluginMapping == null) {
            existingPluginMapping = new ConcurrentHashMap<>();
            existingPluginMapping.put(language, new HashMap<>(mapping));
            pluginTranslations.put(plugin, existingPluginMapping);
        } else {
            existingPluginMapping.put(language, new HashMap<>(mapping));
        }
    }

    public static String getTranslationKey(ItemStack itemStack) {
        try {
            if (InteractiveChat.version.isLegacy()) {
                return getLegacyTranslationKey(itemStack);
            } else {
                return getModernTranslationKey(itemStack);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static String getModernTranslationKey(ItemStack itemStack) {
        Material material = itemStack.getType();
        String path = NMS.getInstance().getItemStackTranslationKey(itemStack);

        if (material.equals(Material.POTION) || material.equals(Material.SPLASH_POTION) || material.equals(Material.LINGERING_POTION) || material.equals(Material.TIPPED_ARROW)) {
            PotionMeta meta = (PotionMeta) itemStack.getItemMeta();
            String namespace = PotionUtils.getVanillaPotionName(meta.getBasePotionData().getType());
            path += ".effect." + namespace;
        }

        if (material.equals(Material.PLAYER_HEAD)) {
            Component owner = NMS.getInstance().getSkullOwner(itemStack);
            if (owner != null) {
                path += ".named";
            }
        }

        if (material.equals(Material.SHIELD)) {
            if (NMS.getInstance().hasBlockEntityTag(itemStack)) {
                DyeColor color = DyeColor.WHITE;
                if (!(itemStack.getItemMeta() instanceof BannerMeta)) {
                    if (itemStack.getItemMeta() instanceof BlockStateMeta) {
                        BlockStateMeta bmeta = (BlockStateMeta) itemStack.getItemMeta();
                        if (bmeta.hasBlockState()) {
                            Banner bannerBlockMeta = (Banner) bmeta.getBlockState();
                            color = bannerBlockMeta.getBaseColor();
                        }
                    }
                } else {
                    BannerMeta meta = (BannerMeta) itemStack.getItemMeta();
                    color = meta.getBaseColor();
                }

                path += "." + color.name().toLowerCase();
            }
        }

        if (material.equals(Material.COMPASS)) {
            if (CompassUtils.isLodestoneCompass(itemStack)) {
                path = "item.minecraft.lodestone_compass";
            }
        }

        if (material.name().contains("SMITHING_TEMPLATE")) {
            path = "item.minecraft.smithing_template";
        }

        return path;
    }

    private static String getLegacyTranslationKey(ItemStack itemStack) throws IllegalArgumentException {
        if (itemStack.getType().equals(Material.AIR)) {
            if (InteractiveChat.version.isOld()) {
                return "Air";
            } else if (InteractiveChat.version.isOlderThan(MCVersion.V1_11)) {
                return "createWorld.customize.flat.air";
            }
        }
        String path = NMS.getInstance().getItemStackTranslationKey(itemStack) + ".name";
        ICMaterial icMaterial = ICMaterial.from(itemStack);
        if (icMaterial.isMaterial(XMaterial.PLAYER_HEAD)) {
            Component owner = NMS.getInstance().getSkullOwner(itemStack);
            if (owner != null) {
                path = "item.skull.player.name";
            }
        } else if (icMaterial.isOneOf(Collections.singletonList("CONTAINS:banner"))) {
            String color = icMaterial.name().replace("_BANNER", "").toLowerCase();
            Matcher matcher = Pattern.compile("_(.)").matcher(color);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                matcher.appendReplacement(sb, matcher.group(1).toUpperCase());
            }
            matcher.appendTail(sb);
            path = "item.banner." + sb + ".name";

        }
        return path;
    }

    public static Set<String> getLoadedLanguages() {
        return Collections.unmodifiableSet(translations.keySet());
    }

    public static TranslationResult getTranslation(String translationKey, String language) {
        try {
            Map<String, String> mapping = translations.get("zh_cn");
            if (mapping == null) {
                return new TranslationResult(translationKey, false);
            }
            String result = mapping.getOrDefault(translationKey, translationKey);
            boolean hasTranslation = mapping.containsKey(translationKey);
            return new TranslationResult(result, hasTranslation);
        } catch (Exception e) {
            return new TranslationResult(translationKey, false);
        }
    }

    public static class TranslationResult {

        private final String result;
        private final boolean hasTranslation;

        public TranslationResult(String result, boolean hasTranslation) {
            this.result = result;
            this.hasTranslation = hasTranslation;
        }

        public String getResultOrFallback(String fallback) {
            return hasTranslation ? result : (fallback == null ? result : fallback);
        }

        public String getResult() {
            return result;
        }

        public boolean hasTranslation() {
            return hasTranslation;
        }
    }

}
