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

import dev.hboyd.prismatic.key.PathedKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.key.Keyed;
import net.kyori.adventure.key.Namespaced;
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.pointer.Pointered;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * A node in a {@link PermissionTree tree} of permissions.
 *
 * <p>Each node is keyed by a {@link PathedKey} in the tree's namespace. Its key is its parent's key with its own
 * element appended, or just its own element for a top-level node.</p>
 *
 * <p>A node is immutable but its children can be added to.</p>
 */
@SuppressWarnings("unused")
public sealed interface PermissionNode extends Namespaced, Keyed, Predicate<Pointered>, Comparable<PermissionNode>
        permits PermissionNodeImpl {
    /**
     * Default value used when none is given.
     */
    PermissionDefault DEFAULT_PERMISSION_VALUE = PermissionDefault.DENIED;

    /**
     * Default delimiter used to separate elements.
     */
    char DEFAULT_ELEMENT_DELIMITER = PathedKey.DEFAULT_ELEMENT_DELIMITER;

    /**
     * Create a child node with the given element, description and default value.
     *
     * <p>Unlike {@link PathedKey#then(String...)}, the element is not split on the element delimiter. Each level of
     * the tree must be created as its own node.</p>
     *
     * @param element      the element
     * @param description  the description
     * @param defaultValue the default value
     * @return the child node
     * @throws IllegalArgumentException when the element is blank or contains an invalid character or the element
     *                                  delimiter, or when this node already has a child with the element
     */
    @Contract(value = "_, _, _ -> new", mutates = "this")
    PermissionNode child(@KeyPattern.Value String element,
                         String description,
                         PermissionDefault defaultValue) throws IllegalArgumentException;

    /**
     * Create a child node with the given element, description and {@link #DEFAULT_PERMISSION_VALUE} as the default
     * permission value.
     *
     * @param element     the element
     * @param description the description
     * @return the child node
     * @throws IllegalArgumentException when the element is blank or contains an invalid character or the element
     *                                  delimiter, or when this node already has a child with the element
     * @see #child(String, String, PermissionDefault)
     */
    @Contract(value = "_, _ -> new", mutates = "this")
    default PermissionNode child(@KeyPattern.Value final String element,
                                 final String description) throws IllegalArgumentException {
        return this.child(element, description, DEFAULT_PERMISSION_VALUE);
    }

    /**
     * Get the key.
     *
     * @return the key
     */
    @Override
    @Contract(pure = true)
    PathedKey key();

    /**
     * Get the tree this node belongs to.
     *
     * @return the tree
     */
    @Contract(pure = true)
    PermissionTree tree();

    /**
     * Get the namespace.
     *
     * @return the namespace
     */
    @Override
    @Contract(pure = true)
    @KeyPattern.Namespace String namespace();

    /**
     * Get the character that separates elements.
     *
     * @return the element delimiter
     */
    @Contract(pure = true)
    char elementDelimiter();

    /**
     * Get the description.
     *
     * @return the description
     */
    @Contract(pure = true)
    String description();

    /**
     * Get the default permission value.
     *
     * @return the default value
     */
    @Contract(pure = true)
    PermissionDefault defaultValue();

    /**
     * Get whether this is a top-level node.
     *
     * @return {@code true} if this node has no parent
     */
    @Contract(pure = true)
    default boolean isTopLevel() {
        return this.parent() == null;
    }

    /**
     * Get the parent node.
     *
     * @return the parent node, or {@code null} if this is a top-level node
     */
    @Contract(pure = true)
    @Nullable PermissionNode parent();

    /**
     * Get the ancestor {@code n} levels above this node.
     *
     * <p>{@code parent(0)} is this node and {@code parent(1)} is the same as {@link #parent()}.</p>
     *
     * @param n the number of levels
     * @return the ancestor
     * @throws IndexOutOfBoundsException when {@code n} is negative or greater than the {@link #depth() depth}
     */
    @Contract(pure = true)
    PermissionNode parent(int n) throws IndexOutOfBoundsException;

    /**
     * Get the top-level ancestor of this node.
     *
     * @return the top-level ancestor, or this node if it is top-level
     */
    @Contract(pure = true)
    PermissionNode topLevel();

    /**
     * Get the number of ancestors this node has.
     *
     * <p>A top-level node has a depth of {@code 0}. This is the same as the {@link PathedKey#depth() depth} of its
     * key.</p>
     *
     * @return the depth
     */
    @Contract(pure = true)
    int depth();

    /**
     * Get a set of all children in this node.
     *
     * @return the children
     */
    @Contract(pure = true)
    @Unmodifiable Set<PermissionNode> children();

    /**
     * Get the descendant at the given elements, relative to this node.
     *
     * <p>Elements will be split by the element delimiter.</p>
     *
     * @param elements the elements
     * @return the descendant, or {@code null} if there is no node at the elements
     */
    @Contract(pure = true)
    @Nullable PermissionNode findChild(String... elements);

    /**
     * Get the node in this node's tree with the given key.
     *
     * @param key a key
     * @return the node
     * @see PermissionTree#find(Key)
     */
    @Contract(pure = true)
    default @Nullable PermissionNode find(final Key key) {
        return this.tree().find(key);
    }

    /**
     * Get an unmodifiable list of the nodes from the top-level ancestor to this node.
     *
     * <p>The first node is the top-level ancestor and the last node is this node.</p>
     *
     * @return the nodes
     */
    @Contract(pure = true)
    @Unmodifiable List<PermissionNode> ancestors();

    /**
     * Create a stream over this node and every descendant.
     *
     * <p>The stream is depth-first, with each node before its children. Children are in no particular order.</p>
     *
     * @return a stream
     */
    @Contract(pure = true)
    Stream<PermissionNode> descendants();

    /**
     * Get whether this node is below the given node in the same tree.
     *
     * <p>Nodes are compared by identity, so a node is not a descendant of itself, or of a node in another tree with
     * the same name.</p>
     *
     * @param node a node
     * @return {@code true} if the given node is an ancestor of this node
     */
    @Contract(pure = true)
    boolean isDescendantOf(PermissionNode node);

    /**
     * Get whether this node is above the given node in the same tree.
     *
     * @param node a node
     * @return {@code true} if the given node is a descendant of this node
     * @see #isDescendantOf(PermissionNode)
     */
    @Contract(pure = true)
    default boolean isAncestorOf(final PermissionNode node) {
        return node.isDescendantOf(this);
    }

    /**
     * Get the comparator.
     *
     * <p>Nodes are sorted by namespace, then element by element.</p>
     *
     * <p>The order is not consistent with {@link Object#equals(Object) equals}, since nodes in different trees with
     * the same name compare as equal.</p>
     *
     * @return a comparator
     */
    @Contract(pure = true)
    static Comparator<PermissionNode> comparator() {
        return PermissionNodeImpl.COMPARATOR;
    }

    @Override
    @Contract(pure = true)
    default int compareTo(final PermissionNode that) {
        return comparator().compare(this, that);
    }

    /**
     * Test whether the given pointered has this permission, using its
     * {@link PermissionChecker#POINTER permission checker}.
     *
     * @param pointered the pointered, e.g. a player
     * @return {@code true} if the pointered has a permission checker and has this permission
     */
    @Override
    @Contract(pure = true)
    boolean test(Pointered pointered);
}
