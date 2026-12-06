package tn.isim.mesdevoirs.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.mesdevoirs.data.database.Repository;
import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.data.entity.MatiereAvecStats;

/**
 * ViewModel des matières : garde les données pendant la rotation de l'écran
 * et fait le lien entre les Activities et le Repository.
 */
public class MatiereViewModel extends AndroidViewModel {

    private final Repository repository;
    private final LiveData<List<MatiereAvecStats>> matieres;

    public MatiereViewModel(@NonNull Application application) {
        super(application);
        repository = new Repository(application);
        matieres = repository.getMatieresAvecStats();
    }

    public LiveData<List<MatiereAvecStats>> getMatieres() { return matieres; }

    public LiveData<Matiere> getMatiere(int id) { return repository.getMatiere(id); }

    public void insert(Matiere m) { repository.insertMatiere(m); }

    public void update(Matiere m) { repository.updateMatiere(m); }

    public void delete(Matiere m) { repository.deleteMatiere(m); }
}