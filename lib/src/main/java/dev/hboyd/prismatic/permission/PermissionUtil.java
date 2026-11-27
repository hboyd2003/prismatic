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

import net.kyori.adventure.pointer.Pointered;
import org.jetbrains.annotations.Contract;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Utilities for {@link PermissionNode}s.
 */
public final class PermissionUtil {
    private PermissionUtil() {
        /* This utility class should not be instantiated */
    }

    /**
     * Create a Brigadier requirement that checks whether a command source has the given permission using the pointered
     * map function to retrieve the pointered.
     *
     * @param <S>                  the command source type
     * @param node                 the permission
     * @param pointeredMapFunction the pointered map function
     * @return the requirement
     */
    @Contract(value = "_, _ -> new", pure = true)
    public static <S> Predicate<S> requirement(final PermissionNode node,
                                               final Function<? super S, ? extends Pointered> pointeredMapFunction) {
        Objects.requireNonNull(node, "node");
        Objects.requireNonNull(pointeredMapFunction, "pointeredMapFunction");
        return source -> node.test(pointeredMapFunction.apply(source));
    }
}
