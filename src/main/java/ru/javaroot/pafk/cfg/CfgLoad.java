package ru.javaroot.pafk.cfg;

import java.io.File;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public final class CfgLoad {
    private final Plugin plug;
    private final File cfgFile;
    private final Object loadLock = new Object();
    private volatile State state;

    public CfgLoad(Plugin plug) {
        this.plug = plug;
        this.cfgFile = new File(plug.getDataFolder(), "config.yml");
    }

    public long load() {
        long started = System.nanoTime();
        synchronized (loadLock) {
            if (!cfgFile.exists()) {
                plug.saveResource("config.yml", false);
            }
            Cfg cfg = Cfg.from(YamlConfiguration.loadConfiguration(cfgFile));
            Hud hud = new Hud(cfg);
            this.state = new State(cfg, hud);
        }
        return Math.max(0L, (System.nanoTime() - started) / 1_000_000L);
    }

    public State state() {
        return state;
    }

    public Cfg cfg() {
        return state.cfg();
    }

    public Hud hud() {
        return state.hud();
    }

    public record State(Cfg cfg, Hud hud) {
    }
}
