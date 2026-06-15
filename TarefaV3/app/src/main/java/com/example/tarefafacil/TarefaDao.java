package com.example.tarefafacil;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

// DAO define as operações que o app pode fazer no banco
@Dao
public interface TarefaDao {

    @Insert
    void inserir(Tarefa tarefa);

    @Update
    void atualizar(Tarefa tarefa);

    @Delete
    void excluir(Tarefa tarefa);

    @Query("SELECT * FROM tarefas ORDER BY dataCriacao DESC")
    List<Tarefa> listarTodas();

    @Query("SELECT * FROM tarefas WHERE id = :id LIMIT 1")
    Tarefa buscarPorId(long id);
}
