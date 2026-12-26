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
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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

    @SuppressWarnings("unchecked")
    public static void loadTranslations(String language) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "[InteractiveChat] Loading languages...");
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

                // This build is offline-only. Prefer language files supplied in the
                // data folder and otherwise read en_us directly from the server jar.
                loadLocalTranslations(langFileFolder, language);
                if (!translations.containsKey("en_us")) {
                    loadServerLanguage(langFileFolder, "en_us");
                }
                if (!language.equals("en_us") && !translations.containsKey(language)) {
                    loadServerLanguage(langFileFolder, language);
                }
                if (translations.isEmpty()) {
                    Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "[InteractiveChat] No local language files were found.");
                }

                for (Map<String, Map<String, String>> pluginLanguageMapping : pluginTranslations.values()) {
                    for (Entry<String, Map<String, String>> entry : pluginLanguageMapping.entrySet()) {
                        String lang = entry.getKey();
                        Map<String, String> mapping = entry.getValue();
                        Map<String, String> existingMapping = translations.get(lang);
                        if (existingMapping == null) {
                            translations.put(lang, new HashMap<>(mapping));
                        } else {
                            existingMapping.putAll(mapping);
                        }
                    }
                }
                Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "[InteractiveChat] Loaded all " + translations.size() + " languages!");
            } catch (Exception e) {
                Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] Unable to setup languages");
                e.printStackTrace();
            }
            lock.set(false);
        });
    }

    private static void loadLocalTranslations(File langFileFolder, String language) {
        File[] files = langFileFolder.listFiles();
        if (files == null) {
            return;
        }
        String langRegex = "(en_us|" + Pattern.quote(language) + ")";
        for (File file : files) {
            try {
                if (file.getName().matches("^" + langRegex + ".json$")) {
                    InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
                    JSONObject json = (JSONObject) new JSONParser().parse(reader);
                    reader.close();
                    Map<String, String> mapping = new HashMap<>();
                    for (Object obj : json.keySet()) {
                        try {
                            String key = (String) obj;
                            mapping.put(key, (String) json.get(key));
                        } catch (Exception e) {
                        }
                    }
                    translations.put(file.getName().substring(0, file.getName().lastIndexOf(".")), mapping);
                } else if (file.getName().matches("^" + langRegex + ".lang$")) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
                    Map<String, String> mapping = new HashMap<>();
                    br.lines().forEach(line -> {
                        if (line.contains("=")) {
                            mapping.put(line.substring(0, line.indexOf("=")), line.substring(line.indexOf("=") + 1));
                        }
                    });
                    br.close();
                    translations.put(file.getName().substring(0, file.getName().lastIndexOf(".")), mapping);
                }
            } catch (Exception e) {
                Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] Unable to load " + file.getName());
                e.printStackTrace();
            }
        }
    }

    private static void loadServerLanguage(File langFileFolder, String language) {
        String fileName = language + ".json";
        byte[] data = readServerResource("assets/minecraft/lang/" + fileName);
        if (data == null) {
            return;
        }
        try {
            FileUtils.copy(new ByteArrayInputStream(data), new File(langFileFolder, fileName));
            loadLocalTranslations(langFileFolder, language);
        } catch (Exception e) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[InteractiveChat] Unable to load server language file " + language);
            e.printStackTrace();
        }
    }

    private static byte[] readServerResource(String path) {
        try (java.io.InputStream input = LanguageUtils.class.getClassLoader().getResourceAsStream(path)) {
            if (input != null) {
                return readAll(input);
            }
        } catch (Exception ignored) {
        }
        try {
            java.net.URL location = Bukkit.getServer().getClass().getProtectionDomain().getCodeSource().getLocation();
            if (location != null && "file".equals(location.getProtocol())) {
                try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(new File(location.toURI()))) {
                    java.util.zip.ZipEntry entry = zip.getEntry(path);
                    if (entry != null) {
                        try (java.io.InputStream input = zip.getInputStream(entry)) {
                            return readAll(input);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static byte[] readAll(java.io.InputStream input) throws java.io.IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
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
            Map<String, String> mapping = translations.get(language);
            if (language.equals("en_us")) {
                String result = mapping.getOrDefault(translationKey, translationKey);
                boolean hasTranslation = mapping.containsKey(translationKey);
                return new TranslationResult(result, hasTranslation);
            } else if (mapping == null) {
                return getTranslation(translationKey, "en_us");
            } else {
                String result = mapping.getOrDefault(translationKey, getTranslation(translationKey, "en_us").getResult());
                boolean hasTranslation = mapping.containsKey(translationKey);
                return new TranslationResult(result, hasTranslation);
            }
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
