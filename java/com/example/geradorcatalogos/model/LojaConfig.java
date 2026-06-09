package com.example.geradorcatalogos.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tabela_loja_config")
public class LojaConfig {

    @PrimaryKey
    public int id_loja = 1; // Como é só 1 loja, o ID será sempre 1

    public String nome_fantasia;
    public String telefone_whatsapp;
    public String cep;
    public String endereco_completo;
    public String uri_logo; // Para salvar a foto de perfil
}