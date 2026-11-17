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

package dev.hboyd.prismatic;

import org.jetbrains.annotations.ApiStatus;

import java.util.concurrent.atomic.AtomicReference;

/**
 * A base implementation of {@link StatefulCloseable} that tracks its closed state and runs {@link #cleanup()} when
 * closing.
 */
public abstract class AbstractStatefulCloseable implements StatefulCloseable {
    private final String closeableName;
    private final AtomicReference<State> state;

    protected AbstractStatefulCloseable(final String closeableName) {
        this.closeableName = closeableName;
        this.state = new AtomicReference<>(State.OPEN);
    }

    @Override
    public final boolean closed() {
        return this.state.get() != State.OPEN;
    }

    /**
     * Get whether this is currently closing.
     *
     * @return {@code true} if {@link #cleanup()} is in progress
     */
    protected final boolean closing() {
        return this.state.get() == State.CLOSING;
    }

    /**
     * Get whether this has finished closing.
     *
     * @return {@code true} if {@link #cleanup()} has completed, normally or exceptionally
     */
    protected final boolean fullyClosed() {
        return this.state.get() == State.CLOSED;
    }

    @Override
    public final void close() {
        if (!this.state.compareAndSet(State.OPEN, State.CLOSING)) return;
        try {
            this.cleanup();
        } finally {
            this.state.set(State.CLOSED);
        }
    }

    /**
     * Perform the cleanup for this.
     *
     * <p>Called at most once, by the first call to {@link #close()}. While this runs, {@link #closed()} returns
     * {@code true} and {@link #checkNotClosed()} throws.</p>
     */
    @ApiStatus.OverrideOnly
    protected abstract void cleanup();

    /**
     * Check this is not closed.
     *
     * @throws IllegalStateException if this is closed or closing
     */
    protected final void checkNotClosed() {
        if (this.closed()) throw new IllegalStateException(this.closeableName + " is closed");
    }

    private enum State {
        OPEN,
        CLOSING,
        CLOSED
    }
}
