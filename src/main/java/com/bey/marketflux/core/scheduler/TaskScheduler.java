package com.bey.marketflux.core.scheduler;

public interface TaskScheduler {
    void runLater(Runnable task, long delayTicks);
    void runTimer(Runnable task, long delayTicks, long periodTicks);
    void runAsync(Runnable task);
}