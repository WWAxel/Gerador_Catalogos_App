package com.example.geradorcatalogos.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.geradorcatalogos.dao.FantasiaDao;
import com.example.geradorcatalogos.dao.LayoutDao; // Importante!
import com.example.geradorcatalogos.model.Fantasia;
import com.example.geradorcatalogos.model.LayoutCatalogo; // Importante!

// MUDANÇAS AQUI: Adicionamos o LayoutCatalogo.class e mudamos a versão para 3!
@Database(entities = {Fantasia.class, LayoutCatalogo.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract FantasiaDao fantasiaDao();
    public abstract LayoutDao layoutDao(); // Ligando o novo DAO

    private static AppDatabase INSTANCE;

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "banco_abb_festas")
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration() // Vai recriar o banco com a tabela nova
                    .build();
        }
        return INSTANCE;
    }
}