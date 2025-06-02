package it.unisannio.easylist.listservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.R;

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    private List<Item> itemList = new ArrayList<>();
    private final OnItemInteractionListener listener;

    public interface OnItemInteractionListener {
        void onEdit(Item item);
        void onDelete(Item item);
    }

    public ItemAdapter(List<Item> items, OnItemInteractionListener listener) {
        this.itemList = items;
        this.listener = listener;
    }

    public void setItems(List<Item> items) {
        this.itemList = items;
        notifyDataSetChanged();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        Button buttonEdit, buttonDelete;

        public ItemViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.textViewItem);
            buttonEdit = view.findViewById(R.id.buttonEdit);
            buttonDelete = view.findViewById(R.id.buttonDelete);
        }
    }

    @NonNull
    @Override
    public ItemAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemAdapter.ItemViewHolder holder, int position) {
        Item item = itemList.get(position);
        holder.textView.setText(item.name);

        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(item));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

}

