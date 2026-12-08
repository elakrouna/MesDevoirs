package tn.isim.mesdevoirs.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.MatiereAvecStats;
import tn.isim.mesdevoirs.databinding.ActivityMainBinding;
import tn.isim.mesdevoirs.viewmodel.MatiereViewModel;

/** Écran d'accueil : liste des matières avec leur avancement. */
public class MainActivity extends AppCompatActivity
        implements MatiereAdapter.OnMatiereClickListener {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Évite que le contenu passe sous les barres système
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        setTitle(R.string.title_matieres);

        // Liste : RecyclerView + ListAdapter
        MatiereAdapter adapter = new MatiereAdapter(this);
        binding.recyclerMatieres.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerMatieres.setAdapter(adapter);

        // ViewModel (survit à la rotation) + LiveData (mise à jour automatique)
        MatiereViewModel viewModel = new ViewModelProvider(this).get(MatiereViewModel.class);
        viewModel.getMatieres().observe(this, liste -> {
            adapter.submitList(liste);
            binding.textVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // Bouton + : formulaire en mode AJOUT
        binding.fabAjouter.setOnClickListener(v ->
                startActivity(new Intent(this, MatiereFormActivity.class)));
    }

    /** Clic simple : ouvrir les devoirs de la matière (Intent explicite + 2 extras). */
    @Override
    public void onMatiereClick(MatiereAvecStats item) {
        Intent intent = new Intent(this, DevoirsActivity.class);
        intent.putExtra(DevoirsActivity.EXTRA_MATIERE_ID, item.matiere.getId());
        intent.putExtra(DevoirsActivity.EXTRA_MATIERE_NOM, item.matiere.getNom());
        startActivity(intent);
    }

    /** Clic long : formulaire en mode MODIFICATION (Intent explicite + extra). */
    @Override
    public void onMatiereLongClick(MatiereAvecStats item) {
        Intent intent = new Intent(this, MatiereFormActivity.class);
        intent.putExtra(MatiereFormActivity.EXTRA_MATIERE_ID, item.matiere.getId());
        startActivity(intent);
    }
}