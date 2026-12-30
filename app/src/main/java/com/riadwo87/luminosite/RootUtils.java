package com.riadwo87.luminosite;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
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

    public static String getOutput(String command) {
        Process process = null;
        try {
            process = start(command);
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS) || process.exitValue() != 0) {
                process.destroy();
                return null;
            }
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            return output.toString().trim();
        } catch (IOException | SecurityException exception) {
            return null;
        } catch (InterruptedException exception) {
            if (process != null) {
                process.destroy();
            }
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public static Long parseServiceCallInt(String output) {
        List<String> values = extractHexWords(output);
        if (values.isEmpty()) {
            return null;
        }
        return Long.parseLong(values.get(values.size() - 1), 16);
    }

    public static Long parseServiceCallLong(String output) {
        List<String> values = extractHexWords(output);
        if (values.isEmpty()) {
            return null;
        }
        if (values.size() == 1) {
            return Long.parseLong(values.get(0), 16);
        }
        long low = Long.parseLong(values.get(values.size() - 2), 16);
        long high = Long.parseLong(values.get(values.size() - 1), 16);
        return (high << 32) | low;
    }

    private static List<String> extractHexWords(String output) {
        List<String> values = new ArrayList<>();
        if (output == null) {
            return values;
        }
        for (String part : output.split("\\s+")) {
            String cleaned = part;
            if (cleaned.startsWith("0x")) {
                cleaned = cleaned.substring(2);
            }
            if (cleaned.endsWith(":")) {
                cleaned = cleaned.substring(0, cleaned.length() - 1);
            }
            if (cleaned.matches("[0-9a-fA-F]{8}")) {
                values.add(cleaned);
            }
        }
        return values;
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
