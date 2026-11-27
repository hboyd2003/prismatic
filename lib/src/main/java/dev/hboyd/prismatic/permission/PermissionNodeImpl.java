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
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.pointer.Pointered;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class PermissionNodeImpl implements PermissionNode {
    static final Comparator<PermissionNode> COMPARATOR = PermissionNodeImpl::compare;

    private final PermissionTreeImpl tree;
    private final @Nullable PermissionNodeImpl parent;
    private final PathedKey key;
    private final String description;
    private final boolean grantedByDefault;
    private final ConcurrentMap<String, PermissionNodeImpl> children = new ConcurrentHashMap<>();

    private PermissionNodeImpl(
            final PermissionTreeImpl tree,
            final @Nullable PermissionNodeImpl parent,
            final PathedKey key,
            final String description,
            final boolean grantedByDefault
    ) {
        this.tree = Objects.requireNonNull(tree, "tree");
        this.parent = parent;
        this.key = Objects.requireNonNull(key, "key");
        this.description = Objects.requireNonNull(description, "description");
        this.grantedByDefault = grantedByDefault;
    }

    static PermissionNodeImpl createChild(final PermissionTreeImpl tree,
                                          final @Nullable PermissionNodeImpl parent,
                                          final ConcurrentMap<String, PermissionNodeImpl> siblings,
                                          final String element,
                                          final String description,
                                          final PermissionDefault defaultValue) {
        Objects.requireNonNull(element, "element");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(defaultValue, "defaultValue");
        if (element.indexOf(tree.elementDelimiter()) >= 0) {
            throw new IllegalArgumentException("Element cannot contain the element delimiter"); // TODO: Re-word this
        }

        final PathedKey childKey = parent == null
                ? PathedKey.of(tree.namespace(), tree.elementDelimiter(), element)
                : parent.key.then(element);

        final PermissionNodeImpl child = new PermissionNodeImpl(tree, parent, childKey, description, defaultValue.granted());
        if (siblings.putIfAbsent(element, child) != null) {
            throw new IllegalArgumentException((parent == null ? tree.toString() : "Permission " + parent.key)
                    + " already has a child '" + element + "'");
        }
        return child;
    }

    static @Nullable PermissionNodeImpl findIn(final PermissionTreeImpl tree,
                                               final Map<String, PermissionNodeImpl> children,
                                               final String... elements) {
        final Pattern delimiter = Pattern.compile(Pattern.quote(String.valueOf(tree.elementDelimiter())));
        Map<String, PermissionNodeImpl> currentChildren = children;
        PermissionNodeImpl node = null;
        for (final String element : elements) {
            for (final String splitElement : delimiter.split(Objects.requireNonNull(element, "element"), -1)) {
                node = currentChildren.get(splitElement);
                if (node == null) return null;
                currentChildren = node.children;
            }
        }
        return node;
    }

    @Override
    public PermissionNode child(final String element, final String description, final PermissionDefault defaultValue) {
        return createChild(this.tree, this, this.children, element, description, defaultValue);
    }

    @Override
    public PathedKey key() {
        return this.key;
    }

    @Override
    public PermissionTree tree() {
        return this.tree;
    }

    @Override
    public @KeyPattern.Namespace String namespace() {
        return this.tree.namespace();
    }

    @Override
    public char elementDelimiter() {
        return this.tree.elementDelimiter();
    }

    @Override
    public String description() {
        return this.description;
    }

    @Override
    public PermissionDefault defaultValue() {
        return PermissionDefault.of(this.grantedByDefault);
    }

    @Override
    public @Nullable PermissionNode parent() {
        return this.parent;
    }

    @Override
    public PermissionNodeImpl parent(final int n) {
        if (n < 0) throw new IndexOutOfBoundsException("Negative number of levels: " + n);
        PermissionNodeImpl node = this;
        for (int i = 0; i < n; i++) {
            node = node.parent;
            if (node == null)
                throw new IndexOutOfBoundsException("Permission " + this.key.asString() + " has fewer than " + n + " ancestors");
        }
        return node;
    }

    @Override
    public PermissionNodeImpl topLevel() {
        PermissionNodeImpl node = this;
        while (node.parent != null) node = node.parent;
        return node;
    }

    @Override
    public int depth() {
        return this.key.depth();
    }

    @Override
    public @Unmodifiable Set<PermissionNode> children() {
        return Set.copyOf(this.children.values());
    }

    @Override
    public @Nullable PermissionNode findChild(final String... elements) {
        if (elements.length == 0) return this;
        return findIn(this.tree, this.children, elements);
    }

    @Override
    public @Unmodifiable List<PermissionNode> ancestors() {
        final PermissionNode[] ancestors = new PermissionNode[this.depth() + 1];
        PermissionNodeImpl node = this;
        for (int i = ancestors.length - 1; i >= 0 && node != null; i--) {
            ancestors[i] = node;
            node = node.parent;
        }
        return List.of(ancestors);
    }

    @Override
    public Stream<PermissionNode> descendants() {
        return Stream.concat(Stream.of(this),
                this.children.values().stream().flatMap(PermissionNodeImpl::descendants));
    }

    @Override
    public boolean isDescendantOf(final PermissionNode node) {
        Objects.requireNonNull(node, "node");
        for (PermissionNodeImpl ancestor = this.parent; ancestor != null; ancestor = ancestor.parent) {
            if (ancestor == node) return true;
        }
        return false;
    }

    private static int compare(final PermissionNode first, final PermissionNode second) {
        final int namespaceComparison = first.namespace().compareTo(second.namespace());
        if (namespaceComparison != 0) return namespaceComparison;
        return PathedKey.comparator().compare(first.key(), second.key());
    }

    @Override
    public boolean test(final Pointered pointered) {
        return pointered.get(PermissionChecker.POINTER)
                .map(checker -> checker.value(this.key.asString()).toBooleanOrElse(this.grantedByDefault))
                .orElse(false);
    }

    @Override
    public String toString() {
        return "PermissionNode[" + this.key.asString() + ']';
    }
}
