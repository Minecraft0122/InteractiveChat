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

package com.loohp.interactivechat.proxy.velocity;

import com.loohp.interactivechat.proxy.objectholders.BackendInteractiveChatData;
import com.loohp.interactivechat.registry.Registry;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;

import java.util.Comparator;
import java.util.concurrent.ExecutionException;

public class CommandsVelocity {

    public static void createBrigadierCommand() {

        LiteralCommandNode<CommandSource> backendinfoNode = LiteralArgumentBuilder
                .<CommandSource>literal("backendinfo")
                .requires(sender -> {
                    return sender.hasPermission("interactivechat.backendinfo");
                })
                .executes(command -> {
                    try {
                        CommandSource sender = command.getSource();
                        if (InteractiveChatVelocity.hasPermission(sender, "interactivechat.backendinfo").get()) {
                            InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.AQUA + "代理 -> InteractiveChat：" + InteractiveChatVelocity.plugin.getDescription().getVersion() + "（插件消息协议：" + Registry.PLUGIN_MESSAGING_PROTOCOL_VERSION + "）"));
                            InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.AQUA + "预计延迟：" + InteractiveChatVelocity.delay + " 毫秒"));
                            InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.AQUA + "此代理下的后端服务器："));
                            InteractiveChatVelocity.plugin.getServer().getAllServers().stream().sorted(Comparator.comparing(each -> each.getServerInfo().getName())).forEach(server -> {
                                String name = server.getServerInfo().getName();
                                BackendInteractiveChatData data = InteractiveChatVelocity.serverInteractiveChatInfo.get(name);
                                if (data == null) {
                                    InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.RED + name + " -> 正在从后端获取数据……"));
                                } else {
                                    String minecraftVersion = data.getExactMinecraftVersion();
                                    if (data.isOnline()) {
                                        if (!data.hasInteractiveChat()) {
                                            InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.YELLOW + name + " -> 未安装 InteractiveChat（插件消息协议：-1） | Minecraft：" + minecraftVersion + " | 延迟：" + (data.getPing() < 0 ? "未知" : (data.getPing() + " 毫秒"))));
                                        } else {
                                            InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.GREEN + name + " -> InteractiveChat：" + data.getVersion() + "（插件消息协议：" + data.getProtocolVersion() + "） | Minecraft：" + minecraftVersion + " | 延迟：" + (data.getPing() < 0 ? "未知" : (data.getPing() + " 毫秒"))));
                                        }
                                    } else {
                                        InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.RED + name + " -> 状态：离线"));
                                    }

                                }
                            });
                        }
                    } catch (InterruptedException | ExecutionException e) {
                        e.printStackTrace();
                    }
                    return 1;
                })
                .build();

        LiteralCommandNode<CommandSource> rootNode = LiteralArgumentBuilder
                .<CommandSource>literal("interactivechatproxy")
                .then(backendinfoNode)
                .executes(command -> {
                    defaultMessage(command.getSource());
                    return 1;
                })
                .build();

        LiteralCommandNode<CommandSource> aliasNode1 = LiteralArgumentBuilder
                .<CommandSource>literal("icp")
                .then(backendinfoNode)
                .executes(command -> {
                    defaultMessage(command.getSource());
                    return 1;
                })
                .build();

        BrigadierCommand command = new BrigadierCommand(rootNode);
        BrigadierCommand alias1 = new BrigadierCommand(aliasNode1);

        CommandManager commandManager = InteractiveChatVelocity.plugin.getServer().getCommandManager();
        commandManager.register(command);
        commandManager.register(alias1);
    }

    private static void defaultMessage(CommandSource sender) {
        InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.AQUA + "InteractiveChat 作者：LOOHP！"));
        InteractiveChatVelocity.sendMessage(sender, Component.text(TextColor.GOLD + "你正在运行 InteractiveChat " + TextColor.GREEN + "（Velocity）" + TextColor.GOLD + "，版本：" + InteractiveChatVelocity.plugin.getDescription().getVersion()));
    }

}
