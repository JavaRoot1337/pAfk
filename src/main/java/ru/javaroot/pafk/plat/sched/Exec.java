package ru.javaroot.pafk.plat.sched;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public final class Exec {
    private final Plugin plug;
    private final Set<ScheduledTask> timers = ConcurrentHashMap.newKeySet();

    public Exec(Plugin plug) {
        this.plug = plug;
    }

    public void runAsync(Runnable task) {
        if (!plug.isEnabled()) {
            return;
        }
        try {
            Bukkit.getAsyncScheduler().runNow(plug, st -> task.run());
        } catch (RejectedExecutionException | IllegalStateException ignored) {
        }
    }

    public void executeGlobal(Runnable task) {
        if (!plug.isEnabled()) {
            return;
        }
        try {
            Bukkit.getGlobalRegionScheduler().execute(plug, task);
        } catch (RejectedExecutionException | IllegalStateException ignored) {
        }
    }

    public void runAtEntity(Entity ent, Runnable task) {
        runAtEntity(ent, task, null);
    }

    public void runAtEntity(Entity ent, Runnable task, Runnable retired) {
        if (!plug.isEnabled()) {
            if (retired != null) {
                retired.run();
            }
            return;
        }
        try {
            if (ent.getScheduler().run(plug, st -> task.run(), retired) == null && retired != null) {
                retired.run();
            }
        } catch (RejectedExecutionException | IllegalStateException ex) {
            if (retired != null) {
                retired.run();
            }
        }
    }

    public ScheduledTask runGlobalTimer(Runnable task, long delayTicks, long periodTicks) {
        if (!plug.isEnabled()) {
            return null;
        }
        long safeDelay = Math.max(1L, delayTicks);
        long safePeriod = Math.max(1L, periodTicks);
        ScheduledTask st = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                plug,
                ignored -> {
                    if (plug.isEnabled()) {
                        task.run();
                    }
                },
                safeDelay,
                safePeriod
        );
        timers.add(st);
        return st;
    }

    public boolean isOwned(Entity ent) {
        return Bukkit.isOwnedByCurrentRegion(ent);
    }

    public void cancel(ScheduledTask st) {
        if (st == null) {
            return;
        }
        timers.remove(st);
        st.cancel();
    }

    public void cancelAll() {
        for (ScheduledTask st : timers) {
            st.cancel();
        }
        timers.clear();
    }
}
