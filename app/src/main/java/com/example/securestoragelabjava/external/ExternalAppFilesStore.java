package com.example.securestoragelabjava.external;

import android.content.Context;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ExternalAppFilesStore {

    private ExternalAppFilesStore() {}

    public static String write(Context context, String fileName, String content) throws Exception {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return null;
        File file = new File(dir, fileName);
        Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
        return file.getAbsolutePath(); // retourne le chemin pour vérification
    }

    public static String read(Context context, String fileName) throws Exception {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return null;
        File file = new File(dir, fileName);
        if (!file.exists()) return null;
        return Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    public static boolean delete(Context context, String fileName) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return false;
        return new File(dir, fileName).delete();
    }
}