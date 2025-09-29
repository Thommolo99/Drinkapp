package it.unipi.di.sam.thoom99.drinkapp;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import androidx.annotation.Nullable;

public class AppMusicService extends Service {
    private MediaPlayer mp;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        new Thread(() -> {
            mp = MediaPlayer.create(this,R.raw.background_music);
            if (mp != null && !mp.isPlaying()) {

                mp.setLooping(true);
                mp.setVolume(0.1f, 0.1f);
                mp.start();
            }
        }).start();
        return START_STICKY; // se servizo terminato da sistema -> riavvia
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mp != null) {
            mp.stop();
            mp.release();
            mp = null;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
