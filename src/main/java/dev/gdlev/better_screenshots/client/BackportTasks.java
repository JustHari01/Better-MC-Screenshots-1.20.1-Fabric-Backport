package dev.gdlev.better_screenshots.client;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public final class BackportTasks {
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(4, task -> {
        Thread worker = new Thread(task, "BetterScreenshots-IO");
        worker.setDaemon(true);
        return worker;
    });

    public static void execute(Runnable task) {
        WORKERS.execute(task);
    }
}
