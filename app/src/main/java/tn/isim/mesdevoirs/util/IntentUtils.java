package tn.isim.mesdevoirs.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.CalendarContract;
import android.widget.Toast;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Devoir;

/**
 * Intents IMPLICITES : on décrit l'action voulue (ajouter un événement, partager, écrire un e-mail)
 * et Android choisit l'application capable de la faire.
 * Chaque appel est protégé contre ActivityNotFoundException (aucune application compatible).
 */
public final class IntentUtils {

    private static final long UN_JOUR_MS = 24L * 60 * 60 * 1000;

    private IntentUtils() { }

    /** 1) Ajout au calendrier : ouvre l'application Agenda avec le devoir pré-rempli. */
    public static void ajouterAuCalendrier(Context ctx, Devoir d, String nomMatiere) {
        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, nomMatiere + " – " + d.getTitre())
                .putExtra(CalendarContract.Events.DESCRIPTION, d.getDescription())
                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, d.getDateLimite())
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, d.getDateLimite() + UN_JOUR_MS);
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.err_pas_app_calendrier, Toast.LENGTH_SHORT).show();
        }
    }

    /** 2) Partage : WhatsApp, Messenger, SMS... selon ce qui est installé. */
    public static void partager(Context ctx, Devoir d, String nomMatiere) {
        String texte = ctx.getString(R.string.partage_texte,
                d.getTitre(), nomMatiere, DateUtils.formater(d.getDateLimite()));
        Intent intent = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, texte);
        try {
            ctx.startActivity(Intent.createChooser(intent, ctx.getString(R.string.partage_choix)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.err_pas_app_partage, Toast.LENGTH_SHORT).show();
        }
    }

    /** 3) E-mail à l'enseignant : ouvre l'application e-mail avec l'adresse et le sujet. */
    public static void envoyerEmail(Context ctx, String email, String nomMatiere) {
        // Robustesse : pas d'adresse enregistrée
        if (email == null || email.trim().isEmpty()) {
            Toast.makeText(ctx, R.string.err_pas_email_enseignant, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO)
                .setData(Uri.parse("mailto:" + email.trim()))
                .putExtra(Intent.EXTRA_SUBJECT, ctx.getString(R.string.email_sujet, nomMatiere));
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, R.string.err_pas_app_email, Toast.LENGTH_SHORT).show();
        }
    }
}