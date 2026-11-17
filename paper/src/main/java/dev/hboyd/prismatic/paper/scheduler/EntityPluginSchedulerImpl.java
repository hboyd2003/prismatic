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
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * The implementation of {@link EntityPluginScheduler}.
 */
final class EntityPluginSchedulerImpl extends AbstractPluginScheduler implements EntityPluginScheduler {
    EntityPluginSchedulerImpl(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(final Entity entity,
                           final Runnable run,
                           @Nullable final Runnable retired,
                           @Range(from = 1, to = Long.MAX_VALUE) final long delay) {
        this.checkNotClosed();

        return entity.getScheduler().execute(this.plugin, this.guard(run), this.guardRetired(retired), delay);
    }

    @Override
    public @Nullable ScheduledTask run(final Entity entity,
                                       final Consumer<ScheduledTask> task,
                                       @Nullable final Runnable retired) {
        return this.runDelayed(entity, task, retired, 1L);
    }

    @Override
    public @Nullable ScheduledTask runDelayed(final Entity entity,
                                              final Consumer<ScheduledTask> task,
                                              @Nullable final Runnable retired,
                                              @Range(from = 1, to = Long.MAX_VALUE) final long delayTicks) throws IllegalStateException {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = entity.getScheduler()
                .runDelayed(this.plugin, this.guard(task), this.guardRetired(retired), delayTicks);
        if (scheduledTask != null) this.tasks.add(scheduledTask);

        return scheduledTask;
    }

    @Override
    public @Nullable ScheduledTask runDelayed(final Entity entity,
                                              final Consumer<ScheduledTask> task,
                                              @Nullable final Runnable retired,
                                              final Duration delay) {
        return this.runDelayed(entity, task, retired, Tick.tick().fromDuration(delay));
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(final Entity entity,
                                                  final Consumer<ScheduledTask> task,
                                                  @Nullable final Runnable retired,
                                                  @Range(from = 1, to = Long.MAX_VALUE) final long initialDelayTicks,
                                                  @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        this.checkNotClosed();

        final ScheduledTask scheduledTask = entity.getScheduler()
                .runAtFixedRate(this.plugin, this.guard(task), this.guardRetired(retired), initialDelayTicks, periodTicks);
        if (scheduledTask != null) this.tasks.add(scheduledTask);

        return scheduledTask;
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(final Entity entity,
                                                  final Consumer<ScheduledTask> task,
                                                  @Nullable final Runnable retired,
                                                  @Range(from = 1, to = Long.MAX_VALUE) final long periodTicks) {
        return this.runAtFixedRate(entity, task, retired, 1L, periodTicks);
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(final Entity entity,
                                                  final Consumer<ScheduledTask> task,
                                                  @Nullable final Runnable retired,
                                                  final Duration initialDelay,
                                                  final Duration period) {
        return this.runAtFixedRate(entity,
                task,
                retired,
                Tick.tick().fromDuration(initialDelay),
                Tick.tick().fromDuration(period));
    }

    @Override
    public @Nullable ScheduledTask runAtFixedRate(final Entity entity,
                                                  final Consumer<ScheduledTask> task,
                                                  @Nullable final Runnable retired,
                                                  final Duration period) {
        return this.runAtFixedRate(entity,
                task,
                retired,
                Tick.of(1),
                period);
    }

    private @Nullable Runnable guardRetired(@Nullable final Runnable retired) {
        if (retired == null) return null;

        return this.guard(retired);
    }
}
