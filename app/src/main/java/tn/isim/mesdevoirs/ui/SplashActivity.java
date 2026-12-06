package tn.isim.mesdevoirs.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.mesdevoirs.databinding.ActivitySplashBinding;

/**
 * Écran de démarrage : affiché 2 secondes puis ouvre l'accueil.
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
        super.onCreate(savedInstanceState);
        // ViewBinding : classe générée automatiquement depuis activity_splash.xml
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