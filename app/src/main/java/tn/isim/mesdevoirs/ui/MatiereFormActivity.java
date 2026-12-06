package tn.isim.mesdevoirs.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Matiere;
import tn.isim.mesdevoirs.databinding.ActivityMatiereFormBinding;
import tn.isim.mesdevoirs.viewmodel.MatiereViewModel;

/**
 * Formulaire d'ajout ou de modification d'une matière.
 * - Sans extra : mode AJOUT.
 * - Avec l'extra EXTRA_MATIERE_ID : mode MODIFICATION.
 */
public class MatiereFormActivity extends AppCompatActivity {

    public static final String EXTRA_MATIERE_ID = "extra_matiere_id";
    private static final int PAS_D_ID = -1;

    private ActivityMatiereFormBinding binding;
    private MatiereViewModel viewModel;
    private int matiereId = PAS_D_ID;
    private Matiere matiereCourante; // la matière modifiée (mode modification)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMatiereFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Barres système + clavier : le contenu remonte au-dessus du clavier
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // flèche retour
        }

        viewModel = new ViewModelProvider(this).get(MatiereViewModel.class);

        // Lecture de l'extra envoyé par MainActivity
        matiereId = getIntent().getIntExtra(EXTRA_MATIERE_ID, PAS_D_ID);

        if (matiereId == PAS_D_ID) {
            setTitle(R.string.title_nouvelle_matiere);
        } else {
            setTitle(R.string.title_modifier_matiere);
            binding.btnSupprimer.setVisibility(View.VISIBLE);

            viewModel.getMatiere(matiereId).observe(this, m -> {
                if (m == null) return; // matière supprimée entre-temps
                matiereCourante = m;
                // On remplit les champs seulement au premier affichage :
                // après une rotation, Android a déjà restauré la saisie.
                if (savedInstanceState == null) {
                    binding.editNom.setText(m.getNom());
                    binding.editEnseignant.setText(m.getEnseignant());
                    binding.editEmail.setText(m.getEmailEnseignant());
                }
            });
        }

        binding.btnEnregistrer.setOnClickListener(v -> enregistrer());
        binding.btnSupprimer.setOnClickListener(v -> confirmerSuppression());
    }

    /** Vérifie la saisie puis ajoute ou modifie la matière. */
    private void enregistrer() {
        String nom = texte(binding.editNom.getText());
        String enseignant = texte(binding.editEnseignant.getText());
        String email = texte(binding.editEmail.getText());

        // Robustesse : nom obligatoire
        if (nom.isEmpty()) {
            binding.layoutNom.setError(getString(R.string.err_nom_vide));
            return;
        }
        binding.layoutNom.setError(null);

        // Robustesse : e-mail facultatif, mais valide s'il est rempli
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.setError(getString(R.string.err_email_invalide));
            return;
        }
        binding.layoutEmail.setError(null);

        if (matiereId == PAS_D_ID) {
            viewModel.insert(new Matiere(nom, enseignant, email));
            Toast.makeText(this, R.string.msg_matiere_ajoutee, Toast.LENGTH_SHORT).show();
        } else {
            Matiere m = new Matiere(nom, enseignant, email);
            m.setId(matiereId); // même id → Room met à jour la ligne existante
            viewModel.update(m);
            Toast.makeText(this, R.string.msg_matiere_modifiee, Toast.LENGTH_SHORT).show();
        }
        finish(); // retour à la liste
    }

    /** Demande confirmation avant de supprimer (les devoirs seront aussi supprimés). */
    private void confirmerSuppression() {
        if (matiereCourante == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_suppr_titre)
                .setMessage(R.string.confirm_suppr_msg)
                .setPositiveButton(R.string.btn_supprimer, (d, w) -> {
                    viewModel.delete(matiereCourante);
                    Toast.makeText(this, R.string.msg_matiere_supprimee, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
    }

    /** Flèche retour de la barre du haut. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** Convertit le texte d'un champ en String sans espaces inutiles (jamais null). */
    private static String texte(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }
}