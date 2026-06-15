package com.example.tarefafacil;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Adapter conecta a lista de tarefas ao RecyclerView
public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder> {

    // Interface para avisar a Activity quando o usuário tocar numa tarefa
    public interface OnTarefaClickListener {
        void onTarefaClick(Tarefa tarefa);
    }

    private List<Tarefa> tarefas = new ArrayList<>();
    private OnTarefaClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public TarefaAdapter(OnTarefaClickListener listener) {
        this.listener = listener;
    }

    // Atualiza a lista e redesenha o RecyclerView
    public void setTarefas(List<Tarefa> novasTarefas) {
        tarefas.clear();
        if (novasTarefas != null) {
            tarefas.addAll(novasTarefas);
        }
        notifyDataSetChanged();
    }

    // Cria a estrutura visual de uma célula a partir do XML
    @NonNull
    @Override
    public TarefaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarefa, parent, false);
        return new TarefaViewHolder(view);
    }

    // Preenche uma célula com os dados da tarefa naquela posição
    @Override
    public void onBindViewHolder(@NonNull TarefaViewHolder holder, int position) {
        Tarefa tarefa = tarefas.get(position);

        holder.textTitulo.setText(tarefa.getTitulo());
        holder.textData.setText(dateFormat.format(new Date(tarefa.getDataCriacao())));
        holder.textStatus.setText(tarefa.isConcluida() ? "Concluída" : "Pendente");

        holder.itemView.setOnClickListener(v -> listener.onTarefaClick(tarefa));
    }

    @Override
    public int getItemCount() {
        return tarefas.size();
    }

    // ViewHolder guarda as referências das views de cada célula
    static class TarefaViewHolder extends RecyclerView.ViewHolder {

        TextView textTitulo;
        TextView textData;
        TextView textStatus;

        public TarefaViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitulo = itemView.findViewById(R.id.textTitulo);
            textData   = itemView.findViewById(R.id.textData);
            textStatus = itemView.findViewById(R.id.textStatus);
        }
    }
}
