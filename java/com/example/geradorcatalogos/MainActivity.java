package com.example.geradorcatalogos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.geradorcatalogos.database.AppDatabase;
import com.example.geradorcatalogos.model.LayoutCatalogo;

public class MainActivity extends AppCompatActivity {
    // Lançador que abre a gaveta de arquivos e depois exibe o PDF escolhido
    private final ActivityResultLauncher<Intent> abridorDePdf = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uriPdf = result.getData().getData();
                    if (uriPdf != null) {
                        // Quando o usuário escolhe o PDF, nós abrimos ele no leitor do celular!
                        Intent intentVerPdf = new Intent(Intent.ACTION_VIEW);
                        intentVerPdf.setDataAndType(uriPdf, "application/pdf");
                        intentVerPdf.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        try {
                            startActivity(Intent.createChooser(intentVerPdf, "Visualizar Catálogo com..."));
                        } catch (Exception e) {
                            Toast.makeText(this, "Nenhum leitor de PDF encontrado no celular.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        popularLayoutsNativos();


        // 1. Encontrando os dois cards pelo ID que colocamos no XML
        CardView cardGerarCatalogo = findViewById(R.id.cardGerarCatalogo);
        CardView cardAcessarCatalogos = findViewById(R.id.cardAcessarCatalogos);

        // Substitua 'cardGerarCatalogo' pelo ID do seu botão de Gerar Catálogo no XML
        cardGerarCatalogo.setOnClickListener(v -> {

            // ==========================================
            // TRAVA DE SEGURANÇA 1: DADOS DA LOJA
            // ==========================================
            SharedPreferences prefs = getSharedPreferences("DadosLoja", MODE_PRIVATE);
            String nomeLoja = prefs.getString("nomeDaLoja", "");

            // Se o nome da loja estiver vazio, ele barra o usuário
            if (nomeLoja.trim().isEmpty()) {
                Toast.makeText(this, "Por favor, preencha os dados da loja antes de criar um catálogo!", Toast.LENGTH_LONG).show();
                // Redireciona direto para as configurações
                Intent intent = new Intent(MainActivity.this, ConfigActivity.class);
                startActivity(intent);
                return; // O return encerra a leitura do código aqui! O PDF não será aberto.
            }

            // ==========================================
            // TRAVA DE SEGURANÇA 2: ESTOQUE VAZIO
            // ==========================================
            AppDatabase db = AppDatabase.getInstance(this);
            // Pega a lista do banco para ver se tem algo dentro
            int quantidadeFantasias = db.fantasiaDao().obterTodasFantasias().size();

            // Se o tamanho da lista for zero, barra o usuário
            if (quantidadeFantasias == 0) {
                Toast.makeText(this, "Seu estoque está vazio! Adicione ao menos uma fantasia primeiro.", Toast.LENGTH_LONG).show();
                // Redireciona direto para o estoque
                Intent intent = new Intent(MainActivity.this, EstoqueActivity.class);
                startActivity(intent);
                return; // Encerra a leitura aqui!
            }

            // ==========================================
            // SUCESSO: CAMINHO LIVRE!
            // ==========================================
            // Se o código chegou até esta linha, significa que ele não parou em nenhuma das travas acima.
            Intent intent = new Intent(MainActivity.this, Gerador.class);
            startActivity(intent);
        });

        // Ação ao clicar em "Acessar Catálogos"
        // Substitua 'cardAcessar' pelo ID exato do seu Card ou Botão de Acessar Catálogos no XML da tela inicial
        cardAcessarCatalogos.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/pdf"); // O FILTRO MÁGICO: Só mostra PDFs!
            abridorDePdf.launch(intent);
        });
        LinearLayout btnNavHome = findViewById(R.id.btnNavHome);
        LinearLayout btnNavEstoque = findViewById(R.id.btnNavEstoque);
        LinearLayout btnNavConfig = findViewById(R.id.btnNavConfig);

        // O botão Home não faz nada porque o usuário já está na Home!

        btnNavEstoque.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Navegando para Estoque...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, EstoqueActivity.class);
                startActivity(intent);
            }
        });

        btnNavConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Navegando para Configurações...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, ConfigActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences preferencias = getSharedPreferences("DadosLoja", MODE_PRIVATE);
        String nomeLoja = preferencias.getString("nomeDaLoja", "Usuário");

        // Atualiza o texto da tela
        TextView txtNome = findViewById(R.id.txtNomeLoja);
        txtNome.setText(nomeLoja);

        // --- NOVA LÓGICA DA LOGO ---
        String uriLogo = preferencias.getString("uriLogoLoja", "");

        // ATENÇÃO: Verifique se o ID da imagem na sua activity_main.xml é esse mesmo.
        // Se for outro nome (como imgLogo, ou iconePerfil), mude aqui:
        ImageView imgLogoHome = findViewById(R.id.imgLogoLoja);

        if (!uriLogo.isEmpty()) {
            imgLogoHome.setImageURI(Uri.parse(uriLogo));
        }
    }
    // ==========================================
    // FASE 4: INJEÇÃO DE LAYOUTS NATIVOS
    // ==========================================
    private void popularLayoutsNativos() {
        SharedPreferences prefs = getSharedPreferences("ConfigApp", MODE_PRIVATE);
        boolean layoutsJaAdicionados = prefs.getBoolean("layoutsIniciaisAdicionados", false);

        // Só executa se for a primeiríssima vez que o app abre
        if (!layoutsJaAdicionados) {
            AppDatabase db = AppDatabase.getInstance(this);
            String pacote = getPackageName(); // Pega o endereço do seu app no celular

            // 1. Injetando Festa Junina
            LayoutCatalogo layoutJunina = new LayoutCatalogo();
            layoutJunina.nome_layout = "Festa Junina Infantil";
            layoutJunina.uri_imagem = "android.resource://" + pacote + "/" + R.drawable.layout_festa_junina;
            layoutJunina.is_selecionado = false;
            db.layoutDao().inserirLayout(layoutJunina);

            // 2. Injetando Natal
            LayoutCatalogo layoutNatal = new LayoutCatalogo();
            layoutNatal.nome_layout = "Natal Encantado";
            layoutNatal.uri_imagem = "android.resource://" + pacote + "/" + R.drawable.layout_natal;
            layoutNatal.is_selecionado = false;
            db.layoutDao().inserirLayout(layoutNatal);

            // 3. Injetando Copa do Mundo
            LayoutCatalogo layoutCopa = new LayoutCatalogo();
            layoutCopa.nome_layout = "Copa do Mundo";
            layoutCopa.uri_imagem = "android.resource://" + pacote + "/" + R.drawable.layout_copa;
            layoutCopa.is_selecionado = false;
            db.layoutDao().inserirLayout(layoutCopa);

            // 4. Injetando Halloween
            LayoutCatalogo layoutHalloween = new LayoutCatalogo();
            layoutHalloween.nome_layout = "Halloween Fofo";
            layoutHalloween.uri_imagem = "android.resource://" + pacote + "/" + R.drawable.layout_halloween;
            layoutHalloween.is_selecionado = false;
            db.layoutDao().inserirLayout(layoutHalloween);

            // Grava que o trabalho foi feito para não duplicar na próxima vez
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("layoutsIniciaisAdicionados", true);
            editor.apply();
        }
    }
}