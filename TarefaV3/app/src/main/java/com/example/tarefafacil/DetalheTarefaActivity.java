package com.example.tarefafacil;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetalheTarefaActivity extends AppCompatActivity {

    private AppDatabase db;
    private Tarefa tarefaAtual;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe);

        db = AppDatabase.getInstancia(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Busca a tarefa no banco usando o ID recebido
        long id = getIntent().getLongExtra(MainActivity.EXTRA_TAREFA_ID, -1);
        tarefaAtual = db.tarefaDao().buscarPorId(id);

        exibirTarefa();

        MaterialButton btnEditar = findViewById(R.id.btnEditar);
        MaterialButton btnExcluir = findViewById(R.id.btnExcluir);

        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, FormularioTarefaActivity.class);
            intent.putExtra(MainActivity.EXTRA_TAREFA_ID, tarefaAtual.getId());
            startActivity(intent);
        });

        btnExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    // onResume atualiza os dados caso o usuário tenha editado a tarefa
    @Override
    protected void onResume() {
        super.onResume();
        tarefaAtual = db.tarefaDao().buscarPorId(tarefaAtual.getId());
        exibirTarefa();
    }

    private void exibirTarefa() {
        TextView textTitulo    = findViewById(R.id.textTituloDetalhe);
        TextView textDescricao = findViewById(R.id.textDescricaoDetalhe);
        TextView textData      = findViewById(R.id.textDataDetalhe);
        TextView textStatus    = findViewById(R.id.textStatusDetalhe);
        TextView textDescricaoVazia = findViewById(R.id.textDescricaoVazia);

        textTitulo.setText(tarefaAtual.getTitulo());
        textData.setText("Criada em: " + dateFormat.format(new Date(tarefaAtual.getDataCriacao())));
        textStatus.setText(tarefaAtual.isConcluida() ? "Concluída" : "Pendente");

        // Mostra a descrição ou a mensagem de "sem descrição"
        if (tarefaAtual.getDescricao() != null && !tarefaAtual.getDescricao().trim().isEmpty()) {
            textDescricao.setText(tarefaAtual.getDescricao());
            textDescricao.setVisibility(View.VISIBLE);
            textDescricaoVazia.setVisibility(View.GONE);
        } else {
            textDescricao.setVisibility(View.GONE);
            textDescricaoVazia.setVisibility(View.VISIBLE);
        }
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir tarefa")
                .setMessage("Tem certeza que deseja excluir \"" + tarefaAtual.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    db.tarefaDao().excluir(tarefaAtual);
                    finish(); // Volta para a lista
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
