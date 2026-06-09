package com.example.geradorcatalogos.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.geradorcatalogos.model.LayoutCatalogo;

import java.util.List;

@Dao
public interface LayoutDao {

    @Insert
    void inserirLayout(LayoutCatalogo layout);

    @Delete
    void deletarLayout(LayoutCatalogo layout);
    @Update
    void atualizarLayout(LayoutCatalogo layout);

    @Query("SELECT * FROM tabela_layouts")
    List<LayoutCatalogo> obterTodosLayouts();

    // Este comando mágico desmarca todos os layouts de uma vez só!
    @Query("UPDATE tabela_layouts SET is_selecionado = 0")
    void desmarcarTodos();

    // Este comando atualiza apenas um layout específico para ficar marcado
    @Query("UPDATE tabela_layouts SET is_selecionado = 1 WHERE id_layout = :id")
    void marcarComoSelecionado(int id);

    // O Gerador vai usar isso para saber qual foto desenhar no PDF
    @Query("SELECT * FROM tabela_layouts WHERE is_selecionado = 1 LIMIT 1")
    LayoutCatalogo obterLayoutSelecionado();
}