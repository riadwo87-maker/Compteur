package com.example.reparation;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public final class BackupStore {
    private final File directory;

    public BackupStore(Context context) {
        File external = context.getExternalFilesDir("backups");
        if (external != null) {
            directory = external;
        } else {
            directory = new File(context.getFilesDir(), "backups");
        }
    }

    public File write(List<ComponentItem> components, Map<String, Integer> packageStates) throws IOException, JSONException {
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de sauvegarde");
        }

        JSONArray componentArray = new JSONArray();
        for (ComponentItem item : components) {
            JSONObject entry = new JSONObject();
            entry.put("package", item.packageName);
            entry.put("component", item.className);
            entry.put("target", item.target());
            entry.put("applicationState", item.applicationState);
            entry.put("componentState", item.componentState);
            if (item.error != null) {
                entry.put("error", item.error);
            }
            componentArray.put(entry);
        }

        JSONArray packageArray = new JSONArray();
        for (Map.Entry<String, Integer> entry : packageStates.entrySet()) {
            JSONObject object = new JSONObject();
            object.put("package", entry.getKey());
            object.put("state", entry.getValue());
            packageArray.put(object);
        }

        Date now = new Date();
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        SimpleDateFormat fileFormat = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US);

        JSONObject root = new JSONObject();
        root.put("createdAt", isoFormat.format(now));
        root.put("components", componentArray);
        root.put("packages", packageArray);

        File file = new File(directory, "backup-" + fileFormat.format(now) + ".json");
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            writer.write(root.toString(2));
        }
        return file;
    }
}
