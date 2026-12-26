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

package com.loohp.interactivechat.main;

import com.loohp.interactivechat.utils.FileUtils;
import org.simpleyaml.configuration.ConfigurationSection;
import org.simpleyaml.configuration.file.YamlFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class CMLMain {

    protected static BufferedReader IN = new BufferedReader(new InputStreamReader(System.in));

    public static void launch(String[] args) {
        try {
            YamlFile pluginYaml = new YamlFile();
            pluginYaml.options().useComments(true);
            pluginYaml.load(CMLMain.class.getClassLoader().getResourceAsStream("plugin.yml"));

            String pluginName = pluginYaml.getString("name");
            String version = pluginYaml.getString("version");

            System.out.println("正在启动 " + pluginName + " v" + version + " 工具……");
            System.out.println();
            main: while (true) {
                System.out.println("你正在运行 " + pluginName + " v" + version);
                System.out.println();
                System.out.println("链接：");
                System.out.println("SpigotMC: \"https://www.spigotmc.org/resources/75870/\"");
                System.out.println("GitHub: \"https://github.com/LOOHP/InteractiveChat\"");
                System.out.println("Discord: \"https://loohpjames.com/dev-discord\"");
                System.out.println("Build Server: \"https://ci.loohpjames.com\"");
                System.out.println();
                System.out.println("请输入对应数字选择工具");

                System.out.println("1. 验证插件配置   2. 生成默认配置   3. 退出");

                String input = IN.readLine();
                switch (input) {
                    case "1":
                        validConfigs();
                        break;
                    case "2":
                        generateDefaultConfigs();
                        break;
                    default:
                        break main;
                }
            }
        } catch (Throwable e) {
            System.err.println("发生错误！");
            e.printStackTrace();
        }
    }

    protected static void validConfigs() throws IOException {
        File folder = new File("InteractiveChat");
        if (!folder.exists() || !folder.isDirectory()) {
            folder = new File("InteractiveChatBungee");
            if (!folder.exists() || !folder.isDirectory()) {
                System.out.println("错误：未找到插件文件夹");
                return;
            }
        }
        Map<File, List<String>> results = new LinkedHashMap<>();
        for (File file : folder.listFiles()) {
            String fileName = file.getName();
            if (fileName.endsWith(".yml")) {
                YamlFile yaml = new YamlFile();
                yaml.options().useComments(true);
                yaml.load(Files.newInputStream(file.toPath()));
                results.put(file, validateConfigurationSection("", yaml));
            }
        }
        StringBuilder message = new StringBuilder("验证结果：（插件文件夹：" + folder.getAbsolutePath() + ")\n");
        for (Entry<File, List<String>> entry : results.entrySet()) {
            String fileName = entry.getKey().getName();
            List<String> errors = entry.getValue();
            message.append("\n").append(fileName).append(": ");
            if (errors.isEmpty()) {
                message.append("有效！\n");
            } else {
                message.append("\n");
                for (String error : errors) {
                    message.append(error).append("\n");
                }
            }
        }
        message.append("\n注意：配置有效并不代表正则表达式一定有效。");
        System.out.println(message);
    }

    protected static List<String> validateConfigurationSection(String currentPath, ConfigurationSection section) {
        List<String> errors = new LinkedList<>();
        try {
            for (String key : section.getKeys(false)) {
                String path = currentPath.isEmpty() ? key : currentPath + "." + key;
                try {
                    Object value = section.get(key);
                    if (value instanceof ConfigurationSection) {
                        errors.addAll(validateConfigurationSection(path, (ConfigurationSection) value));
                    }
                } catch (Throwable e) {
                    errors.add("解析以下配置项时失败：" + path);
                }
            }
        } catch (Throwable e) {
            errors.add("解析以下配置项时失败：" + currentPath);
        }
        return errors;
    }

    protected static void generateDefaultConfigs() throws IOException {
        System.out.println("生成以下平台的配置……");
        System.out.println("1. Spigot（后端）   2. BungeeCord（代理）");
        String input = IN.readLine();
        File folder = null;
        if (input.equals("1")) {
            folder = new File("InteractiveChat", "generated");
            FileUtils.removeFolderRecursively(folder);
            folder.mkdirs();
            FileUtils.copy(CMLMain.class.getClassLoader().getResourceAsStream("config.yml"), new File(folder, "config.yml"));
            FileUtils.copy(CMLMain.class.getClassLoader().getResourceAsStream("storage.yml"), new File(folder, "storage.yml"));
        } else if (input.equals("2")) {
            folder = new File("InteractiveChatBungee", "generated");
            FileUtils.removeFolderRecursively(folder);
            folder.mkdirs();
            FileUtils.copy(CMLMain.class.getClassLoader().getResourceAsStream("config_proxy.yml"), new File(folder, "bungeeconfig.yml"));
        }
        if (folder != null) {
            System.out.println("文件已保存至：" + folder.getAbsolutePath());
        }
    }

}
