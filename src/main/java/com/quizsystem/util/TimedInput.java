package com.quizsystem.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class TimedInput implements AutoCloseable {
    private final BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();
    private volatile boolean running = true;
    private final Thread readerThread;

    public TimedInput() {
        readerThread = new Thread(this::readContinuously, "quiz-input-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    public String readLine() {
        try {
            String value = inputQueue.take();
            return value == null ? "" : value.trim();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    public String readLineUntil(long deadlineMillis) {
        while (System.currentTimeMillis() < deadlineMillis) {
            long remainingMillis = deadlineMillis - System.currentTimeMillis();
            try {
                String value = inputQueue.poll(Math.min(1000, Math.max(1, remainingMillis)), TimeUnit.MILLISECONDS);
                if (value != null) {
                    return value.trim();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    private void readContinuously() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            while (running) {
                String line = reader.readLine();
                if (line == null) {
                    running = false;
                    break;
                }
                inputQueue.offer(line);
            }
        } catch (IOException ex) {
            running = false;
        }
    }

    @Override
    public void close() {
        running = false;
        readerThread.interrupt();
    }
}
