package com.example.geradorcatalogos;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geradorcatalogos.adapter.FantasiaAdapter;
import com.example.geradorcatalogos.adapter.LayoutAdapter;
import com.example.geradorcatalogos.database.AppDatabase;
import com.example.geradorcatalogos.model.Fantasia;
import com.example.geradorcatalogos.model.LayoutCatalogo;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class EstoqueActivity extends AppCompatActivity {

    private RecyclerView recyclerFantasias, recyclerLayouts;
    private FantasiaAdapter fantasiaAdapter;
    private LayoutAdapter layoutAdapter;
    private AppDatabase db;

    // Lançador da Galeria para importar fundos (Com permissão permanente)
    private final ActivityResultLauncher<Intent> abridorGaleriaLayout = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        salvarNovoLayoutNoBanco(uri.toString());
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estoque);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = AppDatabase.getInstance(this);

        // --- CONFIGURAÇÃO DA LISTA DE FANTASIAS ---
        fantasiaAdapter = new FantasiaAdapter();
        recyclerFantasias = findViewById(R.id.recyclerFantasias);
        recyclerFantasias.setLayoutManager(new LinearLayoutManager(this));
        recyclerFantasias.setAdapter(fantasiaAdapter);

        // --- CONFIGURAÇÃO DA NOVA LISTA DE LAYOUTS ---
        layoutAdapter = new LayoutAdapter();
        recyclerLayouts = findViewById(R.id.recyclerLayouts);
        recyclerLayouts.setLayoutManager(new LinearLayoutManager(this));
        recyclerLayouts.setAdapter(layoutAdapter);

        // Ações do LayoutAdapter (Ativar e Excluir)
        layoutAdapter.setOnLayoutClickListener(new LayoutAdapter.OnLayoutClickListener() {
            @Override
            public void onAtivarClick(LayoutCatalogo layout) {
                // Desmarca todos e marca o selecionado
                db.layoutDao().desmarcarTodos();
                db.layoutDao().marcarComoSelecionado(layout.id_layout);
                carregarLayouts(); // Recarrega a lista para mostrar a bolinha verde
            }

            @Override
            public void onExcluirClick(LayoutCatalogo layout) {
                db.layoutDao().deletarLayout(layout);
                carregarLayouts();
                Toast.makeText(EstoqueActivity.this, "Layout excluído!", Toast.LENGTH_SHORT).show();
            }
        });

        // --- LIGAÇÕES DE TELA ---

        TextView abaItens = findViewById(R.id.abaItens);
        TextView abaLayouts = findViewById(R.id.abaLayouts);
        RelativeLayout conteudoItens = findViewById(R.id.conteudoItens);
        RelativeLayout conteudoLayouts = findViewById(R.id.conteudoLayouts);
        FloatingActionButton fabAdicionar = findViewById(R.id.fabAdicionar);
        Button btnAdicionarLayout = findViewById(R.id.btnAdicionarLayout);

        // --- AÇÕES DAS ABAS ---
        abaItens.setOnClickListener(v -> {
            conteudoItens.setVisibility(View.VISIBLE);
            conteudoLayouts.setVisibility(View.GONE);
            abaItens.setTextColor(Color.parseColor("#4267B2"));
            abaItens.setTypeface(null, Typeface.BOLD);
            abaLayouts.setTextColor(Color.parseColor("#757575"));
            abaLayouts.setTypeface(null, Typeface.NORMAL);
        });

        abaLayouts.setOnClickListener(v -> {
            conteudoItens.setVisibility(View.GONE);
            conteudoLayouts.setVisibility(View.VISIBLE);
            abaLayouts.setTextColor(Color.parseColor("#4267B2"));
            abaLayouts.setTypeface(null, Typeface.BOLD);
            abaItens.setTextColor(Color.parseColor("#757575"));
            abaItens.setTypeface(null, Typeface.NORMAL);
        });

        // --- BOTÕES DE ADICIONAR ---
        fabAdicionar.setOnClickListener(v -> {
            Intent intent = new Intent(EstoqueActivity.this, CadastroItens.class);
            startActivity(intent);
        });

        btnAdicionarLayout.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            abridorGaleriaLayout.launch(intent);
        });

        // --- CLIQUE NA FANTASIA (EDIÇÃO) ---
        fantasiaAdapter.setOnItemClickListener(fantasia -> {
            Intent intent = new Intent(EstoqueActivity.this, CadastroItens.class);
            intent.putExtra("ID_FANTASIA", fantasia.id_fantasia);
            startActivity(intent);
        });



        // --- NAVEGAÇÃO ---
        LinearLayout btnNavHome = findViewById(R.id.btnNavHome);
        LinearLayout btnNavConfig = findViewById(R.id.btnNavConfig);

        btnNavHome.setOnClickListener(v -> {
            Intent intent = new Intent(EstoqueActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnNavConfig.setOnClickListener(v -> {
            Intent intent = new Intent(EstoqueActivity.this, ConfigActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFantasias();
        carregarLayouts();
    }

    private void carregarFantasias() {
        List<Fantasia> listaFantasias = db.fantasiaDao().obterTodasFantasias();
        fantasiaAdapter.setFantasias(listaFantasias);
    }

    private void carregarLayouts() {
        List<LayoutCatalogo> lista = db.layoutDao().obterTodosLayouts();
        layoutAdapter.setLayouts(lista);
    }

    private void salvarNovoLayoutNoBanco(String uriImagem) {
        LayoutCatalogo novoLayout = new LayoutCatalogo();
        novoLayout.nome_layout = "Tema Importado"; // Nome genérico para agora
        novoLayout.uri_imagem = uriImagem;
        novoLayout.is_selecionado = false;

        db.layoutDao().inserirLayout(novoLayout);
        carregarLayouts();
        Toast.makeText(this, "Fundo adicionado à coleção!", Toast.LENGTH_SHORT).show();
    }
}