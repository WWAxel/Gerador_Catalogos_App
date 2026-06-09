package com.example.geradorcatalogos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConfigActivity extends AppCompatActivity {

    private ImageView imgConfigLogo;
    private EditText editNomeLoja, editTelefone, editCep, editRua, editBairro, editCidade;
    private String uriLogoAtual = "";

    // Lançador para pegar a foto da Logo na Galeria
    private final ActivityResultLauncher<Intent> abridorGaleriaLogo = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        uriLogoAtual = uri.toString();
                        imgConfigLogo.setImageURI(uri);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        // 1. Ligando o XML ao Java
        imgConfigLogo = findViewById(R.id.imgConfigLogo);
        editNomeLoja = findViewById(R.id.editNomeLoja);
        editTelefone = findViewById(R.id.editTelefone);
        editCep = findViewById(R.id.editCep);
        editRua = findViewById(R.id.editRua);
        editBairro = findViewById(R.id.editBairro);
        editCidade = findViewById(R.id.editCidade);

        Button btnBuscarCep = findViewById(R.id.btnBuscarCep);
        Button btnSalvarConfig = findViewById(R.id.btnSalvarConfig);

        LinearLayout btnNavHome = findViewById(R.id.btnNavHome);
        LinearLayout btnNavEstoque = findViewById(R.id.btnNavEstoque);

        // 2. Carregar dados salvos anteriormente
        carregarDadosSalvos();

        // 3. Ações dos Botões da Tela
        imgConfigLogo.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            abridorGaleriaLogo.launch(intent);
        });

        btnSalvarConfig.setOnClickListener(v -> salvarDados());

        btnBuscarCep.setOnClickListener(v -> buscarCepViaApi());

        // 4. Navegação Inferior
        btnNavHome.setOnClickListener(v -> {
            Intent intent = new Intent(ConfigActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnNavEstoque.setOnClickListener(v -> {
            Intent intent = new Intent(ConfigActivity.this, EstoqueActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void carregarDadosSalvos() {
        SharedPreferences prefs = getSharedPreferences("DadosLoja", MODE_PRIVATE);

        editNomeLoja.setText(prefs.getString("nomeDaLoja", ""));
        editTelefone.setText(prefs.getString("telefoneLoja", ""));
        editCep.setText(prefs.getString("cepLoja", ""));
        editRua.setText(prefs.getString("ruaLoja", ""));
        editBairro.setText(prefs.getString("bairroLoja", ""));
        editCidade.setText(prefs.getString("cidadeLoja", ""));

        uriLogoAtual = prefs.getString("uriLogo", "");
        if (!uriLogoAtual.isEmpty()) {
            try {
                imgConfigLogo.setImageURI(Uri.parse(uriLogoAtual));
            } catch (Exception e) {
                imgConfigLogo.setImageResource(R.drawable.ic_estoque);
            }
        }
    }

    private void salvarDados() {
        SharedPreferences prefs = getSharedPreferences("DadosLoja", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("nomeDaLoja", editNomeLoja.getText().toString().trim());
        editor.putString("telefoneLoja", editTelefone.getText().toString().trim());
        editor.putString("cepLoja", editCep.getText().toString().trim());
        editor.putString("ruaLoja", editRua.getText().toString().trim());
        editor.putString("bairroLoja", editBairro.getText().toString().trim());
        editor.putString("cidadeLoja", editCidade.getText().toString().trim());
        editor.putString("uriLogo", uriLogoAtual);

        editor.apply();
        Toast.makeText(this, "Configurações salvas com sucesso!", Toast.LENGTH_SHORT).show();
    }

    // ========================================================
    // INTEGRAÇÃO DE API RESTful (VIACEP)
    // ========================================================
    private void buscarCepViaApi() {
        String cep = editCep.getText().toString().trim();

        // Validação básica
        if (cep.length() != 8) {
            Toast.makeText(this, "Digite um CEP válido com 8 números", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Buscando endereço...", Toast.LENGTH_SHORT).show();

        // Cria uma thread em segundo plano (Regra do Android para redes)
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                // 1. Prepara a URL da API
                URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/");
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");
                conexao.setConnectTimeout(5000);

                // 2. Lê a resposta (JSON)
                BufferedReader leitor = new BufferedReader(new InputStreamReader(conexao.getInputStream()));
                StringBuilder resposta = new StringBuilder();
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    resposta.append(linha);
                }
                leitor.close();

                // 3. Converte o texto em um Objeto JSON do Android
                JSONObject jsonRetorno = new JSONObject(resposta.toString());

                // 4. Volta para a Tela Principal (Main Thread) para preencher os campos
                handler.post(() -> {
                    try {
                        if (jsonRetorno.has("erro")) {
                            Toast.makeText(ConfigActivity.this, "CEP não encontrado!", Toast.LENGTH_SHORT).show();
                        } else {
                            // Extrai os dados do JSON e preenche os EditTexts
                            editRua.setText(jsonRetorno.getString("logradouro"));
                            editBairro.setText(jsonRetorno.getString("bairro"));
                            editCidade.setText(jsonRetorno.getString("localidade") + " - " + jsonRetorno.getString("uf"));
                            Toast.makeText(ConfigActivity.this, "Endereço preenchido!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (Exception e) {
                // Se der erro (ex: sem internet)
                handler.post(() -> Toast.makeText(ConfigActivity.this, "Erro de conexão com a API", Toast.LENGTH_SHORT).show());
            }
        });
    }
}