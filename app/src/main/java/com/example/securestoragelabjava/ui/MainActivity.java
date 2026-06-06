package com.example.securestoragelabjava.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.securestoragelabjava.R;
import com.example.securestoragelabjava.cache.CacheStore;
import com.example.securestoragelabjava.external.ExternalAppFilesStore;
import com.example.securestoragejava.files.InternalTextStore;
import com.example.securestoragelabjava.files.StudentJsonStore;
import com.example.securestoragejava.model.Student;
import com.example.securestoragejava.prefs.AppPrefs;
import com.example.securestoragejava.prefs.SecurePrefs;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SecureStorageJava";
    private final List<String> langs = Arrays.asList("fr", "en", "ar");

    private EditText etName, etToken;
    private Spinner spLang;
    private Switch swDark;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etToken = findViewById(R.id.etToken);
        spLang = findViewById(R.id.spLang);
        swDark = findViewById(R.id.swDark);
        tvResult = findViewById(R.id.tvResult);

        setupLangSpinner();
        loadPrefsToUi(); // charge les dernières préférences

        findViewById(R.id.btnSavePrefs).setOnClickListener(v -> savePrefs());
        findViewById(R.id.btnLoadPrefs).setOnClickListener(v -> loadPrefsToUi());
        findViewById(R.id.btnSaveJson).setOnClickListener(v -> saveJsonFile());
        findViewById(R.id.btnLoadJson).setOnClickListener(v -> loadJsonFile());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearAll());
    }

    private void setupLangSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, langs);
        spLang.setAdapter(adapter);
    }

    private void savePrefs() {
        String name = etName.getText().toString().trim();
        String lang = langs.get(spLang.getSelectedItemPosition());
        String theme = swDark.isChecked() ? "dark" : "light";

        boolean ok = AppPrefs.save(this, name, lang, theme, false);
        String token = etToken.getText().toString();
        if (!token.isBlank()) {
            try {
                SecurePrefs.saveToken(this, token);
            } catch (Exception e) {
                tvResult.setText("Erreur chiffrement : " + e.getMessage());
                return;
            }
        }

        // Log sécurisé : on ne loggue pas le token
        Log.d(TAG, "Prefs sauvegardées | name=" + name + " lang=" + lang + " theme=" + theme);

        // Écriture d'un cache temporaire
        try {
            CacheStore.write(this, "last_ui.txt", "name=" + name + ", lang=" + lang);
        } catch (Exception ignored) {}

        tvResult.setText("✅ Sauvegarde prefs OK\n" +
                "name=" + name + "\nlang=" + lang + "\ntheme=" + theme +
                "\ntoken : stocké chiffré (non affiché)");
    }

    private void loadPrefsToUi() {
        AppPrefs.Triple triple = AppPrefs.load(this);
        etName.setText(triple.name);
        swDark.setChecked("dark".equals(triple.theme));

        int idx = langs.indexOf(triple.lang);
        spLang.setSelection(idx >= 0 ? idx : 0);

        int tokenLen = 0;
        try {
            String token = SecurePrefs.loadToken(this);
            tokenLen = token == null ? 0 : token.length();
        } catch (Exception e) {
            tokenLen = -1;
        }

        tvResult.setText("📖 Chargement prefs\n" +
                "name=" + triple.name + "\nlang=" + triple.lang +
                "\ntheme=" + triple.theme + "\ntokenLength=" + tokenLen);
        Log.d(TAG, "Prefs chargées | name=" + triple.name + " lang=" + triple.lang +
                " theme=" + triple.theme + " tokenLength=" + tokenLen);
    }

    private void saveJsonFile() {
        List<Student> students = Arrays.asList(
                new Student(1, "Amina", 20),
                new Student(2, "Omar", 21),
                new Student(3, "Sara", 19)
        );

        try {
            StudentJsonStore.save(this, students);
            InternalTextStore.writeUtf8(this, "note.txt", "Sauvegarde JSON effectuée le " + new java.util.Date());
            tvResult.setText("✅ JSON sauvegardé : " + students.size() + " étudiants");
            Log.d(TAG, "Fichiers internes écrits : students.json, note.txt");
        } catch (Exception e) {
            tvResult.setText("❌ Erreur JSON : " + e.getMessage());
        }
    }

    private void loadJsonFile() {
        List<Student> students = StudentJsonStore.load(this);
        String note;
        try {
            note = InternalTextStore.readUtf8(this, "note.txt");
        } catch (Exception e) {
            note = "(note.txt absent)";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("📂 Chargement JSON\nnote : ").append(note).append("\n");
        if (students.isEmpty()) {
            sb.append("Aucun étudiant trouvé.\n");
        } else {
            sb.append("Étudiants (").append(students.size()).append(") :\n");
            for (Student s : students) {
                sb.append("  - ").append(s.name).append(" (").append(s.age).append(" ans)\n");
            }
        }
        tvResult.setText(sb.toString());
        Log.d(TAG, "JSON chargé : " + students.size() + " étudiants");
    }

    private void clearAll() {
        // 1. Préférences classiques
        AppPrefs.clear(this);
        // 2. Token chiffré
        try {
            SecurePrefs.clear(this);
        } catch (Exception e) {
            Log.e(TAG, "Erreur clear secure prefs", e);
        }
        // 3. Fichiers internes
        StudentJsonStore.delete(this);
        InternalTextStore.delete(this, "note.txt");
        // 4. Cache
        int purged = CacheStore.purge(this);
        // 5. Externe app-specific (optionnel)
        try {
            ExternalAppFilesStore.delete(this, "export.txt");
        } catch (Exception ignored) {}

        // Réinitialiser l'UI
        etName.setText("");
        etToken.setText("");
        swDark.setChecked(false);
        spLang.setSelection(0);

        tvResult.setText("🧹 Nettoyage complet effectué\n" +
                "- prefs (classiques + chiffrées)\n- fichiers students.json / note.txt\n- cache (" + purged + " fichier(s) supprimés)");
        Log.d(TAG, "Nettoyage complet effectué (aucun secret loggué)");
    }
}