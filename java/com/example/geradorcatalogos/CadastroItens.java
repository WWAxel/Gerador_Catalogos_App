package com.example.geradorcatalogos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.geradorcatalogos.database.AppDatabase;
import com.example.geradorcatalogos.model.Fantasia;

public class CadastroItens extends AppCompatActivity {

    private EditText editNome, editTamanho, editVarejo, editAtacado, editQtd, editTema;
    private ImageView imgFantasiaPreview;
    private AppDatabase db;
    private int idFantasiaEditada = -1;
    private String uriImagemSelecionada = ""; // Variável para guardar o caminho da foto
    private RadioGroup rgGenero;
    // O "Lançador" que vai abrir a galeria e trazer a foto de volta COM PERMISSÃO PERMANENTE
    private final ActivityResultLauncher<Intent> abridorDeGaleria = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        // Linha mágica que impede o app de crashar depois:
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        uriImagemSelecionada = uri.toString(); // Salva o texto do caminho
                        imgFantasiaPreview.setImageURI(uri); // Mostra a foto no quadrado!
                        imgFantasiaPreview.setColorFilter(null); // Tira o cinza
                        imgFantasiaPreview.setPadding(0, 0, 0, 0); // Estica a imagem
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_itens);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = AppDatabase.getInstance(this);

        // Ligando as variáveis com o XML
        editNome = findViewById(R.id.editNomeFantasia);
        editTamanho = findViewById(R.id.editTamanho);
        editVarejo = findViewById(R.id.editPrecoVarejo);
        editAtacado = findViewById(R.id.editPrecoAtacado);
        editQtd = findViewById(R.id.editQtdAtacado);
        editTema = findViewById(R.id.editTema);
        imgFantasiaPreview = findViewById(R.id.imgFantasiaPreview);
        rgGenero = findViewById(R.id.rgGenero);
        ImageView btnVoltar = findViewById(R.id.btnVoltarCadastro);
        Button btnSalvar = findViewById(R.id.btnSalvarFantasia);
        Button btnExcluir = findViewById(R.id.btnExcluirFantasia);
        CardView cardPickImage = findViewById(R.id.cardPickImage); // O quadrado da foto!

        btnVoltar.setOnClickListener(v -> finish());

        // --- AÇÃO DE CLICAR NO QUADRADO DA FOTO ---
        cardPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT); // Pede permissão permanente
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            abridorDeGaleria.launch(intent);
        });

        // --- VERIFICA SE É EDIÇÃO OU NOVO CADASTRO ---
        idFantasiaEditada = getIntent().getIntExtra("ID_FANTASIA", -1);

        if (idFantasiaEditada != -1) {
            Fantasia fantasiaAtual = db.fantasiaDao().obterFantasiaPorId(idFantasiaEditada);
            if (fantasiaAtual.uri_imagem != null && !fantasiaAtual.uri_imagem.isEmpty()) {
                uriImagemSelecionada = fantasiaAtual.uri_imagem;
                imgFantasiaPreview.setImageURI(Uri.parse(uriImagemSelecionada));

                // ADICIONE ESTAS DUAS LINHAS AQUI TAMBÉM:
                imgFantasiaPreview.setColorFilter(null);
                imgFantasiaPreview.setPadding(0, 0, 0, 0);
            }
            if (fantasiaAtual.genero != null) {
                if (fantasiaAtual.genero.equals("Masculino")) rgGenero.check(R.id.rbMasculino);
                else if (fantasiaAtual.genero.equals("Unissex")) rgGenero.check(R.id.rbUnissex);
                else rgGenero.check(R.id.rbFeminino);
            }
            if (fantasiaAtual != null) {
                editNome.setText(fantasiaAtual.nome_produto);
                editTamanho.setText(fantasiaAtual.tamanho);
                editTema.setText(fantasiaAtual.tag_tema);
                editVarejo.setText(String.valueOf(fantasiaAtual.preco_varejo));
                editAtacado.setText(String.valueOf(fantasiaAtual.preco_atacado));
                editQtd.setText(String.valueOf(fantasiaAtual.quantidade_minima_atacado));

                // Se a fantasia já tinha uma foto salva no banco, mostra ela na tela
                if (fantasiaAtual.uri_imagem != null && !fantasiaAtual.uri_imagem.isEmpty()) {
                    uriImagemSelecionada = fantasiaAtual.uri_imagem;
                    imgFantasiaPreview.setImageURI(Uri.parse(uriImagemSelecionada));

                }

                btnSalvar.setText("Atualizar Fantasia");
                btnExcluir.setVisibility(View.VISIBLE);
            }
        }

        // AÇÃO DO BOTÃO SALVAR / ATUALIZAR
        btnSalvar.setOnClickListener(v -> salvarNoBanco());

        // AÇÃO DO BOTÃO EXCLUIR
        btnExcluir.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(CadastroItens.this)
                    .setTitle("Atenção")
                    .setMessage("Tem certeza que deseja excluir esta fantasia? Essa ação não pode ser desfeita.")
                    .setPositiveButton("Sim, excluir", (dialog, which) -> {
                        Fantasia f = new Fantasia();
                        f.id_fantasia = idFantasiaEditada;
                        db.fantasiaDao().deletarFantasia(f);
                        Toast.makeText(CadastroItens.this, "Fantasia excluída!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Não, cancelar", null)
                    .show();
        });
    }

    private void salvarNoBanco() {
        String nome = editNome.getText().toString();

        if (nome.isEmpty()) {
            Toast.makeText(this, "Preencha ao menos o nome!", Toast.LENGTH_SHORT).show();
            return;
        }

        Fantasia f = new Fantasia();

        if (idFantasiaEditada != -1) {
            f.id_fantasia = idFantasiaEditada;
        }

        f.nome_produto = nome;
        f.tamanho = editTamanho.getText().toString();
        f.tag_tema = editTema.getText().toString();

        // --- SALVA O CAMINHO DA FOTO NO OBJETO ---
        f.uri_imagem = uriImagemSelecionada;
        f.tag_tema = editTema.getText().toString();
        f.uri_imagem = uriImagemSelecionada;

        // SALVA O GÊNERO ESCOLHIDO
        int idGeneroEscolhido = rgGenero.getCheckedRadioButtonId();
        if (idGeneroEscolhido == R.id.rbMasculino) f.genero = "Masculino";
        else if (idGeneroEscolhido == R.id.rbUnissex) f.genero = "Unissex";
        else f.genero = "Feminino";

        try {
            f.preco_varejo = Double.parseDouble(editVarejo.getText().toString());
            f.preco_atacado = Double.parseDouble(editAtacado.getText().toString());
            f.quantidade_minima_atacado = Integer.parseInt(editQtd.getText().toString());
        } catch (Exception e) {
            f.preco_varejo = 0.0;
        }

        if (idFantasiaEditada != -1) {
            db.fantasiaDao().atualizarFantasia(f);
            Toast.makeText(this, "Fantasia atualizada!", Toast.LENGTH_SHORT).show();
        } else {
            db.fantasiaDao().inserirFantasia(f);
            Toast.makeText(this, "Fantasia salva com sucesso!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}