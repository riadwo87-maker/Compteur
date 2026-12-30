package com.riadwo87.phonescanner;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private TextView scanStatus;
    private TextView rootStatus;
    private TextView reportView;
    private Button scanButton;
    private Button exportButton;
    private ProgressBar scanProgress;
    private String report = "";
    private boolean running;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scanStatus = findViewById(R.id.scanStatus);
        rootStatus = findViewById(R.id.rootStatus);
        reportView = findViewById(R.id.reportView);
        scanButton = findViewById(R.id.scanButton);
        exportButton = findViewById(R.id.exportButton);
        scanProgress = findViewById(R.id.scanProgress);

        scanButton.setOnClickListener(v -> runScan());
        exportButton.setOnClickListener(v -> exportReport());
    }

    private void runScan() {
        if (running) {
            return;
        }
        report = "Scan en cours...";
        reportView.setText(report);
        scanStatus.setText("Scan en cours...");
        rootStatus.setText("Root : verification...");
        setRunning(true);

        executor.execute(() -> {
            try {
                StringBuilder scanReport = new StringBuilder();
                scanReport.append("=== INFORMATION ===\n");
                scanReport.append("Modele : ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
                scanReport.append("Android : ").append(Build.VERSION.RELEASE)
                        .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n\n");

                RootCommands.Result root = RootCommands.checkRoot();
                scanReport.append("=== ROOT ===\n");
                scanReport.append(root.success ? "Root : oui\n\n" : "Root : non\n\n");

                if (root.success) {
                    appendList(scanReport, "APPLICATIONS DESACTIVEES", RootCommands.listDisabledPackages(), true);
                    appendList(scanReport, "MODULES MAGISK", RootCommands.listMagiskModules(), false);
                    appendList(scanReport, "SCRIPTS ROOT /data/adb/service.d", RootCommands.listRootScripts(), false);
                } else {
                    scanReport.append("Authorization root necessaire pour le scan detaille.\n\n");
                }

                scanReport.append("=== FACEBOOK ===\n");
                scanReport.append("Etat : ").append(RootCommands.stateName(getPackageState("com.facebook.katana"))).append('\n');
                scanReport.append("=== TASKER ===\n");
                scanReport.append("Etat : ").append(RootCommands.stateName(getPackageState("net.dinglisch.android.taskerm"))).append('\n');

                final String finalReport = scanReport.toString();
                final boolean rootAvailable = root.success;
                mainHandler.post(() -> finishScan(finalReport, rootAvailable, "Scan termine."));
            } catch (Exception e) {
                final String errorReport = "Erreur pendant le scan : " + e.getMessage();
                mainHandler.post(() -> finishScan(errorReport, false, "Scan termine avec erreur."));
            }
        });
    }

    private void appendList(StringBuilder scanReport, String title, RootCommands.Result result, boolean packages) {
        scanReport.append("=== ").append(title).append(" ===\n");
        if (!result.success) {
            scanReport.append("Indisponible\n\n");
            return;
        }

        List<String> lines = new ArrayList<>();
        for (String line : result.output.split("\\n")) {
            line = line.trim();
            if (packages) {
                if (line.startsWith("package:")) {
                    lines.add(line.substring("package:".length()));
                }
            } else if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        Collections.sort(lines);
        scanReport.append("Total : ").append(lines.size()).append('\n');
        for (String line : lines) {
            scanReport.append(line).append('\n');
        }
        scanReport.append('\n');
    }

    private int getPackageState(String packageName) {
        try {
            return getPackageManager().getApplicationEnabledSetting(packageName);
        } catch (Exception e) {
            return e instanceof PackageManager.NameNotFoundException ? -2 : -1;
        }
    }

    private void finishScan(String resultReport, boolean rootAvailable, String status) {
        report = resultReport;
        reportView.setText(report);
        rootStatus.setText(rootAvailable ? "Root : disponible" : "Root : non autorise");
        scanStatus.setText(status);
        setRunning(false);
        exportButton.setEnabled(!report.isEmpty());
    }

    private void exportReport() {
        if (running || report.isEmpty()) {
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Rapport diagnostic");
        sendIntent.putExtra(Intent.EXTRA_TEXT, report);
        startActivity(Intent.createChooser(sendIntent, "Exporter le rapport"));
    }

    private void setRunning(boolean value) {
        running = value;
        scanButton.setEnabled(!value);
        exportButton.setEnabled(!value && !report.isEmpty());
        scanProgress.setVisibility(value ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
