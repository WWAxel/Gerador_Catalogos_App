package com.example.geradorcatalogos.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geradorcatalogos.R;
import com.example.geradorcatalogos.database.AppDatabase;
import com.example.geradorcatalogos.model.LayoutCatalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class LayoutAdapter extends RecyclerView.Adapter<LayoutAdapter.LayoutViewHolder> {

    private List<LayoutCatalogo> listaLayouts = new ArrayList<>();
    private OnLayoutClickListener listener;

    public interface OnLayoutClickListener {
        void onAtivarClick(LayoutCatalogo layout);
        void onExcluirClick(LayoutCatalogo layout);
    }

    public void setOnLayoutClickListener(OnLayoutClickListener listener) {
        this.listener = listener;
    }

    public void setLayouts(List<LayoutCatalogo> layouts) {
        this.listaLayouts = layouts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LayoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_layout, parent, false);
        return new LayoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LayoutViewHolder holder, int position) {
        LayoutCatalogo layout = listaLayouts.get(position);

        holder.txtNome.setText(layout.nome_layout);
        holder.rbAtivo.setChecked(layout.is_selecionado);

        if (layout.uri_imagem != null && !layout.uri_imagem.isEmpty()) {
            holder.imgThumb.setImageURI(android.net.Uri.parse(layout.uri_imagem));
        }

        holder.itemView.setOnClickListener(v -> {
            // 1. Descobre a posição exata que o usuário clicou na tela
            int posicao = holder.getAdapterPosition();

            // Trava de segurança: se a posição for inválida (ex: item deletado), cancela o clique
            if (posicao == RecyclerView.NO_POSITION) return;

            // 2. Pesca o layout específico daquela posição
            LayoutCatalogo layoutClicado = listaLayouts.get(posicao);
            boolean jaEstavaSelecionado = layoutClicado.is_selecionado;

            // 3. Desmarca todos os itens da lista
            for (LayoutCatalogo l : listaLayouts) {
                l.is_selecionado = false;
            }

            // 4. Inverte apenas o que foi clicado (Toggle)
            layoutClicado.is_selecionado = !jaEstavaSelecionado;

            // 5. Avisa a tela para se redesenhar com a nova seleção
            notifyDataSetChanged();

            // 6. Salva as mudanças no Banco de Dados em Segundo Plano
            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase db = AppDatabase.getInstance(v.getContext());

                // Manda o banco atualizar o status de todos os layouts
                for (LayoutCatalogo l : listaLayouts) {
                    db.layoutDao().atualizarLayout(l);
                }
            });
        });

        // Clique na lixeira exclui o layout
        holder.btnExcluir.setOnClickListener(v -> {
            if (listener != null) listener.onExcluirClick(layout);
        });
    }

    @Override
    public int getItemCount() {
        return listaLayouts.size();
    }

    class LayoutViewHolder extends RecyclerView.ViewHolder {
        ImageView imgThumb, btnExcluir;
        TextView txtNome;
        RadioButton rbAtivo;

        public LayoutViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.imgThumbLayout);
            btnExcluir = itemView.findViewById(R.id.btnExcluirLayout);
            txtNome = itemView.findViewById(R.id.txtNomeLayout);
            rbAtivo = itemView.findViewById(R.id.rbLayoutAtivo);
        }
    }
}