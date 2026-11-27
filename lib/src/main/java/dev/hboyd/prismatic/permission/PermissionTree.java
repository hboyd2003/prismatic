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

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.key.Namespaced;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.stream.Stream;

/**
 * A tree of {@link PermissionNode permission nodes}.
 *
 * <p>The tree holds the namespace and element delimiter shared by every node within it. It is not a permission
 * itself.</p>
 *
 * <p>Nodes can be added to a tree, but never removed.</p>
 */
@SuppressWarnings("unused")
public sealed interface PermissionTree extends Namespaced permits PermissionTreeImpl {
    /**
     * Create a tree with the given namespace and element delimiter.
     *
     * @param namespace        the namespace
     * @param elementDelimiter the element delimiter
     * @return the tree
     * @throws IllegalArgumentException when the namespace is blank or contains an invalid character, or when the
     *                                  element delimiter is not a valid key value character
     */
    @Contract(value = "_, _ -> new", pure = true)
    static PermissionTree of(@KeyPattern.Namespace final String namespace,
                             final char elementDelimiter) throws IllegalArgumentException {
        return PermissionTreeImpl.of(namespace, elementDelimiter);
    }

    /**
     * Create a tree with the given namespace and
     * {@link PermissionNode#DEFAULT_ELEMENT_DELIMITER default element delimiter}.
     *
     * @param namespace the namespace
     * @return the tree
     * @throws IllegalArgumentException when the namespace is blank or contains an invalid character
     */
    @Contract(value = "_ -> new", pure = true)
    static PermissionTree of(@KeyPattern.Namespace final String namespace) throws IllegalArgumentException {
        return of(namespace, PermissionNode.DEFAULT_ELEMENT_DELIMITER);
    }

    /**
     * Create a top-level node with the given element, description and default value.
     *
     * @param element      the element
     * @param description  the description
     * @param defaultValue the default value
     * @return the node
     * @throws IllegalArgumentException when the element is blank or contains an invalid character or the element
     *                                  delimiter, or when this tree already has a top-level node with the element
     * @see PermissionNode#child(String, String, PermissionDefault)
     */
    @Contract(value = "_, _, _ -> new", mutates = "this")
    PermissionNode child(@KeyPattern.Value String element,
                         String description,
                         PermissionDefault defaultValue) throws IllegalArgumentException;

    /**
     * Create a top-level node with the given element, description and
     * {@link PermissionNode#DEFAULT_PERMISSION_VALUE default value}.
     *
     * @param element     the element
     * @param description the description
     * @return the node
     * @throws IllegalArgumentException when the element is blank or contains an invalid character or the element
     *                                  delimiter, or when this tree already has a top-level node with the element
     * @see #child(String, String, PermissionDefault)
     */
    @Contract(value = "_, _ -> new", mutates = "this")
    default PermissionNode child(@KeyPattern.Value final String element,
                                 final String description) throws IllegalArgumentException {
        return this.child(element, description, PermissionNode.DEFAULT_PERMISSION_VALUE);
    }

    /**
     * Get the namespace shared by every node in the tree.
     *
     * @return the namespace
     */
    @Override
    @Contract(pure = true)
    @KeyPattern.Namespace String namespace();

    /**
     * Get the character that separates elements, shared by every node in the tree.
     *
     * @return the element delimiter
     */
    @Contract(pure = true)
    char elementDelimiter();

    /**
     * Get a snapshot of the top-level nodes.
     *
     * @return the top-level nodes
     */
    @Contract(pure = true)
    @Unmodifiable Set<PermissionNode> children();

    /**
     * Get the node at the given elements.
     *
     * <p>Elements will be split by the element delimiter.</p>
     *
     * @param elements the elements
     * @return the node, or {@code null} if no elements are given or there is no node at the elements
     */
    @Contract(pure = true)
    @Nullable PermissionNode findChild(String... elements);

    /**
     * Get the node with the given key.
     *
     * @param key a key
     * @return the node, or {@code null} if the key's namespace differs or there is no node at its value
     */
    @Contract(pure = true)
    @Nullable PermissionNode find(Key key);

    /**
     * Create a stream over every node in the tree.
     *
     * <p>The stream is depth-first, with each node before its children. Children are in no particular order.</p>
     *
     * @return a stream
     */
    @Contract(pure = true)
    Stream<PermissionNode> nodes();
}
