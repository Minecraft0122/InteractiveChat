[![Build Status](https://ci.loohpjames.com/job/InteractiveChat/badge/icon)](https://ci.loohpjames.com/job/InteractiveChat/)
# InteractiveChat

https://www.spigotmc.org/resources/75870/<br>
https://modrinth.com/plugin/interactivechat/<br>
https://hangar.papermc.io/LOOHP/InteractiveChat/

Shows your item in hand, inventory content and ender chest content with your friends! Even across servers in your global bungeecord chat! This plugin also allows you to create your own interactive keywords for your players to use in chat!

More information (screenshots, commands, permissions) about the plugin can be found on the Spigot page linked above.

## Supported Versions

This fork only ships the `V26_1_2`, `V26_2`, `V26_3`, `V26_4` and `V26_4_1` NMS modules. The minimum supported Minecraft version is **26.1.2**; legacy version modules and their dependencies have been removed.

### Signed chat

On Minecraft 26.1.2+, InteractiveChat preserves the original signed message and applies interactive placeholders as unsigned decoration. `ForceUnsignedChatPackets` and `ForceUnsignedChatCommandPackets` are kept only as opt-in compatibility fallbacks and now default to `false`. On Paper, the modern `AsyncChatEvent` path is enabled by default and never rewrites the original message field.

Private-message commands parsed out of the box include `/msg`, `/tell`, `/w`, `/whisper`, `/pm`, `/emsg` and `/r`. Existing configs are migrated once by the signed-chat compatibility fix; proxy configurations use `DEFAULT` to select the recommended early priority for the proxy platform.

### Offline / no telemetry

This build has no outbound Internet features:

- The automatic updater, `/ic update` command and `interactivechat.update` permission have been removed.
- bStats metrics have been removed from the backend plugin and both proxy plugins.
- Remote sponsor-placeholder refreshes and Mojang skin URL lookups have been removed.
- Language files are never downloaded from Mojang. This build only loads `zh_cn`; the official Minecraft 26.3 Chinese translations are bundled in the plugin and released to `plugins/InteractiveChat/lang/languages/zh_cn.json` on first start. A locally customized `zh_cn.json` or `zh_cn.lang` takes priority.
- `config.yml`, `config_proxy.yml`, `storage.yml`, `plugin.yml`, default messages and interactive placeholder descriptions have been translated to Simplified Chinese. The legacy `Settings.Language` option is ignored; `zh_cn` is always used.

Proxy-to-backend plugin messaging and server pings remain available because they are part of InteractiveChat's cross-server chat functionality and only use the server addresses configured by the proxy.

## Built against Spigot, Bungeecord, Velocity
Built against [Spigot's API](https://www.spigotmc.org/wiki/buildtools/) (required mc versions are listed on the spigot page above), [Bungeecord's API](https://github.com/SpigotMC/BungeeCord), and [Velocity's API](https://velocitypowered.com/), with support for the [Adventure Library](https://github.com/KyoriPowered/adventure) (Notably used by [Paper](https://papermc.io/) since Minecraft 1.16.5).
Plugins built against Spigot usually also work with [Paper](https://papermc.io/) while plugins built against Bungeecord usually also works with [Waterfall](https://github.com/PaperMC/Waterfall).

## Development Builds

- [Jenkins](https://ci.loohpjames.com/job/InteractiveChat/)

## Building for Folia 26.3

Run the `Build Folia 26.3 plugin` GitHub Actions workflow to download Folia 26.3-31, compile the `V26_3` module against that server's classes, package the plugin, and upload the `InteractiveChat-26.3-Folia` artifact. The workflow starts Folia 26.3 with the built jar, asserts that InteractiveChat enables successfully, runs `/ic reload` and `/ic list`, checks clean shutdown, and verifies that a registered Vault Permission service is detected through the classloader-safe lookup.

## Maven
```html
<repository>
  <id>loohp-repo</id>
  <url>https://repo.loohpjames.com/repository</url>
</repository>
```
```html
<dependency>
  <groupId>com.loohp</groupId>
  <artifactId>InteractiveChat</artifactId>
  <version>VERSION</version>
  <scope>provided</scope>
</dependency>
```
Replace `VERSION` with the version number.

## Dependencies 

- [ProtocolLib](https://www.spigotmc.org/resources/protocollib.1997/)
- [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)
- [Vault](https://www.spigotmc.org/resources/vault.34315/) (optional on Folia: the official Vault 1.7.3 jar is not marked Folia-supported; InteractiveChat loads without it and falls back to the caller's default for offline permission checks)

## Soft Dependencies

- [EssentialsX](https://www.spigotmc.org/resources/essentialsx.9089/)
- [EssentialsXChat](https://www.spigotmc.org/resources/essentialsx.9089/)
- [EssentialsXDiscord](https://www.spigotmc.org/resources/essentialsx.9089/)
- [OpenInv](https://dev.bukkit.org/projects/openinv)
- [SuperVanish](https://www.spigotmc.org/resources/supervanish-be-invisible.1331/)
- [PremiumVanish](https://www.spigotmc.org/resources/premiumvanish-stay-hidden-bungee-support.14404/)
- [CMI](https://www.spigotmc.org/resources/cmi-270-commands-insane-kits-portals-essentials-economy-mysql-sqlite-much-more.3742/) ([Public API](https://github.com/Zrips/CMI-API))
- [DeluxeChat](https://www.spigotmc.org/resources/deluxechat.1277/)
- [VentureChat](https://www.spigotmc.org/resources/venturechat.771/)
- [DiscordSRV](https://www.spigotmc.org/resources/discordsrv.18494/)
- [Dynmap](https://www.spigotmc.org/resources/dynmap.274/)
- [LuckPerms](https://luckperms.net/)
- [Eco](https://github.com/Auxilor/eco)
- [ViaVersion](https://www.spigotmc.org/resources/viaversion.19254/)
- [ProtocolSupport](https://www.spigotmc.org/resources/protocolsupport.7201/)
- [MysqlPlayerDataBridge](https://www.spigotmc.org/resources/mysql-player-data-bridge.8117/)

## Official Addons

- [InteractiveChat-DiscordSRV-Addon](https://github.com/LOOHP/InteractiveChat-DiscordSRV-Addon) (Adds InteractiveChat functionalities to DiscordSRV)

## Partnerships

### Server Hosting
**Use the link or click the banner** below to **get a 25% discount off** your first month when buying any of their gaming servers!<br>
It also **supports my development**, take it as an alternative way to donate while getting your very own Minecraft server as well!

*P.S. Using the link or clicking the banner rather than the code supports me more! (Costs you no extra!)*

**https://www.bisecthosting.com/loohp**

[![](https://www.bisecthosting.com/partners/custom-banners/96e11ee5-50e4-494f-854d-8c1708813abd.png)](https://www.bisecthosting.com/loohp)
