package com.drake360.emu;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Recebe o jogo pela lista interna (EXTRA_URI) ou pelo gerenciador de arquivos (ACTION_VIEW).
 * A execução entra quando o núcleo for integrado.
 */
public class GameActivity extends Activity {

    public static final String EXTRA_URI = "game_uri";
    public static final String EXTRA_NAME = "game_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Uri uri = resolveUri(getIntent());
        if (uri == null) {
            Toast.makeText(this, "Não consegui abrir este arquivo.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String name = getIntent().getStringExtra(EXTRA_NAME);
        if (name == null) name = uri.getLastPathSegment();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF0B0612);
        root.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText(name);
        title.setTextColor(0xFFA855F7);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView status = new TextView(this);
        status.setText("Núcleo de emulação ainda não integrado.");
        status.setTextColor(0xFF9C8AB8);
        status.setTextSize(13);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 24, 0, 0);
        root.addView(status);

        setContentView(root);
    }

    private Uri resolveUri(Intent intent) {
        String extra = intent.getStringExtra(EXTRA_URI);
        if (extra != null) return Uri.parse(extra);
        return intent.getData();
    }
}
