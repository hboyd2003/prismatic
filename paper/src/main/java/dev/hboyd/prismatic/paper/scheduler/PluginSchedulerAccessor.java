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

import org.bukkit.plugin.Plugin;

/**
 * Provides access to all of a plugin's schedulers.
 */
public sealed interface PluginSchedulerAccessor extends PluginScheduler permits PluginSchedulerAccessorImpl {
    /**
     * Create a scheduler accessor for the given plugin.
     *
     * @param plugin the plugin
     * @return a scheduler accessor
     */
    static PluginSchedulerAccessor create(final Plugin plugin) {
        return new PluginSchedulerAccessorImpl(plugin);
    }

    /**
     * Get the plugin's async scheduler.
     *
     * @return the async scheduler
     */
    AsyncPluginScheduler async();

    /**
     * Get the plugin's global scheduler.
     *
     * @return the global scheduler
     */
    GlobalRegionPluginScheduler globalRegion();

    /**
     * Get the plugin's region scheduler.
     *
     * @return the region scheduler
     */
    RegionPluginScheduler region();

    /**
     * Get the plugin's entity scheduler.
     *
     * @return the entity scheduler
     */
    EntityPluginScheduler entity();

    @Override
    void close();

    @Override
    void cancelTasks();
}
