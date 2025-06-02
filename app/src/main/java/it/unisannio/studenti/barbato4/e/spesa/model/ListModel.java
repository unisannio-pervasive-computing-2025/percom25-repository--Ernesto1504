package it.unisannio.studenti.barbato4.e.spesa.model;

import java.util.ArrayList;
import java.util.List;

public class ListModel {
    public String id;
    public String name;
    public List<Item> items;

    public ListModel() {}

    public ListModel(String id, String name) {
        this.id = id;
        this.name = name;
        this.items = new ArrayList<>();
    }
}
