package tn.isim.mesdevoirs.util;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Outils de calcul sur les dates.
 * Les dates sont stockées en millisecondes (long) dans la base.
 */
public final class DateUtils {

    private static final long MS_PAR_JOUR = 24L * 60 * 60 * 1000; // 86 400 000

    private DateUtils() { } // classe utilitaire : pas d'instance

    /** Ramène une date à minuit (00:00:00.000) pour comparer des jours entiers. */
    public static long debutDuJour(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /**
     * CALCUL MÉTIER : nombre de jours entre aujourd'hui et la date limite.
     *  > 0 : jours restants ; 0 : c'est aujourd'hui ; < 0 : en retard.
     * Math.round évite les erreurs d'une heure lors du changement d'heure été/hiver.
     */
    public static int joursRestants(long dateLimite) {
        long aujourdhui = debutDuJour(System.currentTimeMillis());
        long limite = debutDuJour(dateLimite);
        return (int) Math.round((limite - aujourdhui) / (double) MS_PAR_JOUR);
    }

    /** Affiche une date selon la langue du téléphone (ex. "10 déc. 2026" / "Dec 10, 2026"). */
    public static String formater(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(millis);
    }
}