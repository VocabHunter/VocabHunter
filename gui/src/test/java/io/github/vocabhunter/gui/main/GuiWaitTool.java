package io.github.vocabhunter.gui.main;

import java.time.Duration;
import java.util.concurrent.Callable;

import static org.testfx.util.WaitForAsyncUtils.waitForAsyncFx;

public final class GuiWaitTool {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private GuiWaitTool() {
        // Prevent instantiation - all members are static
    }

    public static <T> T readFx(final Callable<T> callable) {
        return waitForAsyncFx(TIMEOUT.toMillis(), callable);
    }
}
