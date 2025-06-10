package it.unisannio.easylist.listservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import it.unisannio.easylist.listservice.model.FirestoreItem;
import it.unisannio.easylist.R;

import java.util.ArrayList;
import java.util.List;

//Classe per gestire gli oggetti Item di firebase
public class FirestoreItemAdapter extends RecyclerView.Adapter<FirestoreItemAdapter.ItemViewHolder> {

    private List<FirestoreItem> itemList = new ArrayList<>();
    private final OnItemInteractionListener listener; //Interfaccia per gestire le azioni dell'utente

    public interface OnItemInteractionListener {
        void onEdit(FirestoreItem item);
        void onDelete(FirestoreItem item);
    }

    // Costruttore con parametri
    public FirestoreItemAdapter(List<FirestoreItem> items, OnItemInteractionListener listener) {
        this.itemList = items;
        this.listener = listener;
    }

    // Metodo per impostare la lista di oggetti Item
    public void setItems(List<FirestoreItem> items) {
        this.itemList = items;
        notifyDataSetChanged();
    }

    // Classe interna per gestire gli oggetti Item
    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ImageButton buttonEdit, buttonDelete;

        public ItemViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.item_text_view);
            buttonEdit = view.findViewById(R.id.modify_button);
            buttonDelete = view.findViewById(R.id.delete_button);
        }
    }

    // Metodi della classe base Adapter
    @NonNull
    @Override
    public FirestoreItemAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(v);
    }

    // Metodo per impostare il testo dell'oggetto Item
    @Override
    public void onBindViewHolder(@NonNull FirestoreItemAdapter.ItemViewHolder holder, int position) {
        FirestoreItem item = itemList.get(position);
        holder.textView.setText(item.name);

        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(item));
    }

    // Metodo per ottenere il numero di oggetti Item
    @Override
    public int getItemCount() {
        return itemList.size();
    }

}
