package com.example.tarefafacil;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// @Database registra quais tabelas existem e qual é a versão do banco
@Database(entities = {Tarefa.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instancia;

    public abstract TarefaDao tarefaDao();

    // pedaço que faz com que que o app use sempre o mesmo banco caso não seja a primeira vez
    // do app sendo ligado
    public static AppDatabase getInstancia(Context context) {
        if (instancia == null) {
            instancia = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "tarefas_db"
            ).allowMainThreadQueries().build();
        }
        return instancia;
    }
}
