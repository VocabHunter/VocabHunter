/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.common;

import io.github.vocabhunter.analysis.core.ThreadPoolTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GuiTaskHandlerTest {
    @Mock
    private ThreadPoolTool threadPoolTool;

    @Mock
    private ScheduledExecutorService executorService;

    @Mock
    private Consumer<Runnable> guiThreadRunner;

    @Mock
    private Runnable task;

    @Captor
    private ArgumentCaptor<Runnable> captor;

    private GuiTaskHandler target;

    @BeforeEach
    public void setUp() {
        when(threadPoolTool.guiThreadPool()).thenReturn(executorService);
        target = new GuiTaskHandlerImpl(threadPoolTool, guiThreadRunner);
    }

    @Test
    public void testExecuteInBackGround() {
        target.executeInBackground(task);
        verify(executorService).execute(task);
    }

    @Test
    public void testExecuteOnGuiThread() {
        target.executeOnGuiThread(task);
        verify(guiThreadRunner).accept(task);
    }

    @Test
    public void testPauseThenExecuteOnGuiThread() {
        target.pauseThenExecuteOnGuiThread(task);
        captureBackgroundTask().run();
        verify(guiThreadRunner).accept(task);
    }

    private Runnable captureBackgroundTask() {
        verify(executorService).execute(captor.capture());

        return captor.getValue();
    }
}
