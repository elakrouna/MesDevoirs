package tn.isim.mesdevoirs.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.mesdevoirs.databinding.ActivitySplashBinding;
import tn.isim.mesdevoirs.util.PrefsManager;

/**
 * Écran de démarrage : applique le thème enregistré, s'affiche 2 secondes puis ouvre l'accueil.
 * finish() empêche de revenir au Splash avec le bouton Retour.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long DUREE_SPLASH = 2000; // 2 secondes

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable ouvrirAccueil = () -> {
        // Intent explicite : on désigne précisément l'écran à ouvrir
        startActivity(new Intent(this, MainActivity.class));
        finish(); // le Splash est retiré de la pile
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Applique le thème enregistré (clair ou sombre) dès le démarrage
        PrefsManager.appliquerTheme(new PrefsManager(this).isThemeSombre());

        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        handler.postDelayed(ouvrirAccueil, DUREE_SPLASH);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Si l'utilisateur quitte pendant le Splash, on n'ouvre pas l'accueil
        handler.removeCallbacks(ouvrirAccueil);
    }
}