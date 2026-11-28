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
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.ApiStatus;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@link Component} related utilities.
 */
public final class ComponentUtil {

    private static final Method COMPONENT_BUILDER_BUILD_METHOD; // Used to workaround for differences between Adventure 4 and 5 "build" declarations differences

    static {
        try {
            COMPONENT_BUILDER_BUILD_METHOD = ComponentBuilder.class.getMethod("build");
        } catch (final NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ComponentUtil() {
    }

    /**
     * Remove color from a component and its children.
     *
     * @param component the component to strip
     * @return a new component with no color styling
     */
    public static Component stripColor(final Component component) {
        return component.color(null).children(component.children().stream()
                .map(ComponentUtil::stripColor)
                .toList());
    }

    /**
     * Builds the given builder reflectively. Used to avoid issues when running with Adventure 4.
     *
     * @param <C>     the component type
     * @param <B>     the builder type
     * @param builder the builder
     * @return a component
     */
    @ApiStatus.Experimental
    public static <C extends Component, B extends ComponentBuilder<C, B>> C build(final ComponentBuilder<C, B> builder) {
        try {
            //noinspection unchecked
            return (C) COMPONENT_BUILDER_BUILD_METHOD.invoke(builder);
        } catch (final ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Split the component on the given pattern using the basic component flattener.
     *
     * @param component the component
     * @param pattern   the delimiter pattern
     * @return the split components, in order
     * @see #split(Component, Pattern, ComponentFlattener)
     */
    public static List<Component> split(final Component component, final Pattern pattern) {
        return split(component, pattern, ComponentFlattener.basic());
    }

    /**
     * Split the component on the given pattern.
     *
     * <p>Behaves like {@link String#split(String, int)} with a negative limit.</p>
     *
     * @param component the component
     * @param pattern   the delimiter pattern
     * @param flattener the flattener
     * @return the split components
     */
    public static List<Component> split(final Component component, final Pattern pattern, final ComponentFlattener flattener) {
        record StyleSegment(int start, int end, Style style) {}

        // Flatten into plain text, recording which range of it each style covers
        final StringBuilder plain = new StringBuilder();
        final List<StyleSegment> segments = new ArrayList<>();
        final Deque<Style> styles = new ArrayDeque<>();
        styles.push(Style.empty());
        flattener.flatten(component, new FlattenerListener() {
            @Override
            public void pushStyle(final Style style) {
                styles.push(styles.peek().merge(style));
            }

            @Override
            public void popStyle(final Style style) {
                if (styles.size() == 1) throw new IllegalStateException("Component flattener popped more styles than it pushed");
                styles.pop();
            }

            @Override
            public void component(final String text) {
                if (text.isEmpty()) return;
                final int start = plain.length();
                plain.append(text);

                final Style style = styles.peek();
                final int last = segments.size() - 1;
                if (last >= 0 && segments.get(last).style().equals(style))
                    segments.set(last, new StyleSegment(segments.get(last).start(), plain.length(), style));
                else
                    segments.add(new StyleSegment(start, plain.length(), style));
            }
        });

        // Walk the matches rebuilding the component based off the match
        final List<Component> splitComponents = new ArrayList<>();
        final Matcher matcher = pattern.matcher(plain);
        int matchedSegmentStart = 0;
        int firstOverlappingSegment = 0;
        boolean found;
        do {
            found = matcher.find();
            if (found && matcher.end() == 0) continue;
            final int matchedSegmentEnd = found ? matcher.start() : plain.length();

            while (firstOverlappingSegment < segments.size()
                    && segments.get(firstOverlappingSegment).end() <= matchedSegmentStart)
                firstOverlappingSegment++;

            final TextComponent.Builder matchedSegmentBuilder = Component.text();
            for (int segmentIndex = firstOverlappingSegment;
                 segmentIndex < segments.size() && segments.get(segmentIndex).start() < matchedSegmentEnd;
                 segmentIndex++) {
                final StyleSegment segment = segments.get(segmentIndex);
                final int sliceStart = Math.max(matchedSegmentStart, segment.start());
                final int sliceEnd = Math.min(matchedSegmentEnd, segment.end());
                if (sliceStart < sliceEnd)
                    matchedSegmentBuilder.append(Component.text(plain.substring(sliceStart, sliceEnd), segment.style()));
            }
            splitComponents.add(build(matchedSegmentBuilder));

            if (found) matchedSegmentStart = matcher.end();
        } while (found);
        return splitComponents;
    }
}
