package it.unisannio.easylist.listservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import it.unisannio.easylist.listservice.model.FirestoreItem;
import it.unisannio.easylist.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

//Classe per gestire gli oggetti Item di firebase
public class FirestoreItemAdapter extends RecyclerView.Adapter<FirestoreItemAdapter.ItemViewHolder> {

    private List<FirestoreItem> itemList = new ArrayList<>();
    private final OnItemInteractionListener listener; //Interfaccia per gestire le azioni dell'utente

    private final Map<String, Integer> itemMaxQuantities = new HashMap<>();

    public interface OnItemInteractionListener {
        void onEdit(FirestoreItem item);
        void onDelete(FirestoreItem item);
        void onQuantityChanged(FirestoreItem item);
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

    public List<FirestoreItem> getItems() {
        return itemList;
    }

    // Classe interna per gestire gli oggetti Item
    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView textView, textViewPrice, textViewQuantity;
        Button buttonEdit, buttonDelete, buttonIncrease, buttonDecrease;

        public ItemViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.textViewItem);
            textViewPrice = view.findViewById(R.id.textViewPrice);
            textViewQuantity = view.findViewById(R.id.textViewQuantity);
            buttonEdit = view.findViewById(R.id.buttonEdit);
            buttonDelete = view.findViewById(R.id.buttonDelete);
            buttonIncrease = view.findViewById(R.id.buttonIncrease);
            buttonDecrease = view.findViewById(R.id.buttonDecrease);
        }
    }

    public void setItemMaxQuantities(Map<String, Integer> maxQuantities) {
        this.itemMaxQuantities.clear();
        this.itemMaxQuantities.putAll(maxQuantities);
    }

    // Metodi della classe base Adapter
    @NonNull
    @Override
    public FirestoreItemAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row_user, parent, false);
        return new ItemViewHolder(v);
    }

    // Metodo per impostare il testo dell'oggetto Item
    @Override
    public void onBindViewHolder(@NonNull FirestoreItemAdapter.ItemViewHolder holder, int position) {
        FirestoreItem item = itemList.get(position);
        holder.textView.setText(item.name);
        holder.textViewQuantity.setText(String.valueOf(item.quantity));

        double price = item.price;
        String formattedPrice = String.format("%.2f", price);
        holder.textViewPrice.setText("€" + formattedPrice);

        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(item));

        holder.buttonIncrease.setOnClickListener(v -> {
            String itemKey = item.name.toLowerCase(Locale.ROOT);
            int maxQuantity = itemMaxQuantities.getOrDefault(itemKey, Integer.MAX_VALUE);
            if (item.quantity >= maxQuantity) {
                return;
            }
            item.quantity++;
            notifyItemChanged(position);
            listener.onQuantityChanged(item);
        });

        holder.buttonDecrease.setOnClickListener(v -> {
            if (item.quantity > 1) {
                item.quantity--;
                notifyItemChanged(position);
                listener.onQuantityChanged(item);
            }
        });
    }

    // Metodo per ottenere il numero di oggetti Item
    @Override
    public int getItemCount() {
        return itemList.size();
    }

}
