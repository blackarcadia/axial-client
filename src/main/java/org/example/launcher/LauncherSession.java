package org.example.launcher;

import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Serial startup preparation and an explicit Play gate; no game process starts during preparation.
 */
final class LauncherSession {
    enum Phase {NEW, PREPARING, READY, LAUNCHING, LAUNCHED, FAILED, CLOSED}

    record State(Phase phase, String message, int progress) {
    }

    interface Actions {
        void prepare(Consumer<String> progress) throws Exception;

        void launch(Consumer<String> progress) throws Exception;
    }

    private final Executor executor;
    private final Actions actions;
    private final Consumer<State> observer;
    private volatile State state = new State(Phase.NEW, "Starting launcher", 0);

    LauncherSession(Executor executor, Actions actions, Consumer<State> observer) {
        this.executor = executor;
        this.actions = actions;
        this.observer = observer;
    }

    State state() {
        return state;
    }

    boolean closed() {
        return state.phase() == Phase.CLOSED;
    }

    synchronized void prepare() {
        if (state.phase() != Phase.NEW && state.phase() != Phase.FAILED) return;
        set(Phase.PREPARING, "Checking for updates", 0);
        executor.execute(() -> {
            if (closed()) return;
            try {
                actions.prepare(this::progress);
                finish(Phase.READY, "Ready to play", 100);
            } catch (Exception | LinkageError failure) {
                finish(Phase.FAILED, message(failure), 0);
            }
        });
    }

    synchronized boolean reprepare(Runnable change) {
        if (state.phase()!=Phase.NEW && state.phase()!=Phase.READY && state.phase()!=Phase.FAILED) return false;
        change.run();
        set(Phase.NEW,"Preparing selected Minecraft version",0);
        prepare();
        return true;
    }

    synchronized void play() {
        if (state.phase() != Phase.READY) return;
        set(Phase.LAUNCHING, "Preparing account", 100);
        executor.execute(() -> {
            if (closed()) return;
            try {
                actions.launch(this::progress);
                finish(Phase.LAUNCHED, "Minecraft started", 100);
            } catch (Exception | LinkageError failure) {
                finish(Phase.READY, message(failure), 100);
            }
        });
    }

    private synchronized void progress(String message) {
        if (!closed()) set(state.phase(), message, state.progress());
    }

    synchronized void progress(String message, int value) {
        if (!closed()) set(state.phase(), message, Math.clamp(value, 0, 100));
    }

    private synchronized void finish(Phase phase, String message, int progress) {
        if (!closed()) set(phase, message, progress);
    }

    synchronized void close() {
        if (!closed()) set(Phase.CLOSED, "Closing launcher", state.progress());
    }

    private void set(Phase phase, String message, int progress) {
        State next = new State(phase, message, progress);
        if (next.equals(state)) return;
        state = next;
        observer.accept(state);
    }

    private static String message(Throwable error) {
        if (error instanceof LinkageError) return "A launcher component could not load. Please update or reinstall the launcher.";
        return error.getMessage() == null ? "Could not complete this step. Please try again." : error.getMessage();
    }
}
