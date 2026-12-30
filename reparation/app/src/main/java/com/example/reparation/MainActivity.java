package com.example.reparation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final List<ComponentItem> items = new ArrayList<>();
    private final Map<String, Integer> disabledPackageStates = new HashMap<>();
    private final List<String> disabledPackages = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ComponentAdapter adapter;
    private ListView listView;
    private TextView summaryView;
    private TextView rootView;
    private TextView statusView;
    private Button refreshButton;
    private Button selectButton;
    private Button enableButton;
    private Button defaultButton;
    private Button disabledPackagesButton;
    private Button rootButton;
    private boolean running;
    private boolean rootAuthorized;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(16);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("Réparation des composants");
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(title);

        TextView instructions = new TextView(this);
        instructions.setText("Coche les éléments, autorise root, puis choisis une action.");
        content.addView(instructions);

        summaryView = new TextView(this);
        summaryView.setText("Chargement...");
        content.addView(summaryView);

        rootView = new TextView(this);
        rootView.setText("Root : non vérifié");
        content.addView(rootView);

        rootButton = new Button(this);
        rootButton.setText("Autoriser root");
        rootButton.setOnClickListener(v -> requestRoot());
        content.addView(rootButton);

        LinearLayout firstButtons = new LinearLayout(this);
        firstButtons.setOrientation(LinearLayout.HORIZONTAL);
        refreshButton = new Button(this);
        refreshButton.setText("Actualiser");
        refreshButton.setOnClickListener(v -> refreshData("États actualisés."));
        firstButtons.addView(refreshButton, buttonLayout());

        selectButton = new Button(this);
        selectButton.setText("Tout cocher");
        selectButton.setOnClickListener(v -> toggleSelectAll());
        firstButtons.addView(selectButton, buttonLayout());
        content.addView(firstButtons);

        LinearLayout secondButtons = new LinearLayout(this);
        secondButtons.setOrientation(LinearLayout.HORIZONTAL);
        enableButton = new Button(this);
        enableButton.setText("Activer les cochés");
        enableButton.setOnClickListener(v -> confirmComponentAction(false));
        secondButtons.addView(enableButton, buttonLayout());

        defaultButton = new Button(this);
        defaultButton.setText("Rendre par défaut");
        defaultButton.setOnClickListener(v -> confirmComponentAction(true));
        secondButtons.addView(defaultButton, buttonLayout());
        content.addView(secondButtons);

        disabledPackagesButton = new Button(this);
        disabledPackagesButton.setText("Applications désactivées");
        disabledPackagesButton.setOnClickListener(v -> showDisabledPackages());
        content.addView(disabledPackagesButton);

        statusView = new TextView(this);
        statusView.setText("La liste se charge sans root.");
        statusView.setMaxLines(4);
        content.addView(statusView);

        listView = new ListView(this);
        listView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        content.addView(listView);
        setContentView(content);

        adapter = new ComponentAdapter(this, items);
        adapter.setOnSelectionChangedListener(this::updateSummary);
        listView.setAdapter(adapter);
        refreshData("Prêt.");
    }

    private LinearLayout.LayoutParams buttonLayout() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private List<ComponentItem> loadItems() throws Exception {
        List<ComponentItem> loaded = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(getAssets().open("components.txt"), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !RootCommands.isValidTarget(line)) {
                    continue;
                }
                int slash = line.indexOf('/');
                if (slash > 0 && slash < line.length() - 1) {
                    loaded.add(new ComponentItem(line.substring(0, slash), line.substring(slash + 1)));
                }
            }
        }
        return loaded;
    }

    private void refreshData(String finalMessage) {
        if (running) {
            return;
        }
        setRunning(true);
        statusView.setText("Lecture des états...");
        executor.execute(() -> {
            List<ComponentItem> loaded = new ArrayList<>();
            Map<String, Integer> disabledStates = new HashMap<>();
            List<String> disabled = new ArrayList<>();
            String error = null;

            try {
                loaded = loadItems();
                PackageManager packageManager = getPackageManager();
                for (ComponentItem item : loaded) {
                    try {
                        item.applicationState = packageManager.getApplicationEnabledSetting(item.packageName);
                    } catch (Exception e) {
                        item.error = e.getMessage();
                    }
                    try {
                        item.componentState = packageManager.getComponentEnabledSetting(
                                new ComponentName(item.packageName, item.className));
                    } catch (Exception e) {
                        item.error = e instanceof PackageManager.NameNotFoundException
                                ? "Paquet ou composant introuvable"
                                : e.getMessage();
                    }
                    if (RootCommands.isDisabled(item.applicationState)
                            && !disabledStates.containsKey(item.packageName)) {
                        disabled.add(item.packageName);
                        disabledStates.put(item.packageName, item.applicationState);
                    }
                }
                Collections.sort(disabled);
            } catch (Exception e) {
                error = e.getMessage();
            }

            final List<ComponentItem> finalLoaded = loaded;
            final Map<String, Integer> finalDisabledStates = disabledStates;
            final List<String> finalDisabled = disabled;
            final String finalError = error;
            mainHandler.post(() -> {
                items.clear();
                items.addAll(finalLoaded);
                disabledPackageStates.clear();
                disabledPackageStates.putAll(finalDisabledStates);
                disabledPackages.clear();
                disabledPackages.addAll(finalDisabled);
                adapter.notifyDataSetChanged();
                updateSummary();
                setRunning(false);
                statusView.setText(finalError == null ? finalMessage : finalError);
            });
        });
    }

    private void requestRoot() {
        rootButton.setEnabled(false);
        statusView.setText("Autorisation root...");
        executor.execute(() -> {
            RootCommands.Result root;
            try {
                root = RootCommands.checkRoot();
            } catch (Exception e) {
                root = new RootCommands.Result(false, e.getMessage());
            }
            final boolean authorized = root.success;
            Map<String, Integer> disabledStates = new HashMap<>();
            List<String> disabled = new ArrayList<>();
            String error = null;

            if (authorized) {
                try {
                    RootCommands.Result disabledResult = RootCommands.listDisabledPackages();
                    if (disabledResult.success) {
                        PackageManager packageManager = getPackageManager();
                        for (String line : disabledResult.output.split("\\n")) {
                            line = line.trim();
                            if (!line.startsWith("package:")) {
                                continue;
                            }
                            String packageName = line.substring("package:".length()).trim();
                            if (packageName.contains("/") || !RootCommands.isValidTarget(packageName)) {
                                continue;
                            }
                            int state = RootCommands.STATE_DISABLED;
                            try {
                                state = packageManager.getApplicationEnabledSetting(packageName);
                            } catch (Exception ignored) {
                            }
                            disabled.add(packageName);
                            disabledStates.put(packageName, state);
                        }
                        Collections.sort(disabled);
                    } else {
                        error = disabledResult.output;
                    }
                } catch (Exception e) {
                    error = e.getMessage();
                }
            }

            final Map<String, Integer> finalDisabledStates = disabledStates;
            final List<String> finalDisabled = disabled;
            final String finalError = error;
            final RootCommands.Result finalRoot = root;
            mainHandler.post(() -> {
                rootAuthorized = authorized;
                rootView.setText(authorized ? "Root : autorisé" : "Root : non autorisé");
                rootButton.setEnabled(!running);
                if (authorized) {
                    disabledPackageStates.clear();
                    disabledPackageStates.putAll(finalDisabledStates);
                    disabledPackages.clear();
                    disabledPackages.addAll(finalDisabled);
                    adapter.notifyDataSetChanged();
                    updateSummary();
                    statusView.setText(finalError == null
                            ? "Root autorisé. Paquets désactivés actualisés."
                            : "Root autorisé, mais lecture des paquets impossible : " + finalError);
                } else {
                    statusView.setText("Autorisation root refusée ou indisponible : " + finalRoot.output);
                }
            });
        });
    }

    private void updateSummary() {
        int selected = 0;
        int disabled = 0;
        for (ComponentItem item : items) {
            if (item.selected) {
                selected++;
            }
            if (RootCommands.isDisabled(item.componentState)) {
                disabled++;
            }
        }
        summaryView.setText(items.size() + " composants | " + selected + " cochés | "
                + disabled + " désactivés | " + disabledPackages.size() + " paquets désactivés");
        disabledPackagesButton.setText("Applications désactivées (" + disabledPackages.size() + ")");
    }

    private void toggleSelectAll() {
        boolean select = false;
        for (ComponentItem item : items) {
            if (!item.selected) {
                select = true;
                break;
            }
        }
        for (ComponentItem item : items) {
            item.selected = select;
        }
        adapter.notifyDataSetChanged();
        updateSummary();
    }

    private void confirmComponentAction(boolean defaultState) {
        int count = 0;
        for (ComponentItem item : items) {
            if (item.selected) {
                count++;
            }
        }
        if (count == 0) {
            Toast.makeText(this, "Coche au moins un élément.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!rootAuthorized) {
            Toast.makeText(this, "Touche d’abord « Autoriser root ».", Toast.LENGTH_LONG).show();
            requestRoot();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(defaultState ? "Rendre fonctionnels par défaut" : "Activer les éléments cochés")
                .setMessage("Cette action modifiera " + count + " composant(s). Une sauvegarde sera créée avant la modification. Continuer ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Continuer", (dialog, which) -> runComponentAction(defaultState))
                .show();
    }

    private void runComponentAction(boolean defaultState) {
        setRunning(true);
        statusView.setText("Modification des composants...");
        executor.execute(() -> {
            RootCommands.Result root = RootCommands.checkRoot();
            if (!root.success) {
                mainHandler.post(() -> {
                    rootAuthorized = false;
                    rootView.setText("Root : non autorisé");
                    setRunning(false);
                    statusView.setText("Root indisponible : " + root.output);
                });
                return;
            }
            try {
                File backup = new BackupStore(this).write(items, disabledPackageStates);
                int succeeded = 0;
                List<String> failures = new ArrayList<>();
                for (ComponentItem item : items) {
                    if (!item.selected) {
                        continue;
                    }
                    RootCommands.Result result = defaultState
                            ? RootCommands.defaultState(item.target())
                            : RootCommands.enable(item.target());
                    if (result.success) {
                        succeeded++;
                    } else {
                        failures.add(item.target() + " : " + result.output);
                    }
                }
                String message = "Sauvegarde : " + backup.getName()
                        + " | Réussis : " + succeeded + " | Échecs : " + failures.size();
                if (!failures.isEmpty()) {
                    message += "\n" + failures.get(0);
                }
                final String finalMessage = message;
                mainHandler.post(() -> {
                    setRunning(false);
                    refreshData(finalMessage);
                });
            } catch (Exception e) {
                final String message = "Erreur : " + e.getMessage();
                mainHandler.post(() -> {
                    setRunning(false);
                    statusView.setText(message);
                });
            }
        });
    }

    private void showDisabledPackages() {
        if (disabledPackages.isEmpty()) {
            Toast.makeText(this, "Aucun paquet désactivé détecté. Autorise root pour la liste complète.", Toast.LENGTH_LONG).show();
            return;
        }
        final boolean[] checked = new boolean[disabledPackages.size()];
        new AlertDialog.Builder(this)
                .setTitle("Applications désactivées (" + disabledPackages.size() + ")")
                .setMultiChoiceItems(disabledPackages.toArray(new String[0]), checked,
                        (dialog, which, isChecked) -> checked[which] = isChecked)
                .setNegativeButton("Fermer", null)
                .setPositiveButton("Activer sélectionnés", (dialog, which) -> {
                    List<String> selected = new ArrayList<>();
                    for (int i = 0; i < checked.length; i++) {
                        if (checked[i]) {
                            selected.add(disabledPackages.get(i));
                        }
                    }
                    if (!selected.isEmpty()) {
                        confirmPackageAction(selected);
                    }
                })
                .show();
    }

    private void confirmPackageAction(List<String> packages) {
        if (!rootAuthorized) {
            Toast.makeText(this, "Touche d’abord « Autoriser root ».", Toast.LENGTH_LONG).show();
            requestRoot();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Activer les applications")
                .setMessage(packages.size() + " paquet(s) vont être activés. Une sauvegarde sera créée avant la modification. Continuer ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Continuer", (dialog, which) -> runPackageAction(packages))
                .show();
    }

    private void runPackageAction(List<String> packages) {
        setRunning(true);
        statusView.setText("Activation des paquets...");
        executor.execute(() -> {
            RootCommands.Result root = RootCommands.checkRoot();
            if (!root.success) {
                mainHandler.post(() -> {
                    rootAuthorized = false;
                    rootView.setText("Root : non autorisé");
                    setRunning(false);
                    statusView.setText("Root indisponible : " + root.output);
                });
                return;
            }
            try {
                File backup = new BackupStore(this).write(items, disabledPackageStates);
                int succeeded = 0;
                List<String> failures = new ArrayList<>();
                for (String packageName : packages) {
                    RootCommands.Result result = RootCommands.enable(packageName);
                    if (result.success) {
                        succeeded++;
                    } else {
                        failures.add(packageName + " : " + result.output);
                    }
                }
                String message = "Sauvegarde : " + backup.getName()
                        + " | Réussis : " + succeeded + " | Échecs : " + failures.size();
                if (!failures.isEmpty()) {
                    message += "\n" + failures.get(0);
                }
                final String finalMessage = message;
                mainHandler.post(() -> {
                    setRunning(false);
                    refreshData(finalMessage);
                });
            } catch (Exception e) {
                final String message = "Erreur : " + e.getMessage();
                mainHandler.post(() -> {
                    setRunning(false);
                    statusView.setText(message);
                });
            }
        });
    }

    private void setRunning(boolean value) {
        running = value;
        refreshButton.setEnabled(!value);
        selectButton.setEnabled(!value);
        enableButton.setEnabled(!value);
        defaultButton.setEnabled(!value);
        disabledPackagesButton.setEnabled(!value);
        rootButton.setEnabled(!value);
        listView.setEnabled(!value);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
