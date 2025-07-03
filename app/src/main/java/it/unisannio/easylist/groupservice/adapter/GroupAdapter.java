package it.unisannio.easylist.groupservice.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.model.Group;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    //Adapter per gestire la lista dei gruppi
    private final List<Group> groups;
    private final OnGroupClickListener listener;

    // Interfaccia per gestire i click sui gruppi
    public interface OnGroupClickListener {
        void onGroupClick(Group group);
    }

    // Costruttore dell'adapter
    public GroupAdapter(List<Group> groups, OnGroupClickListener listener) {
        this.groups = groups;
        this.listener = listener;
    }

    // Crea una nuova istanza di ViewHolder per ogni gruppo
    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_group, parent, false);
        return new GroupViewHolder(view);
    }

    // Associa i dati del gruppo alla ViewHolder
    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        Group group = groups.get(position);
        holder.groupName.setText(group.getGroupName());
        holder.itemView.setOnClickListener(v -> listener.onGroupClick(group));
    }

    // Restituisce il numero di gruppi nella lista
    @Override
    public int getItemCount() {
        return groups.size();
    }

    // ViewHolder per rappresentare un singolo gruppo
    static class GroupViewHolder extends RecyclerView.ViewHolder {
        TextView groupName;

        GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            groupName = itemView.findViewById(R.id.textViewGroupName);
        }
    }

    public void updateGroups(List<Group> newGroups) {
        this.groups.clear();
        this.groups.addAll(newGroups);
        notifyDataSetChanged();
    }
}
