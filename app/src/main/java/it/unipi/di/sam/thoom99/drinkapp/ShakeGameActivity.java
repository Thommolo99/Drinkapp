package it.unipi.di.sam.thoom99.drinkapp;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import it.unipi.di.sam.thoom99.drinkapp.databinding.ActivityShakeGameBinding;

public class ShakeGameActivity extends AppCompatActivity implements SensorEventListener {
    ActivityShakeGameBinding binding;
    private final int UPDATE_INTERVAL = 10;
    private final int MAX_LIFE = 10000;
    private int life = MAX_LIFE;
    private long lastLifeUpdate;
    private float totalMotion = 0;
    private long lastMotionUpdate = 0;
    private int result;
    private final Object motionLock = new Object();
    private long elapsedTime;
    private String playerName;
    private int round;
    private int session;
    private int sessionGamesPlayed;
    private Bundle bundle;
    private SensorManager sensorManager;
    private Sensor linearAccelerometer;
    private ProgressBar lifeBar;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShakeGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        bundle = getIntent().getExtras();
        if (bundle != null) {
            round = bundle.getInt("round");
            if (round == 1){
                playerName = bundle.getString("playerName1");
                binding.playerName.setTextColor(ContextCompat.getColor(this, R.color.player1_color));
            }
            else{
                playerName = bundle.getString("playerName2");
                binding.playerName.setTextColor(ContextCompat.getColor(this, R.color.player2_color));
            }
            binding.playerName.setText(playerName);

            session = bundle.getInt("session");
            sessionGamesPlayed = bundle.getInt("sessionGamesPlayed");
        }

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        linearAccelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);


        lifeBar = binding.lifeBar;
        lifeBar.setMax(MAX_LIFE);
        startCountdown("Tocca a "+playerName+" ,\nshakera il più velocemente possibile ",0);
    }

    private void startCountdown(String string,int end) {    //se end==1 -> termina activity dopo countdown
        binding.lifeBar.setVisibility(View.GONE);
        binding.timerText.setVisibility(View.GONE);
        binding.playerName.setVisibility(View.GONE);
        binding.imageView2.setVisibility(View.GONE);
        binding.centralText.setVisibility(View.VISIBLE);
        new CountDownTimer(7000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                binding.centralText.setText(string+"\n"+secondsLeft); // Aggiorna il testo del countdown
            }

            @Override
            public void onFinish() {
                binding.centralText.setVisibility(View.GONE); // Nascondi il centralText al termine del countdown
                if (end==0) startGame(); // Avvia il gioco
                else if (end==1){
                    Intent resultIntent = new Intent();
                    if (sessionGamesPlayed>=MainActivity.nMinigames || (session == 0 && sessionGamesPlayed >= (MainActivity.nMinigames-1))) resultIntent.putExtra("finished", 1);
                    else resultIntent.putExtra("finished", 0);
                    resultIntent.putExtra("playerName1",  bundle.getString("playerName1"));
                    resultIntent.putExtra("playerName2",  bundle.getString("playerName2"));
                    resultIntent.putExtra("round", round);
                    resultIntent.putExtra("result", result);
                    resultIntent.putExtra("session", session);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                }
            }
        }.start();
    }

    private void startGame(){
        binding.lifeBar.setVisibility(View.VISIBLE);
        binding.timerText.setVisibility(View.VISIBLE);
        binding.playerName.setVisibility(View.VISIBLE);
        binding.imageView2.setVisibility(View.VISIBLE);
        new Thread(() -> {
            long startTime = SystemClock.elapsedRealtime();
            lastLifeUpdate = startTime;

            while (life > 0) {
                long elapsedTime = SystemClock.elapsedRealtime() - startTime;
                int toDecrease = (int) (elapsedTime - lastLifeUpdate);
                double lifeChargeDebuffer = (double) elapsedTime / 10000;
                int toIncrease;

                synchronized (motionLock) {
                    toIncrease = (int) ((totalMotion * 100) / (lifeChargeDebuffer + 2));
                    totalMotion = 0;
                }

                //Log.d("ShakeGameActivity", String.format("%d - %d", toIncrease, toDecrease));
                life = Math.min(life - toDecrease + toIncrease, MAX_LIFE);

                this.runOnUiThread(() -> {
                    int elapsedSeconds = (int) (elapsedTime / 1000);
                    lifeBar.setProgress(life);
                    binding.timerText.setText(String.valueOf(elapsedSeconds));
                });

                lastLifeUpdate = elapsedTime;
                SystemClock.sleep(UPDATE_INTERVAL);
            }

            elapsedTime = SystemClock.elapsedRealtime() - startTime;
            result=(int) (elapsedTime / 1000);
            runOnUiThread(() -> startCountdown("Il tuo punteggio è: " + result, 1));

        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (linearAccelerometer != null) {
            sensorManager.registerListener(this, linearAccelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LINEAR_ACCELERATION) {
            long currentTime = System.currentTimeMillis();

            if (lastMotionUpdate != 0) {
                float deltaTime = (currentTime - lastMotionUpdate) / 1000.0f;

                float accelerationMagnitude = (float) Math.sqrt(    //velocità di movimento del dispositivo
                                Math.pow(event.values[0], 2) +
                                Math.pow(event.values[1], 2) +
                                Math.pow(event.values[2], 2)
                );

                synchronized (motionLock) {
                    totalMotion += accelerationMagnitude * deltaTime;
                }
            }
            lastMotionUpdate = currentTime;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
