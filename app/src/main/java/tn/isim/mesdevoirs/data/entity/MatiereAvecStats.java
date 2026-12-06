package tn.isim.mesdevoirs.data.entity;

import androidx.room.Embedded;

/**
 * Résultat de requête (pas une table) : une matière + ses statistiques.
 * Sert à afficher "3/5 faits – 60 %" sur l'écran d'accueil.
 */
public class MatiereAvecStats {

    // @Embedded : reprend toutes les colonnes de Matiere (id, nom, ...)
    @Embedded
    public Matiere matiere;

    public int total;   // nombre total de devoirs de la matière
    public int faits;   // nombre de devoirs terminés

    /** Calcul métier : pourcentage de devoirs terminés (0 si aucun devoir). */
    public int getPourcentage() {
        if (total == 0) return 0;          // évite la division par zéro
        return faits * 100 / total;
    }
}