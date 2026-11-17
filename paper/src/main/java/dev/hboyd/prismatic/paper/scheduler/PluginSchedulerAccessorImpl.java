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
 * The implementation of {@link PluginSchedulerAccessor}.
 */
final class PluginSchedulerAccessorImpl extends AbstractPluginScheduler implements PluginSchedulerAccessor {
    private final AsyncPluginSchedulerImpl asyncPluginScheduler;
    private final GlobalRegionPluginSchedulerImpl globalRegionPluginScheduler;
    private final RegionPluginSchedulerImpl regionPluginScheduler;
    private final EntityPluginSchedulerImpl entityPluginScheduler;

    PluginSchedulerAccessorImpl(final Plugin plugin) {
        super(plugin);

        this.asyncPluginScheduler = new AsyncPluginSchedulerImpl(plugin);
        this.globalRegionPluginScheduler = new GlobalRegionPluginSchedulerImpl(plugin);
        this.regionPluginScheduler = new RegionPluginSchedulerImpl(plugin);
        this.entityPluginScheduler = new EntityPluginSchedulerImpl(plugin);
    }

    @Override
    public AsyncPluginScheduler async() {
        this.checkNotClosed();

        return this.asyncPluginScheduler;
    }

    @Override
    public GlobalRegionPluginScheduler globalRegion() {
        this.checkNotClosed();

        return this.globalRegionPluginScheduler;
    }

    @Override
    public RegionPluginScheduler region() {
        this.checkNotClosed();

        return this.regionPluginScheduler;
    }

    @Override
    public EntityPluginScheduler entity() {
        this.checkNotClosed();

        return this.entityPluginScheduler;
    }

    @Override
    protected void cleanup() {
        this.asyncPluginScheduler.close();
        this.globalRegionPluginScheduler.close();
        this.regionPluginScheduler.close();
        this.entityPluginScheduler.close();
    }

    @Override
    protected void cancelTasksUnsafe() {
        this.asyncPluginScheduler.cancelTasksUnsafe();
        this.globalRegionPluginScheduler.cancelTasksUnsafe();
        this.regionPluginScheduler.cancelTasksUnsafe();
        this.entityPluginScheduler.cancelTasksUnsafe();
    }
}
