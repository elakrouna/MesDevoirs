package tn.isim.mesdevoirs.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Réglages mémorisés avec SharedPreferences (enregistrés avec apply()).
 * 3 réglages : thème sombre, ordre de tri des devoirs, prénom de l'utilisateur.
 */
public class PrefsManager {

    private static final String FICHIER = "mesdevoirs_prefs";
    private static final String CLE_THEME_SOMBRE = "theme_sombre";
    private static final String CLE_TRI = "tri";
    private static final String CLE_NOM = "nom";

    public static final String TRI_DATE = "date";
    public static final String TRI_TITRE = "titre";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public boolean isThemeSombre() { return prefs.getBoolean(CLE_THEME_SOMBRE, false); }
    public void setThemeSombre(boolean sombre) { prefs.edit().putBoolean(CLE_THEME_SOMBRE, sombre).apply(); }

    public String getTri() { return prefs.getString(CLE_TRI, TRI_DATE); }
    public void setTri(String tri) { prefs.edit().putString(CLE_TRI, tri).apply(); }

    public String getNom() { return prefs.getString(CLE_NOM, ""); }
    public void setNom(String nom) { prefs.edit().putString(CLE_NOM, nom).apply(); }

    /** Applique le thème clair ou sombre à toute l'application. */
    public static void appliquerTheme(boolean sombre) {
        AppCompatDelegate.setDefaultNightMode(sombre
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}