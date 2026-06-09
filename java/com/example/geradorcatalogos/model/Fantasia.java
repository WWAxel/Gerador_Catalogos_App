package com.example.geradorcatalogos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tabela_fantasias")
public class Fantasia {

    @PrimaryKey(autoGenerate = true)
    public int id_fantasia; // O banco vai gerar 1, 2, 3 automaticamente

    public String nome_produto;
    public String descricao;
    public String tamanho;
    public String uri_imagem; // Aqui vamos salvar o caminho da foto
    public double preco_varejo;
    public double preco_atacado;
    public int quantidade_minima_atacado;
    public String tag_tema;
    public String genero;

    // Dica de Ouro: Para o MVP, deixar as variáveis como "public"
    // poupa você de ter que criar dezenas de "Getters" e "Setters" agora.
}