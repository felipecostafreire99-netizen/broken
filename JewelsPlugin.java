package com.joias.plugin;

import com.joias.plugin.commands.JoiaCommand;
import com.joias.plugin.gems.GemItemFactory;
import com.joias.plugin.gui.GemGUI;
import com.joias.plugin.gui.GemGUIListener;
import com.joias.plugin.listeners.ActiveAbilityListener;
import com.joias.plugin.listeners.DeathListener;
import com.joias.plugin.listeners.PassiveEventListener;
import com.joias.plugin.listeners.PassiveTask;
import com.joias.plugin.manager.GemManager;
import org.bukkit.plugin.java.JavaPlugin;

public class JewelsPlugin extends JavaPlugin {

    private GemManager gemManager;
    private PassiveTask passiveTask;

    @Override
    public void onEnable() {
        GemItemFactory.init(this);

        getDataFolder().mkdirs();
        gemManager = new GemManager(this);

        GemGUI gemGUI = new GemGUI(gemManager);

        getServer().getPluginManager().registerEvents(new ActiveAbilityListener(gemManager), this);
        getServer().getPluginManager().registerEvents(new PassiveEventListener(gemManager), this);
        getServer().getPluginManager().registerEvents(new DeathListener(gemManager), this);
        getServer().getPluginManager().registerEvents(new GemGUIListener(gemManager, gemGUI), this);

        JoiaCommand joiaCommand = new JoiaCommand(gemGUI);
        getCommand("joia").setExecutor(joiaCommand);
        getCommand("joia").setTabCompleter(joiaCommand);

        passiveTask = new PassiveTask(gemManager);
        passiveTask.runTaskTimer(this, 20L, 20L);

        getLogger().info("AbilityJoias habilitado com sucesso!");
    }

    @Override
    public void onDisable() {
        if (passiveTask != null) {
            passiveTask.cancel();
        }
        if (gemManager != null) {
            gemManager.save();
        }
        getLogger().info("AbilityJoias desabilitado.");
    }
}
