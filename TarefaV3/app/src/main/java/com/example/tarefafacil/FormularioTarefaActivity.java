package com.example.tarefafacil;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class FormularioTarefaActivity extends AppCompatActivity {

    private AppDatabase db;
    private Tarefa tarefaAtual; // null = nova tarefa | preenchido = editando

    private TextInputLayout layoutTitulo;
    private TextInputEditText editTitulo;
    private TextInputEditText editDescricao;
    private CheckBox checkConcluida;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        db = AppDatabase.getInstancia(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutTitulo  = findViewById(R.id.layoutTitulo);
        editTitulo    = findViewById(R.id.editTitulo);
        editDescricao = findViewById(R.id.editDescricao);
        checkConcluida = findViewById(R.id.checkConcluida);
        Button btnSalvar = findViewById(R.id.btnSalvar);

        // Se recebeu um ID, significa que o app está editando uma tarefa que já existe
        if (getIntent().hasExtra(MainActivity.EXTRA_TAREFA_ID)) {
            long id = getIntent().getLongExtra(MainActivity.EXTRA_TAREFA_ID, -1);
            tarefaAtual = db.tarefaDao().buscarPorId(id);

            toolbar.setTitle("Editar tarefa");
            editTitulo.setText(tarefaAtual.getTitulo());
            editDescricao.setText(tarefaAtual.getDescricao());
            checkConcluida.setChecked(tarefaAtual.isConcluida());
        } else {
            toolbar.setTitle("Nova tarefa");
        }

        btnSalvar.setOnClickListener(v -> salvarTarefa());
    }

    private void salvarTarefa() {
        String titulo = editTitulo.getText().toString().trim();

        // Valida campo obrigatório
        if (TextUtils.isEmpty(titulo)) {
            layoutTitulo.setError("O título é obrigatório");
            return;
        }
        layoutTitulo.setError(null);

        String descricao = editDescricao.getText().toString().trim();
        boolean concluida = checkConcluida.isChecked();

        if (tarefaAtual == null) {
            // Cria e salva uma nova tarefa
            Tarefa nova = new Tarefa(titulo, descricao, System.currentTimeMillis(), concluida);
            db.tarefaDao().inserir(nova);
            Toast.makeText(this, "Tarefa criada!", Toast.LENGTH_SHORT).show();
        } else {
            // Atualiza a tarefa existente
            tarefaAtual.setTitulo(titulo);
            tarefaAtual.setDescricao(descricao);
            tarefaAtual.setConcluida(concluida);
            db.tarefaDao().atualizar(tarefaAtual);
            Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
        }

        finish(); // Volta para a tela anterior
    }
}
