package com.example.geradorcatalogos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geradorcatalogos.adapter.SelecaoAdapter;
import com.example.geradorcatalogos.database.AppDatabase;
import com.example.geradorcatalogos.model.Fantasia;
import com.example.geradorcatalogos.model.LayoutCatalogo;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class Gerador extends AppCompatActivity {

    private SelecaoAdapter adapter;
    private RadioGroup rgGrade;
    private CheckBox cbVarejo, cbAtacado;

    // O Lançador de Salvar Arquivo
    private final ActivityResultLauncher<Intent> abridorDeSalvarArquivo = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uriDoArquivo = result.getData().getData();
                    if (uriDoArquivo != null) {
                        gerarEEscreverPdf(uriDoArquivo);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gerador);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        // 1. Ligando o XML com o Java

        Button btnGerar = findViewById(R.id.btnGerarPdf);
        rgGrade = findViewById(R.id.rgGradeGerador);
        cbVarejo = findViewById(R.id.cbVarejoGerador);
        cbAtacado = findViewById(R.id.cbAtacadoGerador);
        RecyclerView recyclerSelecao = findViewById(R.id.recyclerSelecao);

        // 2. Configurando a Lista de Seleção
        adapter = new SelecaoAdapter();
        recyclerSelecao.setLayoutManager(new LinearLayoutManager(this));
        recyclerSelecao.setAdapter(adapter);

        // Carrega os dados do banco para a lista na tela
        AppDatabase db = AppDatabase.getInstance(this);
        List<Fantasia> listaDoBanco = db.fantasiaDao().obterTodasFantasias();
        adapter.setFantasias(listaDoBanco);


        btnGerar.setOnClickListener(v -> {
            // Verifica se o usuário selecionou pelo menos uma fantasia
            if (adapter.getFantasiasSelecionadas().isEmpty()) {
                Toast.makeText(this, "Selecione ao menos uma fantasia para o catálogo!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verifica se o usuário escolheu pelo menos um preço para mostrar
            if (!cbVarejo.isChecked() && !cbAtacado.isChecked()) {
                Toast.makeText(this, "Selecione ao menos um tipo de preço para exibir!", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_TITLE, "Catalogo_Loja.pdf");
            abridorDeSalvarArquivo.launch(intent);
        });
    }

    private void gerarEEscreverPdf(Uri uriDestino) {
        List<Fantasia> listaParaImprimir = adapter.getFantasiasSelecionadas();

        // Mantemos a checagem do ID antigo (rbGrade4), mas agora ele significa 3 colunas
        int colunas = (rgGrade.getCheckedRadioButtonId() == R.id.rbGrade4) ? 3 : 2;
        boolean mostrarVarejo = cbVarejo.isChecked();
        boolean mostrarAtacado = cbAtacado.isChecked();

        // PUXANDO DADOS DA LOJA
        SharedPreferences prefsLoja = getSharedPreferences("DadosLoja", MODE_PRIVATE);
        String nomeLoja = prefsLoja.getString("nomeDaLoja", "Meu Catálogo");
        String telefone = prefsLoja.getString("telefoneLoja", "");
        String rua = prefsLoja.getString("ruaLoja", "");
        String bairro = prefsLoja.getString("bairroLoja", "");
        String cidade = prefsLoja.getString("cidadeLoja", "");

        String enderecoCompleto = "";
        if (!rua.isEmpty()) enderecoCompleto += rua;
        if (!bairro.isEmpty()) enderecoCompleto += " - " + bairro;
        if (!cidade.isEmpty()) enderecoCompleto += " | " + cidade;

        PdfDocument documento = new PdfDocument();
        PdfDocument.PageInfo infoPagina = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page pagina = documento.startPage(infoPagina);
        Canvas canvas = pagina.getCanvas();
        Paint pincel = new Paint();

        AppDatabase db = AppDatabase.getInstance(this);
        LayoutCatalogo layoutAtivo = db.layoutDao().obterLayoutSelecionado();

        // 1. DESENHA O FUNDO DA PÁGINA 1
        desenharFundoDaPagina(canvas, layoutAtivo);

        // 2. CABEÇALHO
        pincel.setColor(android.graphics.Color.parseColor("#333333"));
        pincel.setTextSize(26f);
        pincel.setFakeBoldText(true);
        canvas.drawText(nomeLoja + " - Catálogo", 50, 70, pincel);

        // ========================================================
        // 3. A MATEMÁTICA DEFINITIVA DA GRADE (COM AUTO-CENTRALIZAÇÃO)
        // ========================================================
        int larguraItem;
        if (colunas == 3) {
            larguraItem = 135; // Tamanho perfeito: cabe 3 por linha, rendendo 6 itens por página
        } else {
            larguraItem = 150; // Tamanho perfeito: cabe 2 por linha, rendendo 4 itens por página (sem ficar gigante)
        }

        int espacoEntreItens = 20;
        int alturaItem = larguraItem + 85; // Espaço para a foto + textos

        // A Mágica: Descobre o tamanho total da fileira e centraliza no meio do A4
        int larguraTotalDaLinha = (larguraItem * colunas) + (espacoEntreItens * (colunas - 1));
        int margemLateral = (595 - larguraTotalDaLinha) / 2;

        int posX = margemLateral;
        int posY = 180; // Foge do teto (bandeirinhas/teias)
        int limiteFimDaPagina = 690; // Foge do chão (abóboras/presentes)

        int itensNaLinha = 0;
        Paint pincelTexto = new Paint();

        for (Fantasia f : listaParaImprimir) {

            // VERIFICAÇÃO DE PÁGINA NOVA
            if (posY + alturaItem > limiteFimDaPagina) {
                desenharRodape(canvas, telefone, enderecoCompleto);
                documento.finishPage(pagina);

                pagina = documento.startPage(infoPagina);
                canvas = pagina.getCanvas();

                // Pinta o fundo da Página Nova
                desenharFundoDaPagina(canvas, layoutAtivo);

                posY = 190; // Início Y da página nova
            }

            // FOTO
            android.graphics.Bitmap imgBitmap = carregarBitmapSeguro(f.uri_imagem, larguraItem);
            if (imgBitmap != null) {
                canvas.drawBitmap(imgBitmap, posX, posY, null);
            } else {
                pincel.setColor(android.graphics.Color.parseColor("#E0E0E0"));
                canvas.drawRect(posX, posY, posX + larguraItem, posY + larguraItem, pincel);
            }

            // CAIXINHA BRANCA PARA OS TEXTOS
            Paint pincelFundoTexto = new Paint();
            pincelFundoTexto.setColor(android.graphics.Color.WHITE);
            pincelFundoTexto.setAlpha(230); // Fundo bem branquinho
            canvas.drawRect(posX, posY + larguraItem + 2, posX + larguraItem, posY + alturaItem, pincelFundoTexto);

            // Textos centralizados
            float centroX = posX + (larguraItem / 2f);
            pincelTexto.setTextAlign(Paint.Align.CENTER);

            // Nome
            pincelTexto.setColor(android.graphics.Color.BLACK);
            pincelTexto.setTextSize(15f);
            pincelTexto.setFakeBoldText(true);
            String nomeExibicao = f.nome_produto;
            // Previne nomes muito longos de quebrarem o layout
            if (nomeExibicao.length() > 18) nomeExibicao = nomeExibicao.substring(0, 16) + "...";
            canvas.drawText(nomeExibicao, centroX, posY + larguraItem + 25, pincelTexto);

            // Preços
            pincelTexto.setTextSize(13f);
            pincelTexto.setFakeBoldText(false);
            int posTextoY = posY + larguraItem + 45;

            if (mostrarVarejo) {
                pincelTexto.setColor(android.graphics.Color.DKGRAY);
                canvas.drawText(String.format("Varejo: R$ %.2f", f.preco_varejo), centroX, posTextoY, pincelTexto);
                posTextoY += 18;
            }
            if (mostrarAtacado) {
                pincelTexto.setColor(android.graphics.Color.parseColor("#388E3C"));
                canvas.drawText(String.format("Atacado: R$ %.2f", f.preco_atacado), centroX, posTextoY, pincelTexto);
            }

            pincelTexto.setTextAlign(Paint.Align.LEFT);

            // Lógica do próximo item
            itensNaLinha++;
            if (itensNaLinha >= colunas) {
                itensNaLinha = 0;
                posX = margemLateral;
                posY += alturaItem + espacoEntreItens;
            } else {
                posX += larguraItem + espacoEntreItens;
            }
        }

        desenharRodape(canvas, telefone, enderecoCompleto);

        // SALVAR ARQUIVO
        documento.finishPage(pagina);
        try {
            java.io.OutputStream saida = getContentResolver().openOutputStream(uriDestino);
            documento.writeTo(saida);
            documento.close();
            if (saida != null) saida.close();

            android.widget.Toast.makeText(this, "Catálogo Gerado com Sucesso!", android.widget.Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception e) {
            e.printStackTrace();
            android.widget.Toast.makeText(this, "Erro: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
        }
    }
    // Função auxiliar que pinta o fundo em todas as páginas novas
    private void desenharFundoDaPagina(Canvas canvas, LayoutCatalogo layoutAtivo) {
        boolean desenhouFundoPersonalizado = false;
        if (layoutAtivo != null && layoutAtivo.uri_imagem != null) {
            try {
                java.io.InputStream input = getContentResolver().openInputStream(android.net.Uri.parse(layoutAtivo.uri_imagem));
                android.graphics.Bitmap bitmapFundo = android.graphics.BitmapFactory.decodeStream(input);
                if (input != null) input.close();
                if (bitmapFundo != null) {
                    android.graphics.Bitmap fundoEsticado = android.graphics.Bitmap.createScaledBitmap(bitmapFundo, 595, 842, true);
                    canvas.drawBitmap(fundoEsticado, 0, 0, null);
                    desenhouFundoPersonalizado = true;
                }
            } catch (Exception e) {
                desenhouFundoPersonalizado = false;
            }
        }

        // Se der erro ou não tiver arte, pinta o padrão
        if (!desenhouFundoPersonalizado) {
            android.graphics.drawable.Drawable fundoPadrao = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.bg_catalogo_padrao);
            if (fundoPadrao != null) {
                fundoPadrao.setBounds(0, 0, 595, 842);
                fundoPadrao.draw(canvas);
            }
        }
    }
    // Mini função auxiliar para não repetir o código do rodapé
    private void desenharRodape(Canvas canvas, String telefone, String endereco) {
        Paint pincel = new Paint();
        pincel.setTextAlign(Paint.Align.CENTER);
        pincel.setColor(android.graphics.Color.DKGRAY);
        pincel.setTextSize(12f);

        if (!telefone.isEmpty()) {
            canvas.drawText("WhatsApp: " + telefone, 595 / 2f, 800, pincel);
        }
        if (!endereco.isEmpty()) {
            canvas.drawText(endereco, 595 / 2f, 815, pincel);
        }
    }

    private Bitmap carregarBitmapSeguro(String uriString, int tamanhoBox) {
        try {
            if (uriString == null || uriString.isEmpty()) return null;
            Uri uri = Uri.parse(uriString);
            InputStream input = getContentResolver().openInputStream(uri);
            Bitmap bitmapOriginal = BitmapFactory.decodeStream(input);
            if (input != null) input.close();

            if (bitmapOriginal == null) return null;

            // 1. Pega o tamanho original da foto
            int larguraOrig = bitmapOriginal.getWidth();
            int alturaOrig = bitmapOriginal.getHeight();

            // 2. Calcula a proporção para não achatar (descobre qual lado precisa crescer mais)
            float escala = Math.max((float) tamanhoBox / larguraOrig, (float) tamanhoBox / alturaOrig);

            float larguraRedimensionada = escala * larguraOrig;
            float alturaRedimensionada = escala * alturaOrig;

            // 3. Redimensiona a foto mantendo a proporção correta
            Bitmap bitmapProporcional = Bitmap.createScaledBitmap(bitmapOriginal, Math.round(larguraRedimensionada), Math.round(alturaRedimensionada), true);

            // 4. Calcula onde fica o "centro" para cortar as sobras
            int eixoX = Math.max(0, bitmapProporcional.getWidth() - tamanhoBox) / 2;
            int eixoY = Math.max(0, bitmapProporcional.getHeight() - tamanhoBox) / 2;

            // 5. Retorna o quadrado perfeito recortado no centro!
            return Bitmap.createBitmap(bitmapProporcional, eixoX, eixoY, tamanhoBox, tamanhoBox);

        } catch (Exception e) {
            return null;
        }
    }
}