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
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

final class PermissionTreeImpl implements PermissionTree {
    private final String namespace;
    private final char elementDelimiter;
    private final ConcurrentMap<String, PermissionNodeImpl> children = new ConcurrentHashMap<>();

    private PermissionTreeImpl(final String namespace, final char elementDelimiter) {
        this.namespace = namespace;
        this.elementDelimiter = elementDelimiter;
    }

    static PermissionTreeImpl of(final String namespace, final char elementDelimiter) {
        Objects.requireNonNull(namespace, "namespace");
        if (namespace.isEmpty() || !Key.parseableNamespace(namespace))
            throw new IllegalArgumentException("Invalid permission namespace: '" + namespace + "'");
        if (!Key.allowedInValue(elementDelimiter))
            throw new IllegalArgumentException("Invalid permission element delimiter: '" + elementDelimiter + "'");

        return new PermissionTreeImpl(namespace, elementDelimiter);
    }

    @Override
    public PermissionNode child(final String element, final String description, final PermissionDefault defaultValue) {
        return PermissionNodeImpl.createChild(this, null, this.children, element, description, defaultValue);
    }

    @Override
    public @KeyPattern.Namespace String namespace() {
        return this.namespace;
    }

    @Override
    public char elementDelimiter() {
        return this.elementDelimiter;
    }

    @Override
    public @Unmodifiable Set<PermissionNode> children() {
        return Set.copyOf(this.children.values());
    }

    @Override
    public @Nullable PermissionNode findChild(final String... elements) {
        return PermissionNodeImpl.findIn(this, this.children, elements);
    }

    @Override
    public @Nullable PermissionNode find(final Key key) {
        Objects.requireNonNull(key, "key");
        if (!this.namespace.equals(key.namespace())) return null;
        return this.findChild(key.value());
    }

    @Override
    public Stream<PermissionNode> nodes() {
        return this.children.values().stream().flatMap(PermissionNodeImpl::descendants);
    }

    @Override
    public String toString() {
        return "PermissionTree[" + this.namespace + ']';
    }
}
