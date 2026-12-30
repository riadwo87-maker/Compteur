package com.example.reparation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.regex.Pattern;

public final class RootCommands {
    public static final int STATE_DEFAULT = 0;
    public static final int STATE_ENABLED = 1;
    public static final int STATE_DISABLED = 2;
    public static final int STATE_DISABLED_USER = 3;
    public static final int STATE_DISABLED_UNTIL_USED = 4;

    private static final Pattern VALID_PART = Pattern.compile("[A-Za-z0-9_.$]+");

    private RootCommands() {
    }

    public static String stateName(int state) {
        switch (state) {
            case STATE_DEFAULT:
                return "Par défaut";
            case STATE_ENABLED:
                return "Activé";
            case STATE_DISABLED:
                return "Désactivé";
            case STATE_DISABLED_USER:
                return "Désactivé pour l'utilisateur";
            case STATE_DISABLED_UNTIL_USED:
                return "Désactivé jusqu'à utilisation";
            default:
                return state < 0 ? "Inconnu" : "État " + state;
        }
    }

    public static boolean isDisabled(int state) {
        return state == STATE_DISABLED || state == STATE_DISABLED_USER || state == STATE_DISABLED_UNTIL_USED;
    }

    public static boolean isValidTarget(String target) {
        if (target == null) {
            return false;
        }
        String[] parts = target.split("/", -1);
        if (parts.length < 1 || parts.length > 2) {
            return false;
        }
        for (String part : parts) {
            if (!VALID_PART.matcher(part).matches()) {
                return false;
            }
        }
        return true;
    }

    public static Result checkRoot() {
        Result result = runSu("id");
        boolean success = result.success && result.output.contains("uid=0");
        return new Result(success, result.output);
    }

    public static Result listDisabledPackages() {
        return runSu("pm list packages -d");
    }

    public static Result enable(String target) {
        return runPm("enable", target);
    }

    public static Result defaultState(String target) {
        return runPm("default-state", target);
    }

    private static Result runPm(String command, String target) {
        if (!isValidTarget(target)) {
            return new Result(false, "Cible invalide : " + target);
        }
        return runSu("pm " + command + " --user 0 '" + target + "'");
    }

    private static Result runSu(String command) {
        try {
            Process process = new ProcessBuilder("su", "-c", command)
                    .redirectErrorStream(true)
                    .start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            int exitCode = process.waitFor();
            String text = output.toString().trim();
            boolean success = exitCode == 0 && !text.contains("Failure [") && !text.contains("Error:");
            return new Result(success, text);
        } catch (IOException e) {
            return new Result(false, e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Result(false, "Commande interrompue");
        }
    }

    public static final class Result {
        public final boolean success;
        public final String output;

        public Result(boolean success, String output) {
            this.success = success;
            this.output = output == null ? "" : output;
        }
    }
}
