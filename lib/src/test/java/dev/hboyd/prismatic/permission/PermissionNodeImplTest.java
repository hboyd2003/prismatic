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
import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.pointer.Pointers;
import net.kyori.adventure.util.TriState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PermissionNodeImplTest {

    @Test
    void treeHoldsNamespaceAndDelimiter() {
        final PermissionTree tree = PermissionTree.of("example");
        assertEquals("example", tree.namespace());
        assertEquals('.', tree.elementDelimiter());
        assertTrue(tree.children().isEmpty());
    }

    @Test
    void topLevelNodesHaveKeys() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");

        assertEquals(PathedKey.of("example", "command"), commandsNode.key());
        assertTrue(commandsNode.isTopLevel());
        assertNull(commandsNode.parent());
        assertSame(tree, commandsNode.tree());
        assertEquals(0, commandsNode.depth());
        assertEquals(Set.of(commandsNode), tree.children());
    }

    @Test
    void childrenAreNamedByKeys() {
        final PermissionTree tree = PermissionTree.of("dev.hboyd.example");
        final PermissionNode myCommandNode = tree.child("command", "Commands").child("my_command", "My command");

        assertEquals(PathedKey.of("dev.hboyd.example", "command", "my_command"), myCommandNode.key());
        assertEquals(1, myCommandNode.depth());
        assertFalse(myCommandNode.isTopLevel());
        assertEquals(PermissionDefault.DENIED, myCommandNode.defaultValue());
    }

    @Test
    void customDelimiterIsInherited() {
        final PermissionTree tree = PermissionTree.of("example", '/');
        final PermissionNode node = tree.child("command", "Commands").child("my_command.sub", "My subcommand");

        assertEquals('/', node.elementDelimiter());
        assertEquals('/', node.key().elementDelimiter());
        assertEquals(2, node.key().size());
    }

    @ParameterizedTest
    @ValueSource(chars = {':', '*', 'A', '%'})
    void invalidDelimiterIsRejected(final char delimiter) {
        assertThrows(IllegalArgumentException.class, () -> PermissionTree.of("example", delimiter));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Upper", "a b", "a:b", "*"})
    void invalidNamespaceIsRejected(final String namespace) {
        assertThrows(IllegalArgumentException.class, () -> PermissionTree.of(namespace));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "a.b", "Upper", "a:b", "*"})
    void invalidElementIsRejected(final String element) {
        final PermissionTree tree = PermissionTree.of("example");
        assertThrows(IllegalArgumentException.class, () -> tree.child(element, "Top"));
        final PermissionNode node = tree.child("node", "Node");
        assertThrows(IllegalArgumentException.class, () -> node.child(element, "Child"));
    }

    @Test
    void duplicateChildIsRejected() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");
        assertThrows(IllegalArgumentException.class, () -> tree.child("command", "Again"));
        commandsNode.child("my_command", "My command");
        assertThrows(IllegalArgumentException.class, () -> commandsNode.child("my_command", "Again"));
    }

    @Test
    void findChildSplitsOnDelimiter() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");
        final PermissionNode myCommandNode = commandsNode.child("my_command", "My command");

        assertSame(myCommandNode, tree.findChild("command", "my_command"));
        assertSame(myCommandNode, tree.findChild("command.my_command"));
        assertSame(myCommandNode, commandsNode.findChild("my_command"));
        assertSame(commandsNode, commandsNode.findChild());
        assertNull(tree.findChild());
        assertNull(tree.findChild("command.missing"));
        assertNull(tree.findChild("command."));
    }

    @Test
    void findByKey() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");
        final PermissionNode myCommandNode = commandsNode.child("my_command", "My command");

        assertSame(myCommandNode, tree.find(Key.key("example", "command.my_command")));
        assertSame(myCommandNode, commandsNode.find(Key.key("example", "command.my_command")));
        assertSame(commandsNode, myCommandNode.find(commandsNode.key()));
        assertNull(tree.find(Key.key("other", "command.my_command")));
    }

    @Test
    void ancestryAndDescendants() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");
        final PermissionNode myCommandNode = commandsNode.child("my_command", "My command");
        final PermissionNode all = myCommandNode.child("all", "All");
        final PermissionNode otherNode = tree.child("other_node", "Other");

        assertEquals(List.of(commandsNode, myCommandNode, all), all.ancestors());
        assertSame(commandsNode, all.parent(2));
        assertSame(commandsNode, all.topLevel());
        assertSame(commandsNode, commandsNode.topLevel());
        assertThrows(IndexOutOfBoundsException.class, () -> all.parent(3));
        assertTrue(all.isDescendantOf(commandsNode));
        assertTrue(commandsNode.isAncestorOf(all));
        assertFalse(all.isDescendantOf(all));
        assertFalse(all.isDescendantOf(otherNode));
        assertEquals(Set.of(commandsNode, myCommandNode, all), Set.copyOf(commandsNode.descendants().toList()));
        assertEquals(Set.of(commandsNode, myCommandNode, all, otherNode), Set.copyOf(tree.nodes().toList()));
    }

    @Test
    void sortsByNamespaceThenElementByElement() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode a = tree.child("a", "A");
        final PermissionNode aDashB = tree.child("a-b", "A-B");
        final PermissionNode aB = a.child("b", "B");
        final PermissionNode other = PermissionTree.of("aaa").child("z", "Z");

        final List<PermissionNode> nodes = new ArrayList<>(List.of(aDashB, other, aB, a));
        Collections.sort(nodes);
        assertEquals(List.of(other, a, aB, aDashB), nodes);
    }

    @Test
    void testUsesPermissionChecker() {
        final PermissionTree tree = PermissionTree.of("example");
        final PermissionNode commandsNode = tree.child("command", "Commands");
        final PermissionNode myCommandNode = commandsNode.child("my_command", "My command");
        final Pointered granted = pointered(Set.of("example:command"));

        assertTrue(commandsNode.test(granted));
        assertFalse(myCommandNode.test(granted));
        assertFalse(commandsNode.test(new Pointered() {
        }));
    }

    private static Pointered pointered(final Set<String> permissions) {
        final PermissionChecker checker = permission -> TriState.byBoolean(permissions.contains(permission));
        final Pointers pointers = Pointers.builder().withStatic(PermissionChecker.POINTER, checker).build();
        return new Pointered() {
            @Override
            public Pointers pointers() {
                return pointers;
            }
        };
    }
}
