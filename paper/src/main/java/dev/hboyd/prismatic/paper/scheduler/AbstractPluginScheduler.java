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

import dev.hboyd.prismatic.AbstractStatefulCloseable;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

/**
 * A scheduler tied to a {@link Plugin}.
 */
public abstract sealed class AbstractPluginScheduler extends AbstractStatefulCloseable implements PluginScheduler permits AsyncPluginSchedulerImpl, EntityPluginSchedulerImpl, GlobalRegionPluginSchedulerImpl, RegionPluginSchedulerImpl {
    protected final Plugin plugin;

    protected AbstractPluginScheduler(final Plugin plugin) {
        super("scheduler");
        this.plugin = Objects.requireNonNull(plugin, "plugin");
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
    protected abstract void cancelTasksUnsafe();
}
