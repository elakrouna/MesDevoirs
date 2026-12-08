package tn.isim.mesdevoirs.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.databinding.ActivitySettingsBinding;
import tn.isim.mesdevoirs.util.PrefsManager;

/** Écran des réglages : 3 préférences enregistrées avec SharedPreferences. */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        setTitle(R.string.title_reglages);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = new PrefsManager(this);

        // Premier affichage : on charge les valeurs enregistrées
        // (après une rotation, Android restaure lui-même l'état des champs)
        if (savedInstanceState == null) {
            binding.switchTheme.setChecked(prefs.isThemeSombre());
            if (PrefsManager.TRI_TITRE.equals(prefs.getTri())) {
                binding.radioTitre.setChecked(true);
            } else {
                binding.radioDate.setChecked(true);
            }
            binding.editNom.setText(prefs.getNom());
        }

        // Le thème s'applique immédiatement, sans redémarrer l'application
        binding.switchTheme.setOnCheckedChangeListener((btn, sombre) -> {
            prefs.setThemeSombre(sombre);
            PrefsManager.appliquerTheme(sombre);
        });

        binding.btnEnregistrer.setOnClickListener(v -> {
            prefs.setTri(binding.radioTitre.isChecked() ? PrefsManager.TRI_TITRE : PrefsManager.TRI_DATE);
            CharSequence nom = binding.editNom.getText();
            prefs.setNom(nom == null ? "" : nom.toString().trim());
            Toast.makeText(this, R.string.msg_reglages_enregistres, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}