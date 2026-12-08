package tn.isim.mesdevoirs.ui;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.mesdevoirs.R;
import tn.isim.mesdevoirs.data.entity.Devoir;
import tn.isim.mesdevoirs.databinding.ItemDevoirBinding;
import tn.isim.mesdevoirs.util.DateUtils;

/** Adaptateur de la liste des devoirs (ListAdapter + DiffUtil). */
public class DevoirAdapter extends ListAdapter<Devoir, DevoirAdapter.DevoirViewHolder> {

    /** Les actions sur un devoir sont remontées à l'Activity par cette interface. */
    public interface OnDevoirListener {
        void onDevoirClick(Devoir d);                  // modifier
        void onFaitChange(Devoir d, boolean estFait);  // case cochée / décochée
        void onCalendrier(Devoir d);                   // Intent implicite calendrier
        void onPartager(Devoir d);                     // Intent implicite partage
    }

    private final OnDevoirListener listener;

    public DevoirAdapter(OnDevoirListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Devoir> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Devoir>() {
                @Override
                public boolean areItemsTheSame(@NonNull Devoir a, @NonNull Devoir b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Devoir a, @NonNull Devoir b) {
                    return a.getTitre().equals(b.getTitre())
                            && Objects.equals(a.getDescription(), b.getDescription())
                            && a.getDateLimite() == b.getDateLimite()
                            && a.isEstFait() == b.isEstFait();
                }
            };

    @NonNull
    @Override
    public DevoirViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new DevoirViewHolder(ItemDevoirBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull DevoirViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class DevoirViewHolder extends RecyclerView.ViewHolder {
        private final ItemDevoirBinding b;

        DevoirViewHolder(ItemDevoirBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Devoir d, OnDevoirListener listener) {
            Context ctx = b.getRoot().getContext();

            // Titre barré si le devoir est fait
            b.textTitre.setText(d.getTitre());
            if (d.isEstFait()) {
                b.textTitre.setPaintFlags(b.textTitre.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                b.textTitre.setPaintFlags(b.textTitre.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            b.textDate.setText(ctx.getString(R.string.date_limite, DateUtils.formater(d.getDateLimite())));

            // CALCUL MÉTIER : état du devoir selon les jours restants
            int couleur;
            String etat;
            if (d.isEstFait()) {
                etat = ctx.getString(R.string.etat_fait);
                couleur = R.color.vert_fait;
            } else {
                int jours = DateUtils.joursRestants(d.getDateLimite());
                if (jours < 0) {
                    etat = ctx.getString(R.string.etat_en_retard, -jours);
                    couleur = R.color.rouge_retard;
                } else if (jours == 0) {
                    etat = ctx.getString(R.string.etat_aujourdhui);
                    couleur = R.color.orange_urgent;
                } else if (jours == 1) {
                    etat = ctx.getString(R.string.etat_demain);
                    couleur = R.color.orange_urgent;
                } else {
                    etat = ctx.getString(R.string.etat_jours_restants, jours);
                    couleur = (jours <= 3) ? R.color.orange_urgent : R.color.primaire;
                }
            }
            b.textEtat.setText(etat);
            b.textEtat.setTextColor(ContextCompat.getColor(ctx, couleur));

            // Case à cocher : on retire l'ancien écouteur avant setChecked
            // (sinon le recyclage des lignes déclencherait de faux clics)
            b.checkFait.setOnCheckedChangeListener(null);
            b.checkFait.setChecked(d.isEstFait());
            b.checkFait.setOnCheckedChangeListener((btn, coche) -> listener.onFaitChange(d, coche));

            b.getRoot().setOnClickListener(v -> listener.onDevoirClick(d));
            b.btnCalendrier.setOnClickListener(v -> listener.onCalendrier(d));
            b.btnPartager.setOnClickListener(v -> listener.onPartager(d));
        }
    }
}