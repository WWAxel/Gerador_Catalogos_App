package com.example.geradorcatalogos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tabela_layouts")
public class LayoutCatalogo {

    @PrimaryKey(autoGenerate = true)
    public int id_layout;

    public String nome_layout; // Ex: "Festa Junina 2026"
    public String uri_imagem;  // O caminho da foto no celular
    public boolean is_selecionado; // Marca se este é o layout que está em uso agora
}