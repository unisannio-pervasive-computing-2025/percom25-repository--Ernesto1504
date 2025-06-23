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

public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ListViewHolder> {

    private final List<ShoppingList> lists;
    private final OnListClickListener listener;

    public interface OnListClickListener {
        void onListClick(ShoppingList list);
    }

    public ShoppingListAdapter(List<ShoppingList> lists, OnListClickListener listener) {
        this.lists = lists;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping_list, parent, false);
        return new ListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewHolder holder, int position) {
        ShoppingList list = lists.get(position);
        holder.listName.setText(list.getName());
        holder.itemView.setOnClickListener(v -> listener.onListClick(list));
    }

    @Override
    public int getItemCount() {
        return lists.size();
    }

    static class ListViewHolder extends RecyclerView.ViewHolder {
        TextView listName;

        ListViewHolder(@NonNull View itemView) {
            super(itemView);
            listName = itemView.findViewById(R.id.textViewListName);
        }
    }

    public void updateLists(List<ShoppingList> newLists) {
        lists.clear();
        lists.addAll(newLists);
        notifyDataSetChanged();
    }

}
