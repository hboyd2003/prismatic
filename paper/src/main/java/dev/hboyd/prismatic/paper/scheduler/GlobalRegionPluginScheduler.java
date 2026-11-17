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
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Range;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * A wrapper around {@link io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler} which maintains ownership
 * of tasks to a {@link org.bukkit.plugin.Plugin}.
 */
public sealed interface GlobalRegionPluginScheduler extends PluginScheduler permits GlobalRegionPluginSchedulerImpl {
    /**
     * Create a global region scheduler for the given plugin.
     *
     * @param plugin the owning plugin
     * @return a global region scheduler
     */
    static GlobalRegionPluginScheduler create(final Plugin plugin) {
        return new GlobalRegionPluginSchedulerImpl(plugin);
    }

    /**
     * Schedule a task to be executed on the global region on the next tick.
     *
     * @param run the task to execute
     */
    void run(Runnable run);

    /**
     * Schedule a task to be executed on the global region on the next tick.
     *
     * @param task the task to execute
     * @return the {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask run(Consumer<ScheduledTask> task);

    /**
     * Schedule a task to be executed on the global region after the specified delay in ticks.
     *
     * @param task       the task to execute
     * @param delayTicks the time to pass before the task should be executed, in ticks
     * @return the {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runDelayed(Consumer<ScheduledTask> task, @Range(from = 1, to = Long.MAX_VALUE) long delayTicks);

    /**
     * Schedule a task to be executed on the global region after the specified delay in ticks.
     *
     * @param task  the task to execute
     * @param delay the time to pass before the task should be executed
     * @return the {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runDelayed(Consumer<ScheduledTask> task, Duration delay);

    /**
     * Schedule a task to be executed on the global region after the initial delay and repeating with the specified
     * period.
     *
     * @param task              the task to execute
     * @param initialDelayTicks the time to pass before the first execution of the task, in ticks
     * @param periodTicks       the time between each execution of the task, in ticks
     * @return The {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task,
                                 @Range(from = 1, to = Long.MAX_VALUE) long initialDelayTicks,
                                 @Range(from = 1, to = Long.MAX_VALUE) long periodTicks);

    /**
     * Schedule a task to be executed on the global region starting on the next tick and repeating with the specified
     * period.
     *
     * @param task        the task to execute
     * @param periodTicks the time between each execution, in ticks
     * @return The {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task,
                                 @Range(from = 1, to = Long.MAX_VALUE) long periodTicks);

    /**
     * Schedule a task to be executed on the global region after the initial delay and repeating with the specified
     * period.
     *
     * @param task         the task to execute
     * @param initialDelay the time to pass before the first execution of the task
     * @param period       the period between each execution of the task
     * @return The {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task,
                                 Duration initialDelay,
                                 Duration period);

    /**
     * Schedule a task to be executed on the global region starting on the next tick and repeating with the specified
     * period.
     *
     * @param task   the task to execute
     * @param period the time between each execution
     * @return The {@link ScheduledTask} that represents the scheduled task
     */
    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task, Duration period);
}
