package it.unisannio.easylist.groupservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.model.ShoppingList;

public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ShoppingListViewHolder> {
    //Adapter per gestire la lista delle liste della spesa nel gruppo
    private final List<ShoppingList> shoppingLists;
    private final OnItemClickListener listener;

    // Interfaccia per gestire i click sugli elementi della lista
    public interface OnItemClickListener {
        void onItemClick(ShoppingList list);
    }

    // Costruttore dell'adapter
    public ShoppingListAdapter(List<ShoppingList> shoppingLists, OnItemClickListener listener) {
        this.shoppingLists = shoppingLists;
        this.listener = listener;
    }

    // Crea una nuova istanza di ViewHolder per ogni lista della spesa
    @NonNull
    @Override
    public ShoppingListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shopping_list, parent, false);
        return new ShoppingListViewHolder(view);
    }

    // Associa i dati della lista della spesa alla ViewHolder
    @Override
    public void onBindViewHolder(@NonNull ShoppingListViewHolder holder, int position) {
        ShoppingList list = shoppingLists.get(position);
        holder.bind(list, listener);
    }

    // Restituisce il numero di liste della spesa nella lista
    @Override
    public int getItemCount() {
        return shoppingLists.size();
    }

    // ViewHolder per rappresentare una singola lista della spesa
    static class ShoppingListViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;

        public ShoppingListViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewListName);
        }

        public void bind(ShoppingList list, OnItemClickListener listener) {
            textViewName.setText(list.getName());
            itemView.setOnClickListener(v -> listener.onItemClick(list));
        }
    }
}
