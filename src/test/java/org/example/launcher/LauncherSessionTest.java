package org.example.launcher;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class LauncherSessionTest {
    @Test void repeatedDownloadProgressDoesNotFloodTheUiQueue() {
        var updates=new java.util.ArrayList<LauncherSession.State>();
        var current=new LauncherSession(Runnable::run,new LauncherSession.Actions(){
            public void prepare(Consumer<String> progress){for(int i=0;i<50_000;i++)progress.accept("Downloading update");}
            public void launch(Consumer<String> progress){}
        },updates::add);
        current.prepare();
        assertEquals(3,updates.size());
        assertEquals(LauncherSession.Phase.READY,updates.getLast().phase());
    }
    private final ArrayDeque<Runnable> jobs = new ArrayDeque<>();
    private int preparations, launches;
    private boolean failPreparation, failLaunch;
    private final LauncherSession session = new LauncherSession(jobs::add, new LauncherSession.Actions() {
        public void prepare(Consumer<String> progress) throws Exception {
            preparations++;
            if (failPreparation) throw new Exception("Update unavailable");
        }

        public void launch(Consumer<String> progress) throws Exception {
            launches++;
            if (failLaunch) throw new Exception("Sign-in unavailable");
        }
    }, state -> {
    });

    @Test
    void preparesOnOpeningButOnlyStartsGameAfterPlay() {
        session.play();
        assertTrue(jobs.isEmpty());
        session.prepare();
        session.prepare();
        session.play();
        assertEquals(1, jobs.size());
        jobs.remove().run();
        assertEquals(1, preparations);
        assertEquals(0, launches);
        assertEquals(LauncherSession.Phase.READY, session.state().phase());
        session.play();
        session.play();
        assertEquals(1, jobs.size());
        jobs.remove().run();
        assertEquals(1, launches);
        assertEquals(LauncherSession.Phase.LAUNCHED, session.state().phase());
    }

    @Test
    void failedPreparationCanBeRetriedWithoutStartingGame() {
        failPreparation = true;
        session.prepare();
        jobs.remove().run();
        assertEquals(LauncherSession.Phase.FAILED, session.state().phase());
        session.play();
        assertTrue(jobs.isEmpty());
        failPreparation = false;
        session.prepare();
        jobs.remove().run();
        assertEquals(2, preparations);
        assertEquals(0, launches);
        assertEquals(LauncherSession.Phase.READY, session.state().phase());
    }

    @Test
    void failedLaunchCanBeRetriedWithoutReinstalling() {
        session.prepare();
        jobs.remove().run();
        failLaunch = true;
        session.play();
        jobs.remove().run();
        assertEquals(LauncherSession.Phase.READY, session.state().phase());
        assertEquals("Sign-in unavailable", session.state().message());
        failLaunch = false;
        session.play();
        jobs.remove().run();
        assertEquals(1, preparations);
        assertEquals(2, launches);
        assertEquals(LauncherSession.Phase.LAUNCHED, session.state().phase());
    }

    @Test
    void missingRuntimeComponentDoesNotLeavePreparingOrLaunchingStuck() {
        boolean[] missing={true};
        var current=new LauncherSession(Runnable::run,new LauncherSession.Actions(){
            public void prepare(Consumer<String> progress){if(missing[0])throw new NoClassDefFoundError("optional/RuntimeComponent");}
            public void launch(Consumer<String> progress){if(missing[0])throw new NoClassDefFoundError("optional/RuntimeComponent");}
        },state->{});
        current.prepare();
        assertEquals(LauncherSession.Phase.FAILED,current.state().phase());
        assertTrue(current.state().message().contains("could not load"));
        missing[0]=false;current.prepare();
        assertEquals(LauncherSession.Phase.READY,current.state().phase());
        missing[0]=true;current.play();
        assertEquals(LauncherSession.Phase.READY,current.state().phase());
        missing[0]=false;current.play();
        assertEquals(LauncherSession.Phase.LAUNCHED,current.state().phase());
    }

    @Test
    void closingBeforeQueuedWorkPreventsInstallationAndLaunch() {
        session.prepare();
        session.close();
        jobs.remove().run();
        session.play();
        assertEquals(0, preparations);
        assertEquals(0, launches);
        assertTrue(jobs.isEmpty());
        assertEquals(LauncherSession.Phase.CLOSED, session.state().phase());
    }

    @Test
    void closingWhilePreparationCompletesDoesNotReenablePlay() {
        LauncherSession[] current = new LauncherSession[1];
        current[0] = new LauncherSession(Runnable::run, new LauncherSession.Actions() {
            public void prepare(Consumer<String> progress) {
                current[0].close();
                progress.accept("Finished");
            }

            public void launch(Consumer<String> progress) {
                fail("Must not launch after close");
            }
        }, state -> {
        });
        current[0].prepare();
        current[0].play();
        assertEquals(LauncherSession.Phase.CLOSED, current[0].state().phase());
    }
}
