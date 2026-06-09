package com.example.geradorcatalogos.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geradorcatalogos.R;
import com.example.geradorcatalogos.model.Fantasia;

import java.util.ArrayList;
import java.util.List;

public class SelecaoAdapter extends RecyclerView.Adapter<SelecaoAdapter.SelecaoViewHolder> {

    private List<Fantasia> listaCompleta = new ArrayList<>();
    // Esta é a lista mágica que guarda apenas quem vai pro PDF!
    private List<Fantasia> listaSelecionados = new ArrayList<>();

    public void setFantasias(List<Fantasia> fantasias) {
        this.listaCompleta = fantasias;
        // Por padrão, já deixamos todas as fantasias selecionadas ao abrir a tela
        this.listaSelecionados = new ArrayList<>(fantasias);
        notifyDataSetChanged();
    }

    // O Gerador vai chamar este método na hora de criar o PDF
    public List<Fantasia> getFantasiasSelecionadas() {
        return listaSelecionados;
    }

    @NonNull
    @Override
    public SelecaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selecao, parent, false);
        return new SelecaoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SelecaoViewHolder holder, int position) {
        Fantasia fantasia = listaCompleta.get(position);

        holder.txtNome.setText(fantasia.nome_produto);
        holder.txtPreco.setText(String.format("R$ %.2f", fantasia.preco_varejo));

        // Lógica da Imagem (tira o cinza se tiver foto)
        if (fantasia.uri_imagem != null && !fantasia.uri_imagem.isEmpty()) {
            holder.imgFoto.setImageURI(android.net.Uri.parse(fantasia.uri_imagem));
            holder.imgFoto.setImageTintList(null);
            holder.imgFoto.setPadding(0, 0, 0, 0);
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_estoque);
        }

        // Lógica do CheckBox à prova de falhas (para não bugar no scroll)
        holder.cbSelecionar.setOnCheckedChangeListener(null);
        holder.cbSelecionar.setChecked(listaSelecionados.contains(fantasia));

        holder.cbSelecionar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!listaSelecionados.contains(fantasia)) listaSelecionados.add(fantasia);
            } else {
                listaSelecionados.remove(fantasia);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaCompleta.size();
    }

    class SelecaoViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbSelecionar;
        ImageView imgFoto;
        TextView txtNome, txtPreco;

        public SelecaoViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelecionar = itemView.findViewById(R.id.cbSelecionar);
            imgFoto = itemView.findViewById(R.id.imgMiniaturaSelecao);
            txtNome = itemView.findViewById(R.id.txtNomeSelecao);
            txtPreco = itemView.findViewById(R.id.txtPrecoSelecao);
        }
    }
}