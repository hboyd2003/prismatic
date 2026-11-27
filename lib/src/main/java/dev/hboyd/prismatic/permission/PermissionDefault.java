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

package dev.hboyd.prismatic.permission;

/**
 * Who is granted a permission when no value for the permission has been assigned.
 */
public enum PermissionDefault {
    /**
     * The permission is always granted.
     */
    GRANTED,
    /**
     * The permission is always denied.
     */
    DENIED;

    /**
     * Convert the given boolean into the equivalent permission default.
     *
     * @param bool the boolean
     * @return the permission default
     */
    public static PermissionDefault of(final boolean bool) {
        return bool ? GRANTED : DENIED;
    }

    /**
     * Get whether this permission default grants the permission.
     *
     * @return a bool
     */
    public boolean granted() {
        return this == GRANTED;
    }
}
