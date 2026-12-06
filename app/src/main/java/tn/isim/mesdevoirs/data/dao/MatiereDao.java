package tn.isim.mesdevoirs.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.data.entity.MatiereAvecStats;

/** Requêtes sur la table "matiere". Room génère le code automatiquement. */
@Dao
public interface MatiereDao {

    @Insert
    void insert(Matiere matiere);

    @Update
    void update(Matiere matiere);

    @Delete
    void delete(Matiere matiere);

    /**
     * Toutes les matières avec le nombre total de devoirs et le nombre de devoirs faits.
     * LEFT JOIN : on garde aussi les matières qui n'ont encore aucun devoir.
     * LiveData : l'écran est mis à jour automatiquement quand les données changent.
     */
    @Query("SELECT m.*, " +
            "COUNT(d.id) AS total, " +
            "COALESCE(SUM(CASE WHEN d.estFait = 1 THEN 1 ELSE 0 END), 0) AS faits " +
            "FROM matiere m LEFT JOIN devoir d ON d.matiereId = m.id " +
            "GROUP BY m.id ORDER BY m.nom")
    LiveData<List<MatiereAvecStats>> getAllAvecStats();

    /** Requête paramétrée : une matière par son id (pour le formulaire de modification). */
    @Query("SELECT * FROM matiere WHERE id = :id")
    LiveData<Matiere> getById(int id);
}