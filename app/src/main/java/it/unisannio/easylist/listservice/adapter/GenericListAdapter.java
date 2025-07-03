package it.unisannio.easylist.listservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import it.unisannio.easylist.R;

import java.util.List;

import it.unisannio.easylist.listservice.model.ListEntity;

public class GenericListAdapter extends RecyclerView.Adapter<GenericListAdapter.GenericListViewHolder>{

    // Lista di oggetti ListEntity
    private List<ListEntity> lists;
    private final GenericListAdapter.OnListInteractionListener listener;

    //Interfaccia per gestire le azioni di accesso, modifica e cancellazione di liste
    public interface OnListInteractionListener {
        void onListClick(ListEntity list);
        void onEdit(ListEntity list);
        void onDelete(ListEntity list);
    }

    // Costruttore con parametri
    public GenericListAdapter(List<ListEntity> lists, OnListInteractionListener listener){
        this.lists = lists;
        this.listener = listener;
    }

    public void setLists(List<ListEntity> lists) {
        this.lists = lists;
        notifyDataSetChanged();
    }

    // Metodo per ottenere la lista di oggetti ListEntity
    @NonNull
    @Override
    public GenericListAdapter.GenericListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_row, parent, false);
        return new GenericListViewHolder(view);
    }

    // Metodo per associare i dati agli elementi della vista
    @Override
    public void onBindViewHolder(@NonNull GenericListViewHolder holder, int position) {
        ListEntity list = this.lists.get(position);
        holder.text.setText(list.name);

        holder.itemView.setOnClickListener((View v) -> listener.onListClick(list));
        holder.editButton.setOnClickListener((View v) -> listener.onEdit(list));
        holder.deleteButton.setOnClickListener((View v) -> listener.onDelete(list));
    }

    // Metodo per ottenere il numero di elementi nella lista
    @Override
    public int getItemCount() {
        return lists.size();
    }

    // Classe interna per gestire gli elementi della lista
    public class GenericListViewHolder extends RecyclerView.ViewHolder{
        TextView text;
        ImageButton editButton, deleteButton;

        public GenericListViewHolder(View view){
            super(view);
            text = view.findViewById(R.id.list_text_view);
            editButton = view.findViewById(R.id.modify_button);
            deleteButton = view.findViewById(R.id.delete_button);
        }
    }
}
