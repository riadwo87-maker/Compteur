package com.riadwo87.phonescanner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public final class RootCommands {
    private RootCommands() {
    }

    public static String stateName(int state) {
        switch (state) {
            case -2:
                return "Non installe";
            case 0:
                return "Par defaut";
            case 1:
                return "Active";
            case 2:
                return "Desactive";
            case 3:
                return "Desactive pour l'utilisateur";
            case 4:
                return "Desactive jusqu'a utilisation";
            default:
                return state < 0 ? "Inconnu" : "Etat " + state;
        }
    }

    public static Result checkRoot() {
        Result result = runSu("id");
        boolean success = result.success && result.output.contains("uid=0");
        return new Result(success, result.output);
    }

    public static Result listDisabledPackages() {
        return runSu("pm list packages -d");
    }

    public static Result listMagiskModules() {
        return runSu("ls -1 /data/adb/modules");
    }

    public static Result listRootScripts() {
        return runSu("ls -1 /data/adb/service.d");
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
