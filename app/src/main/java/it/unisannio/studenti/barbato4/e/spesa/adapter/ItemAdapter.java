package it.unisannio.studenti.barbato4.e.spesa.adapter;

import android.view.*;
import android.widget.TextView; //servono per gestire e creare le view grafiche
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView; //libreria per gestire le liste
import it.unisannio.studenti.barbato4.e.spesa.R;
import it.unisannio.studenti.barbato4.e.spesa.model.Item; //rappresenta ogni elemento della lista

import java.util.ArrayList;

//Adapter per la visualizzazione della lista
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    private ArrayList<Item> items; //lista di oggetti Item

    //costruttore della classe
    public ItemAdapter(ArrayList<Item> items) {
        this.items = items;
    }

    //classe interna per gestire le view
    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView title;

        //costruttore della classe ItemViewHolder, inizializza il campo title associandolo alla view item_title
        public ItemViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.item_title);
        }
    }

    //Crea le view per ogni elemento della lista
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(v);
    }

    //associa i dati alle view
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.title.setText(items.get(position).getTitle());
    }

    //restituisce il numero di elementi nella lista
    @Override
    public int getItemCount() {
        return items.size();
    }
}