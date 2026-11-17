/*
 * prismatic
 * Copyright (c) 2026 Harrison Boyd
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package dev.hboyd.prismatic.paper.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import io.papermc.paper.util.Tick;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Range;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The implementation of {@link RegionPluginScheduler}.
 */
final class RegionPluginSchedulerImpl extends AbstractPluginScheduler implements RegionPluginScheduler {
    private final List<ScheduledTask> tasks = new ArrayList<>();

    RegionPluginSchedulerImpl(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public void run(final Location location, final Runnable run) {
        this.run(location, _ -> run.run());
    }

    @Override
    public void run(final World world, final int chunkX, final int chunkZ, final Runnable run) {
        this.run(world, chunkX, chunkZ, _ -> run.run());
    }

    @Override
    public ScheduledTask run(final Location location, final Consumer<ScheduledTask> task) {
        return this.runDelayed(location.getWorld(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4,
                task,
                1L);
    }

    @Override
    public ScheduledTask run(final World world,
                             final int chunkX,
                             final int chunkZ,
                             final Consumer<ScheduledTask> task) {
        return this.runDelayed(world, chunkX, chunkZ, task, 1L);
    }

    @Override
    public ScheduledTask runDelayed(final World world,
                                    final int chunkX,
                                    final int chunkZ,
                                    final Consumer<ScheduledTask> task,
                                    @Range(from = 1, to = Long.MAX_VALUE) final long delayTicks) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = Bukkit.getRegionScheduler()
                .runDelayed(this.plugin, world, chunkX, chunkZ, task, delayTicks);
        this.tasks.add(scheduledTask);

        return scheduledTask;
    }

    @Override
    public ScheduledTask runDelayed(final Location location,
                                    final Consumer<ScheduledTask> task,
                                    @Range(from = 1, to = Long.MAX_VALUE) final long delayTicks) {
        return this.runDelayed(location.getWorld(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4,
                task,
                delayTicks);
    }

    @Override
    public ScheduledTask runDelayed(final World world,
                                    final int chunkX,
                                    final int chunkZ,
                                    final Consumer<ScheduledTask> task,
                                    final Duration delay) {
        return this.runDelayed(world, chunkX, chunkZ, task, Tick.tick().fromDuration(delay));
    }

    @Override
    public ScheduledTask runAtFixedRate(final World world,
                                        final int chunkX,
                                        final int chunkZ,
                                        final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long initialDelayTicks,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = Bukkit.getRegionScheduler()
                .runAtFixedRate(this.plugin, world, chunkX, chunkZ, task, initialDelayTicks, periodTicks);
        this.tasks.add(scheduledTask);

        return scheduledTask;
    }

    @Override
    public ScheduledTask runAtFixedRate(final World world,
                                        final int chunkX,
                                        final int chunkZ,
                                        final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        return this.runAtFixedRate(world,
                chunkX,
                chunkZ,
                task,
                1L,
                periodTicks);
    }

    @Override
    public ScheduledTask runAtFixedRate(final World world,
                                        final int chunkX,
                                        final int chunkZ,
                                        final Consumer<ScheduledTask> task,
                                        final Duration initialDelay,
                                        final Duration period) {
        return this.runAtFixedRate(world,
                chunkX,
                chunkZ,
                task,
                Tick.tick().fromDuration(initialDelay),
                Tick.tick().fromDuration(period));
    }

    @Override
    public ScheduledTask runAtFixedRate(final World world,
                                        final int chunkX,
                                        final int chunkZ,
                                        final Consumer<ScheduledTask> task,
                                        final Duration period) {
        return this.runAtFixedRate(world,
                chunkX,
                chunkZ,
                task,
                Tick.of(1),
                period);
    }

    @Override
    public ScheduledTask runAtFixedRate(final Location location,
                                        final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long initialDelayTicks,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        return this.runAtFixedRate(location.getWorld(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4,
                task,
                initialDelayTicks,
                periodTicks);
    }

    @Override
    public ScheduledTask runAtFixedRate(final Location location,
                                        final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        return this.runAtFixedRate(location,
                task,
                1L,
                periodTicks);
    }

    @Override
    public ScheduledTask runAtFixedRate(final Location location,
                                        final Consumer<ScheduledTask> task,
                                        final Duration initialDelay,
                                        final Duration period) {
        return this.runAtFixedRate(location.getWorld(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4,
                task,
                Tick.tick().fromDuration(initialDelay),
                Tick.tick().fromDuration(period));
    }

    @Override
    public ScheduledTask runAtFixedRate(final Location location,
                                        final Consumer<ScheduledTask> task,
                                        final Duration period) {
        return this.runAtFixedRate(location,
                task,
                Tick.of(1),
                period);
    }

    @Override
    protected void cancelTasksUnsafe() {
        this.tasks.forEach(ScheduledTask::cancel);
    }
}
