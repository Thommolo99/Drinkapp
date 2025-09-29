package it.unipi.di.sam.thoom99.drinkapp.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;
import java.util.List;
import android.animation.ObjectAnimator;
import com.google.android.material.snackbar.Snackbar;
import it.unipi.di.sam.thoom99.drinkapp.R;
import it.unipi.di.sam.thoom99.drinkapp.ShakeGameActivity;
import it.unipi.di.sam.thoom99.drinkapp.TouchingFacesActivity;
import it.unipi.di.sam.thoom99.drinkapp.databinding.ItemBinding;

public class RVAdapter extends RecyclerView.Adapter<RVAdapter.MinigameViewHolder> {
    private final List<Minigame> minigames;
    private final Activity activity;
    private final NewGameFragment fragment;
    private int cvSelected = -1;
    private int previusCvSelected = -1;
    float startNameSize = 30f; // 30sp
    float endNameSize = 25f;
    int positionActivityStarted;
    private String playerName1;
    private String playerName2;


    public RVAdapter(Activity activity, NewGameFragment fragment, List<Minigame> minigames) {
        this.activity = activity;
        this.fragment = fragment;
        this.minigames = minigames;
    }

    public static class MinigameViewHolder extends RecyclerView.ViewHolder {
        private final ItemBinding binding;

        MinigameViewHolder(ItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Minigame minigame, boolean isSelected) {
            binding.minigameName.setText(minigame.name);
            binding.minigamePhoto.setImageResource(minigame.photoId);
            binding.minigameDescription.setText(minigame.description);
            binding.minigameDescription.setVisibility(isSelected ? View.VISIBLE : View.GONE);
            binding.actionButton.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        }
    }

    @NonNull
    @Override
    public MinigameViewHolder onCreateViewHolder(@NonNull ViewGroup vg, int i) {
        ItemBinding binding = ItemBinding.inflate(LayoutInflater.from(vg.getContext()), vg, false);
        return new MinigameViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(MinigameViewHolder minigameViewHolder, int position) {
        int[] backgrounds = {R.drawable.minigame_background1, R.drawable.minigame_background2, R.drawable.minigame_background3};
        int backgroundIndex = position % backgrounds.length;
        minigameViewHolder.binding.cv.setBackgroundResource(backgrounds[backgroundIndex]);

        Minigame currentMinigame = minigames.get(position);

        minigameViewHolder.bind(currentMinigame, position == cvSelected);

        changeSelectedCV(minigameViewHolder, position, startNameSize, endNameSize);

        minigameViewHolder.binding.cv.setOnClickListener(v -> {
            previusCvSelected = cvSelected;
            cvSelected = minigameViewHolder.getAdapterPosition();
            if (previusCvSelected != cvSelected) notifyDataSetChanged();
        });

        minigameViewHolder.binding.actionButton.setOnClickListener(v -> {
            playerName1 = fragment.binding.includedView.playername0.getText().toString().trim();
            playerName2 = fragment.binding.includedView.playername1.getText().toString().trim();


            if (playerName1.isEmpty() || playerName2.isEmpty()) {
                Snackbar.make(minigameViewHolder.binding.getRoot(), "Inserisci nomi giocatori", Snackbar.LENGTH_LONG).show();
            } else {

                positionActivityStarted = minigameViewHolder.getAdapterPosition();

                Bundle bundle = new Bundle();
                bundle.putString("playerName1", playerName1);
                bundle.putString("playerName2", playerName2);
                bundle.putInt("session",0);

                if (currentMinigame.activity == ShakeGameActivity.class){
                    Intent intent = new Intent(activity, ShakeGameActivity.class);
                    int round = 1;
                    bundle.putInt("sessionGamesPlayed",0);
                    bundle.putInt("round",round);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);
                    round++;
                    bundle.putInt("round",round);
                    bundle.putInt("sessionGamesPlayed",1);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);
                }
                else if (currentMinigame.activity == TouchingFacesActivity.class){
                    Intent intent = new Intent(activity, TouchingFacesActivity.class);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);
                }
                else if (currentMinigame.activity == null){
                    bundle.putInt("session",1);
                    Intent intent = new Intent(activity, TouchingFacesActivity.class);
                    bundle.putInt("sessionGamesPlayed",0);
                    int round = 0;
                    bundle.putInt("round",round);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);

                    round = 1;
                    intent = new Intent(activity, ShakeGameActivity.class);
                    bundle.putInt("round",round);

                    bundle.putInt("sessionGamesPlayed",1);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);

                    bundle.putInt("sessionGamesPlayed",2);
                    round++;
                    bundle.putInt("round",round);
                    intent.putExtras(bundle);
                    activity.startActivityForResult(intent, positionActivityStarted);
                }
            }
        });
    }

    private void changeSelectedCV(MinigameViewHolder minigameViewHolder, int position, float startNameSize, float endNameSize) {
        if (position == cvSelected) {
            minigameViewHolder.binding.cv.setCardElevation(25f);
            animateTextSize(minigameViewHolder.binding.minigameName, startNameSize, endNameSize);
        } else {
            minigameViewHolder.binding.cv.setCardElevation(4f);
            if (position == previusCvSelected)
                animateTextSize(minigameViewHolder.binding.minigameName, endNameSize, startNameSize);
        }
    }

    private void animateTextSize(TextView textView, float startSize, float endSize) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(textView, "textSize", startSize, endSize);
        animator.setDuration(300);
        animator.start();
    }

    @Override
    public int getItemCount() {
        return minigames.size();
    }

}