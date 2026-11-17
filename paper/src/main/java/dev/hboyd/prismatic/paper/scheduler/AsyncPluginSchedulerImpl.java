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
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Range;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * The implementation of {@link AsyncPluginScheduler}.
 */
final class AsyncPluginSchedulerImpl extends AbstractPluginScheduler implements AsyncPluginScheduler {

    AsyncPluginSchedulerImpl(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public ScheduledTask runNow(final Consumer<ScheduledTask> task) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = Bukkit.getAsyncScheduler().runNow(this.plugin, this.guard(task));
        this.tasks.add(scheduledTask);
        return scheduledTask;
    }

    @Override
    public ScheduledTask runDelayed(final Consumer<ScheduledTask> task,
                                    @Range(from = 1, to = Long.MAX_VALUE) final long delay,
                                    final TimeUnit unit) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = Bukkit.getAsyncScheduler()
                .runDelayed(this.plugin, this.guard(task), delay, unit);
        this.tasks.add(scheduledTask);
        return scheduledTask;
    }

    @Override
    public ScheduledTask runDelayed(final Consumer<ScheduledTask> task, final Duration delay) {
        return this.runDelayed(task, delay.toNanos(), TimeUnit.NANOSECONDS);
    }

    @Override
    public ScheduledTask runAtFixedRate(final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long initialDelay,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long period,
                                        final TimeUnit unit) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = Bukkit.getAsyncScheduler()
                .runAtFixedRate(this.plugin, this.guard(task), initialDelay, period, unit);
        this.tasks.add(scheduledTask);
        return scheduledTask;
    }

    @Override
    public ScheduledTask runAtFixedRate(final Consumer<ScheduledTask> task,
                                        @Range(from = 1, to = Long.MAX_VALUE) final long period,
                                        final TimeUnit unit) {
        return this.runAtFixedRate(task, Duration.of(period, unit.toChronoUnit()));
    }

    @Override
    public ScheduledTask runAtFixedRate(final Consumer<ScheduledTask> task,
                                        final Duration initialDelay,
                                        final Duration period) {
        return this.runAtFixedRate(task, initialDelay.toNanos(), period.toNanos(), TimeUnit.NANOSECONDS);
    }

    @Override
    public ScheduledTask runAtFixedRate(final Consumer<ScheduledTask> task,
                                        final Duration period) {
        return this.runAtFixedRate(task, Tick.of(1L), period);
    }
}
