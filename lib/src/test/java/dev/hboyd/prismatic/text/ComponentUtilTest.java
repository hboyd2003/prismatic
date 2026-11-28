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

package dev.hboyd.prismatic.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ComponentUtilTest {

    private static TextColor randomTextColor() {
        return TextColor.color(ThreadLocalRandom.current().nextInt(256),
                ThreadLocalRandom.current().nextInt(256),
                ThreadLocalRandom.current().nextInt(256));
    }

    @ParameterizedTest
    @EnumSource(TextDecoration.class)
    void stripColorOnlyStripsColor(final TextDecoration textDecoration) {
        final TextColor textColor = randomTextColor();
        final TextComponent component = Component.text(textDecoration.name().toLowerCase(),
                Style.style()
                        .color(textColor)
                        .decorate(textDecoration).build());

        final Component strippedComponent = ComponentUtil.stripColor(component);

        assertEquals(0, strippedComponent.children().size());
        assertEquals(TextDecoration.State.TRUE, strippedComponent.decoration(textDecoration));
        assertTrue(strippedComponent.hasDecoration(textDecoration), "Expected stripped component to have " + textDecoration);
        assertNull(strippedComponent.color());
    }

    private static List<Component> split(final Component component, final String regex) {
        return ComponentUtil.split(component, Pattern.compile(regex));
    }

    private static Component flattened(final Component... children) {
        return Component.text().append(children).build();
    }

    @Test
    void splitWithoutMatchReturnsWholeComponent() {
        assertEquals(
                List.of(flattened(Component.text("abc"))),
                split(Component.text("abc"), ","));
    }

    @Test
    void splitWithinSingleStyle() {
        assertEquals(
                List.of(flattened(Component.text("a", NamedTextColor.RED)), flattened(Component.text("b", NamedTextColor.RED))),
                split(Component.text("a,b", NamedTextColor.RED), ","));
    }

    @Test
    void splitDelimiterSpanningStyles() {
        final Component component = Component.text("a,")
                .append(Component.text(" b", NamedTextColor.RED))
                .append(Component.text(", c, "))
                .append(Component.text("d", NamedTextColor.RED));

        assertEquals(
                List.of(
                        flattened(Component.text("a")),
                        flattened(Component.text("b", NamedTextColor.RED)),
                        flattened(Component.text("c")),
                        flattened(Component.text("d", NamedTextColor.RED))),
                split(component, ", "));
    }

    @Test
    void splitDropsSegmentCoveredByDelimiter() {
        final Component component = Component.text("a")
                .append(Component.text(",", NamedTextColor.BLUE))
                .append(Component.text("b"));

        assertEquals(
                List.of(flattened(Component.text("a")), flattened(Component.text("b"))),
                split(component, ","));
    }

    @Test
    void splitPartSpanningStylesKeepsEachStyle() {
        final Component component = Component.text("x")
                .append(Component.text("y", NamedTextColor.RED))
                .append(Component.text("z,w"));

        assertEquals(
                List.of(
                        flattened(Component.text("x"), Component.text("y", NamedTextColor.RED), Component.text("z")),
                        flattened(Component.text("w"))),
                split(component, ","));
    }

    @Test
    void splitChildInheritsParentStyle() {
        final Component component = Component.text("a", NamedTextColor.RED)
                .append(Component.text(",b", Style.style(TextDecoration.BOLD)));

        assertEquals(
                List.of(
                        flattened(Component.text("a", NamedTextColor.RED)),
                        flattened(Component.text("b", Style.style(NamedTextColor.RED, TextDecoration.BOLD)))),
                split(component, ","));
    }

    @Test
    void splitJoinsAdjacentEqualStyles() {
        final Component component = Component.text("a,b")
                .append(Component.text("c"))
                .append(Component.text("d"));

        assertEquals(
                List.of(flattened(Component.text("a")), flattened(Component.text("bcd"))),
                split(component, ","));
    }

    @Test
    void splitKeepsEmptyAndTrailingParts() {
        assertEquals(
                List.of(flattened(), flattened(Component.text("x")), flattened(), flattened()),
                split(Component.text("\nx\n\n"), "\n"));
    }

    @Test
    void splitZeroWidthMatchAtStartAddsNoLeadingflattened() {
        // matches "abc".split("", -1): [a, b, c, ""]
        assertEquals(
                List.of(flattened(Component.text("a")), flattened(Component.text("b")), flattened(Component.text("c")), flattened()),
                split(Component.text("abc"), ""));
    }

    private static Stream<Arguments> splitMatchesStringSplit() {
        return Stream.of(
                Arguments.of("a,b,c", ","),
                Arguments.of("a, b,  c", ",\\s*"),
                Arguments.of(",a,,b,", ","),
                Arguments.of("\nline one\n\nline two\n", "\n"),
                Arguments.of("abc", ""),
                Arguments.of("abc", "x"),
                Arguments.of("a--b----c", "-+"),
                Arguments.of("one two  three", "(?<=o) "),
                Arguments.of("", ","));
    }

    @ParameterizedTest
    @MethodSource
    void splitMatchesStringSplit(final String text, final String regex) {
        // one component per character, alternating colors, so every delimiter crosses a style boundary
        final TextComponent.Builder builder = Component.text();
        for (int i = 0; i < text.length(); i++)
            builder.append(Component.text(text.charAt(i), i % 2 == 0 ? NamedTextColor.RED : NamedTextColor.BLUE));

        final List<String> actual = split(builder.build(), regex).stream()
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .toList();

        assertEquals(List.of(text.split(regex, -1)), actual);
    }

    @Test
    void splitEmptyComponentReturnsSingleEmptyFlattened() {
        assertEquals(List.of(flattened()), split(Component.empty(), ","));
    }
}
