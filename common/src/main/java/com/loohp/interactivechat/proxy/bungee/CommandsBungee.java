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

package com.loohp.interactivechat.proxy.bungee;

import com.loohp.interactivechat.proxy.objectholders.BackendInteractiveChatData;
import com.loohp.interactivechat.registry.Registry;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class CommandsBungee extends Command implements TabExecutor {

    public CommandsBungee() {
        super("interactivechatproxy", null, "icp");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        ProxyServer.getInstance().getScheduler().runAsync(InteractiveChatBungee.plugin, () -> {
            try {
                if (args.length == 0) {
                    defaultMessage(sender);
                    return;
                }

                if (args[0].equalsIgnoreCase("backendinfo") && InteractiveChatBungee.hasPermission(sender, "interactivechat.backendinfo").get()) {
                    InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.AQUA + "代理 -> InteractiveChat：" + InteractiveChatBungee.plugin.getDescription().getVersion() + "（插件消息协议：" + Registry.PLUGIN_MESSAGING_PROTOCOL_VERSION + "）"));
                    InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.AQUA + "预计延迟：" + InteractiveChatBungee.delay + " 毫秒"));
                    InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.AQUA + "此代理下的后端服务器："));
                    ProxyServer.getInstance().getServers().values().stream().sorted(Comparator.comparing(each -> each.getName())).forEach(server -> {
                        String name = server.getName();
                        BackendInteractiveChatData data = InteractiveChatBungee.serverInteractiveChatInfo.get(name);
                        if (data == null) {
                            InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.RED + name + " -> 正在从后端获取数据……"));
                        } else {
                            String minecraftVersion = data.getExactMinecraftVersion();
                            if (data.isOnline()) {
                                if (!data.hasInteractiveChat()) {
                                    InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.YELLOW + name + " -> 未安装 InteractiveChat（插件消息协议：-1） | Minecraft：" + minecraftVersion + " | 延迟：" + (data.getPing() < 0 ? "未知" : (data.getPing() + " 毫秒"))));
                                } else {
                                    InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.GREEN + name + " -> InteractiveChat：" + data.getVersion() + "（插件消息协议：" + data.getProtocolVersion() + "） | Minecraft：" + minecraftVersion + " | 延迟：" + (data.getPing() < 0 ? "未知" : (data.getPing() + " 毫秒"))));
                                }
                            } else {
                                InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.RED + name + " -> 状态：离线"));
                            }

                        }
                    });
                    return;
                }
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }

            defaultMessage(sender);
        });
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
        List<String> tab = new ArrayList<>();
        switch (args.length) {
            case 1:
                if ("backendinfo".startsWith(args[0].toLowerCase()) && sender.hasPermission("interactivechat.backendinfo")) {
                    tab.add("backendinfo");
                }
                break;
        }

        return tab;
    }

    private void defaultMessage(CommandSender sender) {
        InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.AQUA + "InteractiveChat 作者：LOOHP！"));
        InteractiveChatBungee.sendMessage(sender, LegacyComponentSerializer.legacySection().deserialize(ChatColor.GOLD + "你正在运行 InteractiveChat " + ChatColor.GREEN + "（BungeeCord）" + ChatColor.GOLD + "，版本：" + InteractiveChatBungee.plugin.getDescription().getVersion()));
    }

}
