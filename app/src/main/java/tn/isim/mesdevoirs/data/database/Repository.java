package tn.isim.mesdevoirs.data.database;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.mesdevoirs.data.dao.DevoirDao;
import tn.isim.mesdevoirs.data.dao.MatiereDao;
import tn.isim.mesdevoirs.data.entity.Devoir;
import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.data.entity.MatiereAvecStats;

/**
 * Repository : point d'accès unique aux données.
 * - Les LECTURES renvoient des LiveData (Room les exécute déjà en arrière-plan).
 * - Les ÉCRITURES passent par l'executor pour ne jamais bloquer le thread principal.
 */
public class Repository {

    private final MatiereDao matiereDao;
    private final DevoirDao devoirDao;

    public Repository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        matiereDao = db.matiereDao();
        devoirDao = db.devoirDao();
    }

    // ===================== MATIÈRES =====================
    public LiveData<List<MatiereAvecStats>> getMatieresAvecStats() {
        return matiereDao.getAllAvecStats();
    }

    public LiveData<Matiere> getMatiere(int id) {
        return matiereDao.getById(id);
    }

    public void insertMatiere(Matiere m) {
        AppDatabase.executor.execute(() -> matiereDao.insert(m));
    }

    public void updateMatiere(Matiere m) {
        AppDatabase.executor.execute(() -> matiereDao.update(m));
    }

    public void deleteMatiere(Matiere m) {
        AppDatabase.executor.execute(() -> matiereDao.delete(m));
    }

    // ===================== DEVOIRS =====================
    public LiveData<List<Devoir>> getDevoirs(int matiereId) {
        return devoirDao.getByMatiere(matiereId);
    }

    public LiveData<Devoir> getDevoir(int id) {
        return devoirDao.getById(id);
    }

    public void insertDevoir(Devoir d) {
        AppDatabase.executor.execute(() -> devoirDao.insert(d));
    }

    public void updateDevoir(Devoir d) {
        AppDatabase.executor.execute(() -> devoirDao.update(d));
    }

    public void deleteDevoir(Devoir d) {
        AppDatabase.executor.execute(() -> devoirDao.delete(d));
    }
}