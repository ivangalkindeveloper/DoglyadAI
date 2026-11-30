package com.medical.doglyad.ai.tests;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public final class RegressionMailActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        File[] sessions = new File(getFilesDir(), "regression-mail").listFiles(File::isDirectory);
        Intent intent = getIntent();
        if (!"com.medical.doglyad.ai.local.test".equals(getPackageName())
                || sessions == null || sessions.length != 1
                || !(Intent.ACTION_VIEW.equals(intent.getAction()) || Intent.ACTION_SENDTO.equals(intent.getAction()))
                || intent.getData() == null || !"mailto".equals(intent.getData().getScheme())) {
            finish();
            return;
        }
        File session = sessions[0];
        try {
            UUID.fromString(session.getName());
        } catch (IllegalArgumentException invalidSession) {
            finish();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(40, 80, 40, 40);
        TextView title = new TextView(this);
        title.setText("Почтовый клиент");
        title.setTextSize(24);
        content.addView(title);
        Button cancel = new Button(this);
        cancel.setText("Отмена");
        cancel.setOnClickListener(view -> {
            cancel.setEnabled(false);
            try {
                JSONObject received = new JSONObject()
                        .put("adapter", "external-application").put("canceled", true)
                        .put("action", intent.getAction()).put("url", intent.getDataString())
                        .put("session", session.getName());
                File file = new File(session, String.format(Locale.ROOT, "%020d.json", System.nanoTime()));
                if (!file.createNewFile()) throw new IOException("Duplicate mail event");
                try (FileOutputStream output = new FileOutputStream(file)) {
                    output.write(received.toString().getBytes(StandardCharsets.UTF_8));
                }
            } catch (IOException | JSONException error) {
                throw new IllegalStateException("Could not record the cancellation", error);
            }
            setResult(RESULT_CANCELED);
            finish();
        });
        content.addView(cancel);
        setContentView(content);
    }
}
