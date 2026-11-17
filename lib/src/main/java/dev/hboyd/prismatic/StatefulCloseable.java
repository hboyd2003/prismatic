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

package dev.hboyd.prismatic;

import org.jetbrains.annotations.Contract;

/**
 * A closeable object that can be closed once and reports whether it has been.
 *
 * <p>Unlike {@link java.io.Closeable}, this is not tied to I/O; closing never throws a checked exception.</p>
 */
public interface StatefulCloseable extends AutoCloseable {
    /**
     * Get whether this is closed or currently closing.
     *
     * @return {@code true} if {@link #close()} has been called
     */
    @Contract(pure = true)
    boolean closed();

    /**
     * Close this.
     *
     * <p>Repeated calls will do nothing.</p>
     */
    @Override
    void close();
}
