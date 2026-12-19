package com.drake360.emu;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public class GameListActivity extends Activity {

    private static final int BG = 0xFF0B0612;
    private static final int SURFACE = 0xFF1A1026;
    private static final int PURPLE = 0xFF7B2FBE;
    private static final int PURPLE_LIGHT = 0xFFA855F7;
    private static final int TEXT = 0xFFF3E8FF;
    private static final int MUTED = 0xFF9C8AB8;
    private static final int REQ_PICK_FOLDER = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(BG);
        content.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Jogos");
        title.setTextColor(PURPLE_LIGHT);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 24);
        content.addView(title);

        Button pick = styled("Escolher pasta de jogos", true);
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, REQ_PICK_FOLDER);
        });
        content.addView(pick, matchWrap(16));

        if (GameLibrary.savedFolder(this) == null) {
            content.addView(message("Escolha a pasta onde estão seus jogos (.iso ou .xex)."));
        } else {
            List<GameLibrary.Game> games = GameLibrary.scan(this);
            if (games.isEmpty()) {
                content.addView(message("Nenhum jogo reconhecido nesta pasta.\n\n"
                    + "Aceitos: arquivos .iso e .xex válidos."));
            } else {
                for (GameLibrary.Game g : games) {
                    content.addView(gameButton(g));
                }
            }
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.addView(content, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_FOLDER && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            GameLibrary.saveFolder(this, data.getData());
            recreate();
        }
    }

    private TextView message(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(MUTED);
        t.setTextSize(14);
        t.setPadding(0, 24, 0, 0);
        return t;
    }

    private Button gameButton(GameLibrary.Game game) {
        String label = game.name.replaceAll("(?i)\\.(iso|xex)$", "") + "  [" + game.kind + "]";
        Button b = styled(label, false);
        b.setOnClickListener(v -> {
            Intent i = new Intent(this, GameActivity.class);
            i.putExtra(GameActivity.EXTRA_URI, game.uri.toString());
            i.putExtra(GameActivity.EXTRA_NAME, game.name);
            startActivity(i);
        });
        return b;
    }

    private Button styled(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(primary ? PURPLE : SURFACE);
        bg.setCornerRadius(24f);
        bg.setStroke(3, PURPLE_LIGHT);
        b.setBackground(bg);
        return b;
    }

    private LinearLayout.LayoutParams matchWrap(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        return lp;
    }
}
