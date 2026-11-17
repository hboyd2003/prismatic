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

import dev.hboyd.prismatic.StatefulCloseable;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.key.Namespaced;

/**
 * A scheduler tied to a {@link org.bukkit.plugin.Plugin}.
 */
public sealed interface PluginScheduler extends Namespaced, StatefulCloseable permits AbstractPluginScheduler, AsyncPluginScheduler, EntityPluginScheduler, GlobalRegionPluginScheduler, PluginSchedulerAccessor, RegionPluginScheduler {
    /**
     * Gets the namespace of the plugin tied to this scheduler.
     *
     * @return the plugin namespace
     */
    @KeyPattern.Namespace
    String namespace();

    /**
     * Cancels all tasks scheduled with this scheduler.
     */
    void cancelTasks();

    @Override
    void close();

    @Override
    boolean closed();
}
