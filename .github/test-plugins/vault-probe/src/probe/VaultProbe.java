package probe;

import net.milkbowl.vault.permission.Permission;
import net.milkbowl.vault.permission.plugins.Permission_SuperPerms;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Registers a Vault Permission service on Folia without running the legacy
 * Vault plugin (whose scheduler use is not Folia-compatible). Used only by the
 * CI smoke test to verify InteractiveChat's classloader-safe Vault lookup.
 */
public class VaultProbe extends JavaPlugin {

    @Override
    public void onEnable() {
        Permission permission = new Permission_SuperPerms(this);
        getServer().getServicesManager().register(Permission.class, permission, this, ServicePriority.Normal);
        getLogger().info("Registered Vault Permission service on Folia");
    }

}
