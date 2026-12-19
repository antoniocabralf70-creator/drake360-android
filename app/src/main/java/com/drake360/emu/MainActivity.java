package com.drake360.emu;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLES20;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int BG = 0xFF0B0612;
    private static final int SURFACE = 0xFF1A1026;
    private static final int PURPLE = 0xFF7B2FBE;
    private static final int PURPLE_LIGHT = 0xFFA855F7;
    private static final int TEXT = 0xFFF3E8FF;
    private static final int MUTED = 0xFF9C8AB8;

    private TextView statusView;
    private Button startButton;
    private boolean coreReady = false; // vira true quando o núcleo estiver integrado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        statusView.setText(detectStatus());
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(BG);
        root.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Drake 360");
        title.setTextColor(PURPLE_LIGHT);
        title.setTextSize(36);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Xbox 360 para celulares antigos");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 40);
        root.addView(subtitle);

        statusView = new TextView(this);
        statusView.setTextColor(TEXT);
        statusView.setTextSize(15);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(32, 24, 32, 24);
        statusView.setBackground(roundedBox(SURFACE, PURPLE));
        root.addView(statusView);

        Button libraryButton = styledButton("Jogos", false);
        libraryButton.setOnClickListener(v ->
            startActivity(new Intent(this, GameListActivity.class)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 40;
        root.addView(libraryButton, lp);

        startButton = styledButton("Iniciar", true);
        startButton.setEnabled(false);
        startButton.setOnClickListener(v -> {
            if (coreReady) {
                Toast.makeText(this, "Iniciando...", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = 16;
        root.addView(startButton, lp2);

        setContentView(root);
    }

    private Button styledButton(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setBackground(roundedBox(primary ? PURPLE : SURFACE, PURPLE_LIGHT));
        return b;
    }

    private GradientDrawable roundedBox(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(24f);
        d.setStroke(3, stroke);
        return d;
    }

    /** Texto de status com o perfil detectado. A GPU só responde com contexto GL ativo, então usa o nome do SoC. */
    private String detectStatus() {
        String soc = HardwareProfile.socName();
        if (soc.isEmpty()) soc = "desconhecido";
        HardwareProfile.Tier tier = HardwareProfile.socTier();
        switch (tier) {
            case ULTRA:
                return "SoC: " + soc + "\nPerfil: Ultra (865/866+)";
            case BASE:
                return "SoC: " + soc + "\nPerfil: Base (linha 800)";
            default:
                return "SoC: " + soc + "\nAparelho fora da lista suportada\n(linha 800 ou superior)";
        }
    }
}
