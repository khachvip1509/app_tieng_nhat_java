package vn.hocngoaingu.app.ui;

import android.content.res.AssetManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class KanaStrokeCatalog {
    private static final String ASSET_NAME = "kana_strokes.json";
    private static final int EXPECTED_KANA_COUNT = 92;
    private final Map<String, List<String>> strokesByKana;

    private KanaStrokeCatalog(Map<String, List<String>> strokesByKana) {
        this.strokesByKana = Collections.unmodifiableMap(strokesByKana);
    }

    public static KanaStrokeCatalog load(AssetManager assets) throws IOException, JSONException {
        String json;
        try (InputStream input = assets.open(ASSET_NAME);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            json = new String(output.toByteArray(), StandardCharsets.UTF_8);
        }

        JSONObject root = new JSONObject(json);
        Map<String, List<String>> strokesByKana = new HashMap<>();
        Iterator<String> keys = root.keys();
        while (keys.hasNext()) {
            String kana = keys.next();
            if (kana.startsWith("_")) continue;
            JSONArray sourceStrokes = root.getJSONArray(kana);
            if (sourceStrokes.length() == 0) {
                throw new JSONException("No stroke paths for " + kana);
            }
            List<String> paths = new ArrayList<>(sourceStrokes.length());
            for (int index = 0; index < sourceStrokes.length(); index++) {
                paths.add(sourceStrokes.getString(index));
            }
            strokesByKana.put(kana, Collections.unmodifiableList(paths));
        }
        if (strokesByKana.size() != EXPECTED_KANA_COUNT) {
            throw new JSONException("Expected " + EXPECTED_KANA_COUNT
                    + " kana stroke paths, found " + strokesByKana.size());
        }
        return new KanaStrokeCatalog(strokesByKana);
    }

    public List<String> getStrokes(String kana) {
        return strokesByKana.get(kana);
    }
}
