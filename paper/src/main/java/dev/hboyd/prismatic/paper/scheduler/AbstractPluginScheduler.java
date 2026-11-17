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

import com.github.benmanes.caffeine.cache.Caffeine;
import dev.hboyd.prismatic.AbstractStatefulCloseable;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A scheduler tied to a {@link Plugin}.
 */
@SuppressWarnings("AbstractClassWithoutAbstractMethods")
public abstract sealed class AbstractPluginScheduler extends AbstractStatefulCloseable implements PluginScheduler permits AsyncPluginSchedulerImpl, EntityPluginSchedulerImpl, GlobalRegionPluginSchedulerImpl, PluginSchedulerAccessorImpl, RegionPluginSchedulerImpl {
    protected final Plugin plugin;
    protected final Set<ScheduledTask> tasks;

    protected AbstractPluginScheduler(final Plugin plugin) {
        super("scheduler");
        this.plugin = Objects.requireNonNull(plugin, "plugin");

        this.tasks = Collections.newSetFromMap(Caffeine.newBuilder()
                .weakKeys()
                .<ScheduledTask, Boolean>build()
                .asMap());
    }

    @Override
    @KeyPattern.Namespace
    public String namespace() {
        return this.plugin.namespace();
    }

    @Override
    protected void cleanup() {
        this.cancelTasksUnsafe();
    }

    @Override
    public void cancelTasks() {
        this.checkNotClosed();
        this.cancelTasksUnsafe();
    }

    /**
     * Cancels all tasks scheduled with this scheduler without checking whether this scheduler is already closed or not.
     */
    protected void cancelTasksUnsafe() {
        final var iterator = this.tasks.iterator();
        while (iterator.hasNext()) {
            final ScheduledTask task = iterator.next();
            iterator.remove();
            task.cancel();
        }
    }

    /**
     * Wraps a task so that it cancels itself instead of running once this scheduler is closed or closing.
     *
     * @param task the task
     * @return the guarded task
     */
    protected final Consumer<ScheduledTask> guard(final Consumer<ScheduledTask> task) {
        return scheduledTask -> {
            if (this.closed()) {
                scheduledTask.cancel();
                return;
            }
            task.accept(scheduledTask);
        };
    }

    /**
     * Wraps a runnable so that it does nothing once this scheduler is closed or closing.
     *
     * @param runnable the runnable
     * @return the guarded runnable
     */
    protected final Runnable guard(final Runnable runnable) {
        return () -> {
            if (!this.closed()) runnable.run();
        };
    }
}
