package com.drake360.emu;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Pasta de jogos escolhida pelo usuário (Storage Access Framework).
 * ISO é reconhecido pela extensão. XEX é validado pelo cabeçalho "XEX2".
 */
public final class GameLibrary {

    private static final String PREFS = "drake360";
    private static final String KEY_TREE = "games_tree_uri";
    private static final byte[] XEX_MAGIC = {'X', 'E', 'X', '2'};

    private GameLibrary() {}

    public static final class Game {
        public final String name;
        public final Uri uri;
        public final String kind;

        Game(String name, Uri uri, String kind) {
            this.name = name;
            this.uri = uri;
            this.kind = kind;
        }
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveFolder(Context ctx, Uri treeUri) {
        ctx.getContentResolver().takePersistableUriPermission(
            treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        prefs(ctx).edit().putString(KEY_TREE, treeUri.toString()).apply();
    }

    public static Uri savedFolder(Context ctx) {
        String s = prefs(ctx).getString(KEY_TREE, null);
        return s == null ? null : Uri.parse(s);
    }

    public static List<Game> scan(Context ctx) {
        List<Game> out = new ArrayList<>();
        Uri tree = savedFolder(ctx);
        if (tree == null) return out;

        DocumentFile dir = DocumentFile.fromTreeUri(ctx, tree);
        if (dir == null || !dir.isDirectory()) return out;

        for (DocumentFile f : dir.listFiles()) {
            String name = f.getName();
            if (!f.isFile() || name == null) continue;
            String lower = name.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".iso")) {
                out.add(new Game(name, f.getUri(), "ISO"));
            } else if (lower.endsWith(".xex") && isXex(ctx, f.getUri())) {
                out.add(new Game(name, f.getUri(), "XEX"));
            }
        }
        return out;
    }

    private static boolean isXex(Context ctx, Uri uri) {
        InputStream in = null;
        try {
            in = ctx.getContentResolver().openInputStream(uri);
            if (in == null) return false;
            byte[] head = new byte[4];
            int n = in.read(head);
            return n == 4 && Arrays.equals(head, XEX_MAGIC);
        } catch (IOException e) {
            return false;
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
    }
}
