/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(value = 1, unit = TimeUnit.MINUTES)
public class ThreadPoolToolTest {
    private static final int WAIT_SECONDS = 10;

    private static final int EXPECTED_RESULT = 123;

    private final ThreadPoolTool target = new ThreadPoolToolImpl();

    @Test
    public void testGuiThreadPool() {
        validateExecution(target.guiThreadPool());
    }

    @Test
    public void testGuiThreadPoolThread() {
        validateThread(target.guiThreadPool(), "gui-background-worker-1");
    }

    @Test
    public void testFilterThreadPool() {
        validateExecution(startedFilterThreadPool());
    }

    @Test
    public void testFilterThreadPoolThread() {
        validateThread(startedFilterThreadPool(), "filter-file-reader-1");
    }

    private DelayedExecutor startedFilterThreadPool() {
        DelayedExecutor service = target.filterThreadPool();

        service.beginExecution();

        return service;
    }

    private void validateExecution(final Executor service) {
        int result = runOn(service, () -> EXPECTED_RESULT);

        assertEquals(EXPECTED_RESULT, result, "Result");
    }

    private void validateThread(final Executor service, final String expectedName) {
        Thread worker = runOn(service, Thread::currentThread);

        assertAll(
            () -> assertEquals(expectedName, worker.getName(), "Name"),
            () -> assertTrue(worker.isDaemon(), "Daemon")
        );
    }

    private <T> T runOn(final Executor service, final Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, service)
            .orTimeout(WAIT_SECONDS, TimeUnit.SECONDS)
            .join();
    }

    @AfterEach
    public void tearDown() {
        target.forceShutdown();
    }
}
