package com.example.geradorcatalogos.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geradorcatalogos.R;
import com.example.geradorcatalogos.model.Fantasia;

import java.util.ArrayList;
import java.util.List;

// O Adapter precisa "herdar" (extends) as regras padrão de listas do Android
public class FantasiaAdapter extends RecyclerView.Adapter<FantasiaAdapter.FantasiaViewHolder> {

    // A lista em branco que vai receber os dados do banco
    private List<Fantasia> listaFantasias = new ArrayList<>();

    // Criando um canal de comunicação para quando o usuário clicar em uma fantasia da lista
    public interface OnItemClickListener {
        void onItemClick(Fantasia fantasia);
    }
    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    // Método para a tela de Estoque entregar a lista atualizada para este Adapter
    public void setFantasias(List<Fantasia> fantasias) {
        this.listaFantasias = fantasias;
        notifyDataSetChanged(); // Avisa a tela que os dados mudaram e ela precisa se redesenhar
    }

    @NonNull
    @Override
    public FantasiaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Pega aquele molde XML (item_fantasia) que você desenhou e "infla" (transforma em tela real)
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fantasia, parent, false);
        return new FantasiaViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull FantasiaViewHolder holder, int position) {
        Fantasia fantasiaAtual = listaFantasias.get(position);

        holder.txtNome.setText(fantasiaAtual.nome_produto);

        // Pega o gênero (se for antigo/nulo, coloca "Não definido")
        String generoTexto = fantasiaAtual.genero != null ? fantasiaAtual.genero : "Não definido";

        // Agora o texto é 100% dinâmico!
        String detalhes = "Tamanho: " + fantasiaAtual.tamanho + " | Tema: " + fantasiaAtual.tag_tema + "\nGênero: " + generoTexto;
        holder.txtDetalhes.setText(detalhes);

        String precoFormatado = String.format("R$ %.2f", fantasiaAtual.preco_varejo);
        holder.txtPreco.setText(precoFormatado);

        // LÓGICA DA IMAGEM E DO CINZA
        if (fantasiaAtual.uri_imagem != null && !fantasiaAtual.uri_imagem.isEmpty()) {
            holder.imgFoto.setImageURI(android.net.Uri.parse(fantasiaAtual.uri_imagem));
            holder.imgFoto.setImageTintList(null); // Tira o cinza da miniatura na lista
            holder.imgFoto.setPadding(0, 0, 0, 0);
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_estoque);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(fantasiaAtual);
        });
    }

    @Override
    public int getItemCount() {
        // Conta quantas fantasias existem para o Android saber quantos moldes criar
        return listaFantasias.size();
    }

    // A classe interna que "segura" os elementos visuais do nosso molde
    class FantasiaViewHolder extends RecyclerView.ViewHolder {
        private TextView txtNome;
        private TextView txtDetalhes;
        private TextView txtPreco;
        private ImageView imgFoto; // Preparado para quando colocarmos a foto real

        public FantasiaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.txtItemNome);
            txtDetalhes = itemView.findViewById(R.id.txtItemTamanhoTema);
            txtPreco = itemView.findViewById(R.id.txtItemPreco);
            imgFoto = itemView.findViewById(R.id.imgItemFantasia);
        }
    }
}