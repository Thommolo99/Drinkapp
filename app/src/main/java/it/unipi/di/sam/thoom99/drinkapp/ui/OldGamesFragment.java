package it.unipi.di.sam.thoom99.drinkapp.ui;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import it.unipi.di.sam.thoom99.drinkapp.DBHelper;
import it.unipi.di.sam.thoom99.drinkapp.MainActivity;
import it.unipi.di.sam.thoom99.drinkapp.R;
import it.unipi.di.sam.thoom99.drinkapp.databinding.FragmentOldGamesBinding;

public class OldGamesFragment extends Fragment {
    private FragmentOldGamesBinding binding;
    DBHelper helper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentOldGamesBinding.inflate(inflater, container, false);
        helper= new DBHelper(getActivity(),MainActivity.dbName,null,1);

        new Thread(() -> {
            Cursor cursor = helper.getAll();
            getActivity().runOnUiThread(() -> {
                String[] fromColumns = {
                        "player1Name",
                        "player1Points",
                        "player2Name",
                        "player2Points",
                        "finished"
                };
                int[] toViews = {
                        R.id.player1TextView,
                        R.id.player2TextView,
                        R.id.points1TextView,
                        R.id.points2TextView,
                        R.id.winnerTextView
                };

                SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                        getActivity(),
                        R.layout.listview_item,  // layout per ogni elemento della lista
                        cursor,
                        fromColumns,
                        toViews,
                        0
                );

                adapter.setViewBinder(new SimpleCursorAdapter.ViewBinder() {
                    @SuppressLint("Range")
                    @Override
                    public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
                        int player1Points = cursor.getInt(cursor.getColumnIndex("player1Points"));
                        int player2Points = cursor.getInt(cursor.getColumnIndex("player2Points"));

                        if (view.getId() == R.id.player1TextView) {
                            String player1Info = cursor.getString(cursor.getColumnIndex("player1Name")) ;
                            ((TextView) view).setText(player1Info);
                            return true;
                        } else if (view.getId() == R.id.player2TextView) {
                            String player2Info = cursor.getString(cursor.getColumnIndex("player2Name"));
                            ((TextView) view).setText(player2Info);
                            return true;
                        } else if (view.getId() == R.id.points1TextView) {
                            ((TextView) view).setText(Integer.toString(player1Points));
                            return true;
                        } else if (view.getId() == R.id.points2TextView) {
                            ((TextView) view).setText(Integer.toString(player2Points));
                            return true;
                        } else  if (view.getId() == R.id.winnerTextView) {
                            String winner;
                            if (player1Points > player2Points) {
                                winner = cursor.getString(cursor.getColumnIndex("player2Name"));
                                ((TextView) view).setTextColor(ContextCompat.getColor(getContext(), R.color.player2_color));
                            } else if (player2Points > player1Points) {
                                winner = cursor.getString(cursor.getColumnIndex("player1Name"));
                                ((TextView) view).setTextColor(ContextCompat.getColor(getContext(), R.color.player1_color));
                            } else {
                                winner = "entrambi! :)";
                            }

                            ((TextView) view).setText(winner);
                            return true;
                        }
                        return false;
                    }
                });
                binding.list.setAdapter(adapter);
            });
        }).start();
        return binding.getRoot();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
