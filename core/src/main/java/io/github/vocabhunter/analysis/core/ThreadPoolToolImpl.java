/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.core;

import jakarta.inject.Singleton;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;

@Singleton
public class ThreadPoolToolImpl implements ThreadPoolTool {
    private static final int GUI_POOL_SIZE = 3;

    private static final int FILTER_POOL_SIZE = 4;

    private final ScheduledExecutorService guiThreadPool = Executors.newScheduledThreadPool(GUI_POOL_SIZE, daemonThreadFactory("gui-background-worker-"));

    private final ExecutorService filterThreadPool = Executors.newFixedThreadPool(FILTER_POOL_SIZE, daemonThreadFactory("filter-file-reader-"));

    private final DelayedExecutor wrappedFilterThreadPool = new DelayedExecutorImpl(filterThreadPool);

    @Override
    public ScheduledExecutorService guiThreadPool() {
        return guiThreadPool;
    }

    @Override
    public DelayedExecutor filterThreadPool() {
        return wrappedFilterThreadPool;
    }

    private static ThreadFactory daemonThreadFactory(final String prefix) {
        return Thread.ofPlatform()
            .daemon()
            .name(prefix, 1)
            .factory();
    }

    @Override
    public void forceShutdown() {
        guiThreadPool.shutdownNow();
        filterThreadPool.shutdownNow();
    }
}
