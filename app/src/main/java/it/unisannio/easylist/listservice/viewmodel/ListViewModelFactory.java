package it.unisannio.easylist.listservice.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

//Classe per gestire gli oggetti Item
public class ListViewModelFactory implements ViewModelProvider.Factory {
    private final Application application; //Classe per gestire gli oggetti Item

    //Costruttore
    public ListViewModelFactory(Application application) {
        this.application = application;
    }

    //Metodo per creare il ViewModel
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ListViewModel.class)) {
            return (T) new ListViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
