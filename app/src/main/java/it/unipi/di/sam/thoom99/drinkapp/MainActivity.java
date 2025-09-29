package it.unipi.di.sam.thoom99.drinkapp;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import it.unipi.di.sam.thoom99.drinkapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    public static final String dbName="drinkappDB";
    public static final int nMinigames=2;
    public int punteggioPlayer1=0,punteggioPlayer2=0,nActivityResults;
    DBHelper helper = new DBHelper(this, MainActivity.dbName,null,1);
    private boolean isMusicServiceEnabled=false;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            punteggioPlayer1 = savedInstanceState.getInt("punteggioPlayer1", 0);
            punteggioPlayer2 = savedInstanceState.getInt("punteggioPlayer2", 0);
            nActivityResults = savedInstanceState.getInt("nActivityResults",0);
        }
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_newGame, R.id.navigation_oldGames)
                .build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);
        binding.switchMusicService.setChecked(isMusicServiceEnabled);
        binding.switchMusicService.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isMusicServiceEnabled = isChecked;
            if (isChecked) {
                startMusicService();
            } else {
                stopMusicService();
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (resultCode == RESULT_OK && data != null) {
            nActivityResults++;
            int punteggioParzialePlayer1 = 0;
            int punteggioParzialePlayer2 = 0;

            int round =  data.getIntExtra("round", -1);

            int session = data.getIntExtra("session",-1);
            String playerName1= data.getStringExtra("playerName1");
            String playerName2= data.getStringExtra("playerName2");
            if (round == 0){    //minigioco che non prevede 2 startActivity separati (touchingFaces)
                punteggioParzialePlayer1 = data.getIntExtra("result1", 0);
                punteggioParzialePlayer2 = data.getIntExtra("result2", 0);
            }

            else if (round == 1){  //minigioco che prevede 2 startActivity (shakeGame),risultato del primo
                punteggioParzialePlayer1 = data.getIntExtra("result", 0);

            }
            else if (round == 2){ //minigioco che prevede 2 startActivity (shakeGame)
                punteggioParzialePlayer2 = data.getIntExtra("result", 0);
            }
            punteggioPlayer1 = punteggioParzialePlayer1 + punteggioPlayer1;
            punteggioPlayer2 = punteggioParzialePlayer2 + punteggioPlayer2;


            if (session==0){
                if (round==0 || (nActivityResults==2)){
                    helper.insertNewLine(playerName1,playerName2,punteggioPlayer1,punteggioPlayer2,-1,session,1);
                    nActivityResults=0;
                }
            } else if (session==1 && nActivityResults==3) {
                helper.insertNewLine(playerName1,playerName2,punteggioPlayer1,punteggioPlayer2,-1,session,1);
                nActivityResults=0;
            }
        }
    }

    private void startMusicService() {
        Intent intent = new Intent(this, AppMusicService.class);
        startService(intent);
    }

    private void stopMusicService() {
        Intent intent = new Intent(this, AppMusicService.class);
        stopService(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isMusicServiceEnabled) {
            startMusicService();
        } else {
            stopMusicService();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("isMusicServiceEnabled",isMusicServiceEnabled);
        outState.putInt("punteggioPlayer1", punteggioPlayer1);
        outState.putInt("punteggioPlayer2", punteggioPlayer2);
        outState.putInt("nActivityResults", nActivityResults);
    }

    @Override
    public void onPause() {
        super.onPause();
        Intent intent = new Intent(this, AppMusicService.class);
        stopService(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        binding = null;
    }

}