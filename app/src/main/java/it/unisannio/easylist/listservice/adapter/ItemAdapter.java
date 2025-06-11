package it.unisannio.easylist.listservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.R;

import java.util.ArrayList;
import java.util.List;

//Classe per gestire gli oggetti Item di Room
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    private List<Item> itemList = new ArrayList<>();
    private final OnItemInteractionListener listener;

    //Interfaccia per gestire le azioni dell'utente
    public interface OnItemInteractionListener {
        void onEdit(Item item);
        void onDelete(Item item);
        void onIncreaseQuantity(Item item);
        void onDecreaseQuantity(Item item);
    }

    // Costruttore con parametri
    public ItemAdapter(List<Item> items, OnItemInteractionListener listener) {
        this.itemList = items;
        this.listener = listener;
    }

    // Metodo per impostare la lista di oggetti Item
    public void setItems(List<Item> items) {
        this.itemList = items;
        notifyDataSetChanged();
    }

    // Classe interna per gestire gli oggetti Item
    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView textView, textViewQuantity;
        Button buttonIncrease, buttonDecrease;
        ImageButton buttonEdit, buttonDelete;
        public ItemViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.textViewItem);
            buttonEdit = view.findViewById(R.id.buttonEdit);
            buttonDelete = view.findViewById(R.id.buttonDelete);
            textViewQuantity = view.findViewById(R.id.textViewQuantity);
            buttonIncrease = view.findViewById(R.id.buttonIncrease);
            buttonDecrease = view.findViewById(R.id.buttonDecrease);
        }
    }

    // Metodi della classe base Adapter
    @NonNull
    @Override
    public ItemAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row_guest, parent, false);
        return new ItemViewHolder(v);
    }

    // Metodo per impostare il testo dell'oggetto Item
    @Override
    public void onBindViewHolder(@NonNull ItemAdapter.ItemViewHolder holder, int position) {
        Item item = itemList.get(position);
        holder.textView.setText(item.name);
        holder.textViewQuantity.setText(String.valueOf(item.quantità));

        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.buttonIncrease.setOnClickListener(v -> listener.onIncreaseQuantity(item));
        holder.buttonDecrease.setOnClickListener(v -> listener.onDecreaseQuantity(item));
//        holder.buttonIncrease.setOnClickListener(v -> {
//            item.quantità++;
//            notifyItemChanged(position);
//            listener.onQuantityChanged(item);
//        });
//
//        holder.buttonDecrease.setOnClickListener(v -> {
//            if (item.quantità > 1) {
//                item.quantità--;
//                notifyItemChanged(position);
//                listener.onQuantityChanged(item);
//            }
//        });
    }

    // Metodo per ottenere il numero di oggetti Item
    @Override
    public int getItemCount() {
        return itemList.size();
    }

}

