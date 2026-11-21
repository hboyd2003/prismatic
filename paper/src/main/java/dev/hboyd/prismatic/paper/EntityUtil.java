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

import io.papermc.paper.math.Position;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.Objects;

/**
 * Utilities related to {@link org.bukkit.entity.Entity}.
 */
public final class EntityUtil {
    private EntityUtil() {
        /* This utility class should not be instantiated */
    }

    //region isSafe

    /**
     * Determine if the given location is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions the floor below is a safe solid and within world bounds.</p>
     *
     * @param location the location
     * @param width    the entity width (X and Z)
     * @param height   the entity height
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    public static boolean isSafe(final Location location, final double width, final double height) {
        return isSafe(location, width, height, width);
    }

    /**
     * Determine if the given location is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions the floor below is a safe solid and within world bounds.</p>
     *
     * @param location the location
     * @param width    the entity width (X)
     * @param height   the entity height
     * @param depth    the entity depth (Z)
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    public static boolean isSafe(final Location location, final double width, final double height, final double depth) {
        Objects.requireNonNull(location, "location");

        return isSafe(location.getWorld(), location, width, height, depth);
    }

    /**
     * Determine if the given position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions the floor below is a safe solid and within world bounds.</p>
     *
     * @param world    the world
     * @param position the position
     * @param width    the entity width (X and Z)
     * @param height   the entity height
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    @SuppressWarnings("UnstableApiUsage")
    public static boolean isSafe(final World world, final Position position, final double width, final double height) {
        return isSafe(world, position, width, height, width);
    }

    /**
     * Determine if the given position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions the floor below is a safe solid and within world bounds.</p>
     *
     * @param world    the world
     * @param position the position
     * @param width    the entity width (X)
     * @param height   the entity height
     * @param depth    the entity depth (Z)
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    @SuppressWarnings("UnstableApiUsage")
    public static boolean isSafe(final World world,
                                 final Position position,
                                 final double width,
                                 final double height,
                                 final double depth) {
        Objects.requireNonNull(position, "position");

        return isSafe(world, position.blockX(), position.blockY(), position.blockZ(), width, height, depth);
    }

    /**
     * Determine if the given position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions, the floor below is a safe solid and within world bounds.</p>
     *
     * @param world    the world
     * @param position the position
     * @param width    the entity width (X and Z)
     * @param height   the entity height
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    public static boolean isSafe(final World world, final Vector position, final double width, final double height) {
        return isSafe(world, position, width, height, width);
    }

    /**
     * Determine if the given position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at the block's y. A location is safe if
     * the space the entity would occupy has no collisions, the floor below is a safe solid and within world bounds.</p>
     *
     * @param world    the world
     * @param position the position
     * @param width    the entity width (X)
     * @param height   the entity height
     * @param depth    the entity depth (Z)
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    public static boolean isSafe(final World world,
                                 final Vector position,
                                 final double width,
                                 final double height,
                                 final double depth) {
        Objects.requireNonNull(position, "position");

        return isSafe(world, position.getBlockX(), position.getBlockY(), position.getBlockZ(), width, height, depth);
    }

    /**
     * Determine if the given block position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at {@code blockY}. A location is safe if
     * the space the entity would occupy has no collisions, the floor below is a safe solid and within world bounds.</p>
     *
     * @param world  the world
     * @param blockX the block x coordinate
     * @param blockY the block y coordinate (the entity feet)
     * @param blockZ the block z coordinate
     * @param width  the entity width (X and Z)
     * @param height the entity height
     * @return {@code true} if the location is safe, {@code false} otherwise
     */
    public static boolean isSafe(final World world,
                                 final int blockX,
                                 final int blockY,
                                 final int blockZ,
                                 final double width,
                                 final double height) {
        return isSafe(world, blockX, blockY, blockZ, width, height, width);
    }

    /**
     * Determine if the given block position in the given world is safe for an entity of the given size to spawn.
     *
     * <p>The entity is assumed to stand centred on the block, with its feet at {@code blockY}. A location is safe if
     * the space the entity would occupy has no collisions, the floor below is a safe solid and within world bounds.</p>
     *
     * @param world  the world
     * @param blockX the block x coordinate
     * @param blockY the block y coordinate
     * @param blockZ the block z coordinate
     * @param width  the entity width
     * @param height the entity height
     * @param depth  the entity depth
     * @return {@code true} if the location is safe, {@code false} otherwise
     * @throws IllegalArgumentException if any size is not a positive, finite number
     */
    public static boolean isSafe(final World world,
                                 final int blockX,
                                 final int blockY,
                                 final int blockZ,
                                 final double width,
                                 final double height,
                                 final double depth) {
        Objects.requireNonNull(world, "world");
        checkSize(width, "width");
        checkSize(height, "height");
        checkSize(depth, "depth");

        // Check world y bounds
        if (blockY - 1 < world.getMinHeight() || blockY + height > world.getMaxHeight()) {
            return false;
        }

        // Check safe floor
        final Block floor = world.getBlockAt(blockX, blockY - 1, blockZ);
        if (!floor.isSolid() || floor.isLiquid()) {
            return false;
        }

        final double halfWidth = width / 2.0;
        final double halfDepth = depth / 2.0;
        final double centerX = blockX + 0.5;
        final double centerZ = blockZ + 0.5;

        final BoundingBox centeredBoundingBox = new BoundingBox(centerX - halfWidth,
                blockY,
                centerZ - halfDepth,
                centerX + halfWidth,
                blockY + height,
                centerZ + halfDepth);

        // Check block collision, hard entities and the world border
        return !world.hasCollisionsIn(centeredBoundingBox);
    }

    private static void checkSize(final double value, final String name) {
        if (value <= 0 || !Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be a positive, finite number, was " + value);
        }
    }

    //endRegion isSafe
}
