package com.riadwo87.luminosite;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public final class RootUtils {
    private static final long TIMEOUT_SECONDS = 10;

    private RootUtils() {
    }

    public static boolean setBrightness(int systemValue) {
        String command = "settings put system screen_brightness_mode 0 && "
                + "settings put system screen_brightness " + systemValue;
        return execute(command);
    }

    public static boolean execute(String command) {
        Process process = null;
        try {
            process = start(command);
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroy();
                return false;
            }
            return process.exitValue() == 0;
        } catch (IOException | SecurityException exception) {
            return false;
        } catch (InterruptedException exception) {
            if (process != null) {
                process.destroy();
            }
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static Process start(String command) throws IOException {
        String[] suPaths = {"su", "/system/bin/su", "/system/xbin/su"};
        IOException lastException = null;
        for (String suPath : suPaths) {
            try {
                return new ProcessBuilder(suPath, "-c", command)
                        .redirectErrorStream(true)
                        .start();
            } catch (IOException exception) {
                lastException = exception;
            }
        }
        if (lastException != null) {
            throw lastException;
        }
        throw new IOException("su unavailable");
    }
}
