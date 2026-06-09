package com.example.geradorcatalogos.dao;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;
import com.example.geradorcatalogos.model.Fantasia; // Lembre de importar a sua classe

@Dao
public interface FantasiaDao {

    // Adiciona uma nova fantasia
    @Insert
    void inserirFantasia(Fantasia fantasia);

    // Atualiza uma fantasia que já existe
    @Update
    void atualizarFantasia(Fantasia fantasia);

    // Deleta uma fantasia
    @Delete
    void deletarFantasia(Fantasia fantasia);

    // Puxa todas as fantasias para mostrar na lista do Estoque
    @Query("SELECT * FROM tabela_fantasias")
    List<Fantasia> obterTodasFantasias();

    // MÉTODO NOVO: Busca apenas uma fantasia específica para a tela de Edição
    @Query("SELECT * FROM tabela_fantasias WHERE id_fantasia = :id LIMIT 1")
    Fantasia obterFantasiaPorId(int id);
}
