package com.example.tarefafacil;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TarefaAdapter.OnTarefaClickListener {

    // Chave usada para passar o ID da tarefa entre telas
    public static final String EXTRA_TAREFA_ID = "extra_tarefa_id";

    private static final int ORDENAR_DATA = 0;
    private static final int ORDENAR_STATUS = 1;

    private AppDatabase db;
    private TarefaAdapter adapter;
    private View layoutVazio;
    private TextView textListaVazia;
    private EditText editBusca;

    private List<Tarefa> todasTarefas = new ArrayList<>();
    private int ordenacao = ORDENAR_DATA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstancia(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        layoutVazio = findViewById(R.id.layoutVazio);
        textListaVazia = findViewById(R.id.textListaVazia);
        editBusca = findViewById(R.id.editBusca);

        RecyclerView recyclerView = findViewById(R.id.recyclerTarefas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TarefaAdapter(this);
        recyclerView.setAdapter(adapter);

        editBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltroEOrdenacao();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        FloatingActionButton fab = findViewById(R.id.fabNovaTarefa);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, FormularioTarefaActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ordenar_data) {
            ordenacao = ORDENAR_DATA;
            aplicarFiltroEOrdenacao();
            return true;
        }
        if (id == R.id.action_ordenar_status) {
            ordenacao = ORDENAR_STATUS;
            aplicarFiltroEOrdenacao();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTarefas();
    }

    private void carregarTarefas() {
        todasTarefas = db.tarefaDao().listarTodas();
        aplicarFiltroEOrdenacao();
    }

    // Filtra pelo texto da busca e aplica a ordenação escolhida
    private void aplicarFiltroEOrdenacao() {
        String busca = editBusca.getText().toString().trim().toLowerCase(Locale.getDefault());

        List<Tarefa> exibidas = new ArrayList<>();
        for (Tarefa tarefa : todasTarefas) {
            if (busca.isEmpty() || tarefa.getTitulo().toLowerCase(Locale.getDefault()).contains(busca)) {
                exibidas.add(tarefa);
            }
        }

        if (ordenacao == ORDENAR_STATUS) {
            Collections.sort(exibidas, compararPorStatus());
        } else {
            Collections.sort(exibidas, compararPorData());
        }

        adapter.setTarefas(exibidas);
        atualizarMensagemVazia(exibidas, busca);
    }

    private Comparator<Tarefa> compararPorData() {
        return (a, b) -> Long.compare(b.getDataCriacao(), a.getDataCriacao());
    }

    // Pendentes primeiro; dentro de cada grupo, mais recentes primeiro
    private Comparator<Tarefa> compararPorStatus() {
        return (a, b) -> {
            if (a.isConcluida() != b.isConcluida()) {
                return a.isConcluida() ? 1 : -1;
            }
            return Long.compare(b.getDataCriacao(), a.getDataCriacao());
        };
    }

    private void atualizarMensagemVazia(List<Tarefa> exibidas, String busca) {
        if (exibidas.isEmpty()) {
            layoutVazio.setVisibility(View.VISIBLE);
            if (!busca.isEmpty() && !todasTarefas.isEmpty()) {
                textListaVazia.setText(R.string.lista_busca_vazia);
            } else {
                textListaVazia.setText(R.string.lista_vazia);
            }
        } else {
            layoutVazio.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTarefaClick(Tarefa tarefa) {
        Intent intent = new Intent(this, DetalheTarefaActivity.class);
        intent.putExtra(EXTRA_TAREFA_ID, tarefa.getId());
        startActivity(intent);
    }
}
