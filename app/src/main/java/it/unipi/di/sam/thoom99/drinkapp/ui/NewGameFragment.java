package it.unipi.di.sam.thoom99.drinkapp.ui;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import java.util.ArrayList;
import java.util.List;
import it.unipi.di.sam.thoom99.drinkapp.R;
import it.unipi.di.sam.thoom99.drinkapp.ShakeGameActivity;
import it.unipi.di.sam.thoom99.drinkapp.TouchingFacesActivity;
import it.unipi.di.sam.thoom99.drinkapp.databinding.FragmentNewGameBinding;

public class NewGameFragment extends Fragment {
    public FragmentNewGameBinding binding;
    private List<Minigame> minigames;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNewGameBinding.inflate(inflater, container, false);

        initializeData();

        LinearLayoutManager llm = new LinearLayoutManager(getActivity());
        binding.rv.setLayoutManager(llm);

        RVAdapter adapter = new RVAdapter(getActivity(),this,minigames);
        binding.rv.setAdapter(adapter);

        return binding.getRoot();
    }

    private void initializeData(){
        minigames = new ArrayList<>();
        minigames.add(new Minigame("Game Session", R.drawable.minigame_icon1, "1 round di ogni gioco, che beva il peggiore", null));
        minigames.add(new Minigame("Touching Faces", R.drawable.minigame_icon2,"Smettila di toccarmi...", TouchingFacesActivity.class));
        minigames.add(new Minigame("Shake phone", R.drawable.minigame_icon3, "Stasera si sboccia...", ShakeGameActivity.class));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

class Minigame {
    String name;
    int photoId;
    String description;
    Class activity;

    Minigame(String name, int photoId, String description, Class activity) {
        this.name = name;
        this.photoId = photoId;
        this.activity=activity;
        this.description=description;
    }
}



