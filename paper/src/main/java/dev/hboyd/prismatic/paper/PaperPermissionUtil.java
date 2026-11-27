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

package dev.hboyd.prismatic.paper;

import dev.hboyd.prismatic.permission.PermissionDefault;
import dev.hboyd.prismatic.permission.PermissionNode;
import dev.hboyd.prismatic.permission.PermissionTree;
import dev.hboyd.prismatic.permission.PermissionUtil;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.permission.PermissionChecker;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Utilities for paper {@link Permission}s.
 */
public final class PaperPermissionUtil {
    /**
     * The final element of a wildcard permission's name.
     */
    public static final String WILDCARD_ELEMENT = "*";

    private PaperPermissionUtil() {
        /* This utility class should not be instantiated */
    }

    /**
     * Register every node in the given tree with the plugin manager, along with wildcard permissions.
     *
     * <p>Each node is registered as its own permission with no children, so its default value applies to it alone.</p>
     *
     * <p>Wildcards are registered for the tree, named {@code <namespace>:*}. A wildcard grants every node below it,
     * but not the node it is named after, and is never granted by default.</p>
     *
     * <p>A permission already registered under a node's or wildcard's name is replaced, unless it is identical. This
     * can be called any number of times, and registers any nodes created since it was last called.</p>
     *
     * @param tree a tree
     * @throws IllegalStateException when called before the server exists or off the main thread
     */
    @SuppressWarnings("UnstableApiUsage")
    public static void register(final PermissionTree tree) throws IllegalStateException {
        Objects.requireNonNull(tree, "tree");

        //noinspection ConstantValue
        if (Bukkit.getServer() == null)
            throw new IllegalStateException("Permissions cannot be registered before the server exists");
        if (!Bukkit.isGlobalTickThread())
            throw new IllegalStateException("Permissions can only be registered on the main thread, not "
                    + Thread.currentThread().getName());

        final PluginManager pluginManager = Bukkit.getPluginManager();
        final List<Permission> toAdd = new ArrayList<>();

        final Set<PermissionNode> children = tree.children();
        if (!children.isEmpty()) {
            replace(pluginManager, createWildcard(wildcardName(tree),
                    "Grants every " + tree.namespace() + " permission", children), toAdd);
        }
        for (final PermissionNode node : children) collect(pluginManager, node, toAdd);

        pluginManager.addPermissions(toAdd);
    }

    /**
     * Register every node in the given node's tree with the plugin manager, along with wildcard permissions.
     *
     * @param node a node in the tree
     * @throws IllegalStateException when called before the server exists or off the main thread
     * @see #register(PermissionTree)
     */
    public static void register(final PermissionNode node) throws IllegalStateException {
        register(node.tree());
    }

    /**
     * Get the name of the wildcard permission that {@link #register(PermissionTree)} registers for the given tree.
     *
     * @param tree a tree
     * @return the wildcard name, {@code <namespace>:*}
     */
    @Contract(pure = true)
    public static String wildcardName(final PermissionTree tree) {
        return tree.namespace() + Key.DEFAULT_SEPARATOR + WILDCARD_ELEMENT;
    }

    /**
     * Get the name of the wildcard permission that {@link #register(PermissionTree)} registers for the given node.
     *
     * <p>The wildcard is only registered while the node has children.</p>
     *
     * @param node a node
     * @return the wildcard name, {@code <node name><delimiter>*}
     */
    @Contract(pure = true)
    public static String wildcardName(final PermissionNode node) {
        return node.key().asString() + node.elementDelimiter() + WILDCARD_ELEMENT;
    }

    /**
     * Create a Bukkit permission with the given node's name, description and default value.
     *
     * <p>The permission is a copy, not the one registered by {@link #register(PermissionTree)}. It has no children,
     * as those are granted by wildcards.</p>
     *
     * @param node a node
     * @return the permission
     */
    @Contract(value = "_ -> new", pure = true)
    public static Permission toBukkit(final PermissionNode node) {
        return new Permission(node.key().asString(), node.description(), toBukkit(node.defaultValue()));
    }

    /**
     * Get the Bukkit equivalent of the given default value.
     *
     * <p></p>
     * Mapping:
     * <ul>
     *     <li>{@link PermissionDefault#GRANTED} is mapped to {@link org.bukkit.permissions.PermissionDefault#TRUE}</li>
     *     <li>{@link PermissionDefault#DENIED} is mapped to {@link org.bukkit.permissions.PermissionDefault#OP}</li>
     * </ul>
     *
     * @param defaultValue a default value
     * @return the Bukkit default value
     */
    @Contract(pure = true)
    public static org.bukkit.permissions.PermissionDefault toBukkit(final PermissionDefault defaultValue) {
        return switch (defaultValue) {
            case GRANTED -> org.bukkit.permissions.PermissionDefault.TRUE;
            case DENIED -> org.bukkit.permissions.PermissionDefault.OP;
        };
    }

    /**
     * Get whether the given command sender has the given permission node.
     *
     * <p>This method is a temporary workaround to fix Paper's internal {@code NullCommandSender} not overriding
     * {@link net.kyori.adventure.pointer.Pointered} which is what permission nodes use to check permissions.</p>
     *
     * @param commandSender  the command sender
     * @param permissionNode the permission node
     * @return {@code true} if the command sender has the permission node
     */
    @ApiStatus.Experimental
    public static boolean hasPermission(final CommandSender commandSender, final PermissionNode permissionNode) {
        Objects.requireNonNull(commandSender, "commandSender");
        Objects.requireNonNull(permissionNode, "permissionNode");
        return commandSender.pointers().get(PermissionChecker.POINTER)
                .map(_ -> permissionNode.test(commandSender))
                .orElse(commandSender.hasPermission(permissionNode.key().asString()));
    }

    /**
     * Create a Brigadier requirement that checks whether a command source's sender has the given permission.
     *
     * @param node the permission
     * @return the requirement
     * @see PermissionUtil#requirement(PermissionNode, java.util.function.Function)
     */
    @Contract(value = "_ -> new", pure = true)
    public static Predicate<CommandSourceStack> requirement(final PermissionNode node) {
        return PermissionUtil.requirement(node, CommandSourceStack::getSender);
    }

    private static void collect(final PluginManager pluginManager,
                                final PermissionNode node,
                                final List<Permission> toAdd) {
        replace(pluginManager, toBukkit(node), toAdd);

        final Set<PermissionNode> children = node.children();
        if (!children.isEmpty()) {
            replace(pluginManager, createWildcard(wildcardName(node),
                    "Grants every permission below " + node.key().asString(), children), toAdd);
        }

        for (final PermissionNode child : children) collect(pluginManager, child, toAdd);
    }

    private static Permission createWildcard(final String name,
                                             final String description,
                                             final Set<PermissionNode> children) {
        final Map<String, Boolean> childNames = new HashMap<>();
        for (final PermissionNode child : children) {
            childNames.put(child.key().asString(), true);
            // Granting the child's wildcard rather than listing every descendant keeps each wildcard small.
            if (!child.children().isEmpty()) childNames.put(wildcardName(child), true);
        }
        return new Permission(name, description, org.bukkit.permissions.PermissionDefault.FALSE, childNames);
    }

    private static void replace(final PluginManager pluginManager,
                                final Permission permission,
                                final List<Permission> toAdd) {
        final Permission existing = pluginManager.getPermission(permission.getName());
        // Replacing an identical permission would only recalculate permissibles for nothing.
        if (existing == null
                || existing.getDescription().equals(permission.getDescription())
                || existing.getDefault() == permission.getDefault()
                || existing.getChildren().equals(permission.getChildren())) {
            if (existing != null) unregister(pluginManager, existing);
            toAdd.add(permission);
        }
    }

    private static void unregister(final PluginManager pluginManager, final Permission permission) {
        // Removing a permission leaves it in the default permission sets, so clear its default first.
        if (permission.getDefault() != org.bukkit.permissions.PermissionDefault.FALSE)
            permission.setDefault(org.bukkit.permissions.PermissionDefault.FALSE);
        pluginManager.removePermission(permission);
    }
}
