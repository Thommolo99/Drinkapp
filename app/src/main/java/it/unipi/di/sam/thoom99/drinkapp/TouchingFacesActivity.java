package it.unipi.di.sam.thoom99.drinkapp;

import java.util.Random;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import it.unipi.di.sam.thoom99.drinkapp.databinding.ActivityTouchingFacesBinding;

public class TouchingFacesActivity extends AppCompatActivity {
    private final int nViews = 3;
    private static final int REQUEST_PHOTO1 = 1, REQUEST_PHOTO2 = 2, REQUEST_CAMERA_PERMISSION = 100;
    private ActivityTouchingFacesBinding binding;
    private int currentRequestCode;
    int screenWidth, screenHeight;
    float playerTextViewHeight, playerTextViewWidth, imageViewHeight, imageViewWidth;
    boolean ready;
    private ImageView[][] playerImageView = new ImageView[2][nViews];
    private float[][][] playerViewNewCoordinates = new float[2][nViews][2];
    private MediaPlayer [][] mp =  new MediaPlayer[2][nViews];;
    private float player0NewPosition, player1NewPosition;
    private int player0points = 0, player1points = 0, animationStartDuration = 100, animationVisibilityDuration = 800, animationEndDuration = 100;
    private String player0Name, player1Name;
    private int round;
    private int session;
    private int sessionGamesPlayed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTouchingFacesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            player0Name = bundle.getString("playerName1");;
            player1Name = bundle.getString("playerName2");
            session = bundle.getInt("session");
            sessionGamesPlayed = bundle.getInt("sessionGamesPlayed");
            round = bundle.getInt("round");
        }

        playerImageView[0][0] = binding.imageView0;
        playerImageView[0][1] = binding.imageView01;
        playerImageView[0][2] = binding.imageView02;
        playerImageView[1][0] = binding.imageView1;
        playerImageView[1][1] = binding.imageView11;
        playerImageView[1][2] = binding.imageView12;

        binding.player0.setText(player0Name);
        binding.player1.setText(player1Name);
        ready = true;

        binding.next.setOnClickListener(v -> {
            Intent resultIntent = new Intent();
            if (sessionGamesPlayed>=MainActivity.nMinigames || (session == 0 && sessionGamesPlayed >= (MainActivity.nMinigames-2))) resultIntent.putExtra("finished", 1);
            else resultIntent.putExtra("finished", 0);
            resultIntent.putExtra("playerName1",  player0Name);
            resultIntent.putExtra("playerName2",  player1Name);
            resultIntent.putExtra("round", round);
            resultIntent.putExtra("result1", player0points);
            resultIntent.putExtra("result2", player1points);
            resultIntent.putExtra("session", session);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        playerImageView[0][0].setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera(REQUEST_PHOTO1);
            } else {
                Log.e("Permesso", "Permesso per usare la camera negato");
                requestCameraPermission();
            }
        });

        playerImageView[1][0].setOnClickListener(v -> {
            currentRequestCode = REQUEST_PHOTO2;
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera(REQUEST_PHOTO2);
            } else {
                Log.e("Permesso", "Permesso per usare la camera negato");
                requestCameraPermission();
            }
        });

        mp[0][0]= MediaPlayer.create(this,R.raw.sound1);
        mp[0][1]= MediaPlayer.create(this,R.raw.sound1);
        mp[0][2]= MediaPlayer.create(this,R.raw.sound1);
        mp[1][0]= MediaPlayer.create(this,R.raw.sound2);
        mp[1][1]= MediaPlayer.create(this,R.raw.sound2);
        mp[1][2]= MediaPlayer.create(this,R.raw.sound2);
    }

    private void animateImageView(final ImageView imageView, float targetX, float targetY) {
        if (imageView.getVisibility() == View.INVISIBLE) imageView.setVisibility(View.VISIBLE);
        imageView.setX(targetX);
        imageView.setY(targetY);

        imageView.setScaleX(0f);
        imageView.setScaleY(0f);
        imageView.setAlpha(0f);

        imageView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(animationStartDuration)
                .withEndAction(() -> imageView.postDelayed(() -> imageView.animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(animationEndDuration)
                        .start(), animationVisibilityDuration))
                .start();
    }

    private void requestCameraPermission() {
        requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
    }

    private void startingGameAnimation() {
        screenWidth = binding.getRoot().getWidth();
        screenHeight = binding.getRoot().getHeight();
        playerTextViewHeight = binding.player1.getHeight();
        playerTextViewWidth = binding.player1.getWidth();
        float k = (screenHeight - playerTextViewHeight) * 0.81f;
        player1NewPosition = screenHeight - playerTextViewHeight - k;
        player0NewPosition = -screenHeight + playerTextViewHeight + k;
        imageViewHeight = Math.max(binding.imageView0.getHeight(), binding.imageView1.getHeight());
        imageViewWidth = Math.max(binding.imageView0.getWidth(), binding.imageView1.getWidth());

        binding.player1.animate()
                .translationY(player1NewPosition)
                .setDuration(1000)
                .start();

        binding.player0.animate()
                .translationY(player0NewPosition)
                .setDuration(1000)
                .start();

        playerImageView[0][0].animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(500)
                .withEndAction(() -> playerImageView[0][0].animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(300)
                        .start())
                .start();

        playerImageView[1][0].animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(500)
                .withEndAction(() -> playerImageView[1][0].animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(300)
                        .start())
                .start();

        new android.os.CountDownTimer(8000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                String text = "Tocca il tuo volto!   " + (millisUntilFinished / 1000);
                binding.centralText.setText(text);
            }

            public void onFinish() {
                binding.centralText.setText("GO!");
                binding.centralText.animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(500)
                        .withEndAction(() -> {
                            for (int k = 0; k < 2; k++) {
                                for (int i = 0; i < nViews; i++) {
                                    playerImageView[k][i].setClickable(true);
                                    if (k == 0) {
                                        int finalK = k;
                                        int finalI = i;
                                        playerImageView[k][i].setOnClickListener(v -> {
                                            v.setVisibility(View.INVISIBLE);
                                            player0points++;
                                            binding.player0.setText(player0Name + " " + player0points);
                                            playRaw(finalI, finalK);
                                        });
                                    } else {
                                        int finalK = k;
                                        int finalI = i;
                                        playerImageView[k][i].setOnClickListener(v -> {
                                            v.setVisibility(View.INVISIBLE);
                                            player1points++;
                                            binding.player1.setText(player1Name + " " + player1points);
                                            playRaw(finalI, finalK);
                                        });
                                    }
                                }
                            }
                            startRepeatingAnimations();
                        })
                        .start();
            }
        }.start();
    }

    private void startRepeatingAnimations() {
        final int[] count = {0};
        final int[] nImageView = {1};
        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (count[0] < 55) {
                    for (int k = 0; k < 2; k++) {
                        for (int i = 0; i < nImageView[0]; i++) {
                            float[] coordinates = getValidCoordinates(k, i);
                            animateImageView(playerImageView[k][i], coordinates[0], coordinates[1]);
                        }
                    }
                    count[0]++;
                    switch (count[0]) {
                        case 10:
                        case 20:
                        case 35:
                        case 55:
                            animationVisibilityDuration -= 75;
                            break;
                        case 25:
                        case 40:
                            nImageView[0]++;
                            break;
                    }
                    handler.postDelayed(this, animationVisibilityDuration + animationEndDuration + animationStartDuration + 100);
                } else {
                    binding.next.setVisibility(View.VISIBLE);
                    String winnerText;
                    if (player1points > player0points) {
                        winnerText = "Il vincitore è " + player1Name;
                    } else if (player1points < player0points) {
                        winnerText = "Il vincitore è " + player0Name;
                    } else {
                        winnerText = "Pareggio :(";
                    }
                    binding.centralText.setText(winnerText);
                    binding.centralText.setHeight(convertDpToPx(56));
                    binding.centralText.setWidth(convertDpToPx(358));
                    binding.centralText.setVisibility(View.VISIBLE);
                    binding.centralText.setScaleX(0f);
                    binding.centralText.setScaleY(0f);
                    binding.centralText.setAlpha(0f);
                    binding.centralText.animate()
                            .scaleX(1.2f)
                            .scaleY(1.2f)
                            .alpha(1f)
                            .setDuration(500)
                            .start();
                }
            }
        };
        handler.post(runnable);
    }

    public float[] getRandomCoordinates() {
        Random random = new Random();
        float x = random.nextFloat() * (screenWidth - (imageViewWidth));
        float y = 144 + random.nextFloat() * (screenHeight - 144 - imageViewHeight);
        return new float[]{x, y};
    }

    private float[] getValidCoordinates(int player, int view) {
        while (true) {
            float[] coordinates = getRandomCoordinates();
            boolean valid = true;
            for (int i = 0; i < nViews; i++) {
                if (i == view) continue;
                float dx = Math.abs(coordinates[0] - playerViewNewCoordinates[player][i][0]);
                float dy = Math.abs(coordinates[1] - playerViewNewCoordinates[player][i][1]);
                if (dx < imageViewWidth && dy < imageViewHeight) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                playerViewNewCoordinates[player][view][0] = coordinates[0];
                playerViewNewCoordinates[player][view][1] = coordinates[1];
                return coordinates;
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (data != null && data.getExtras() != null) {
                Bitmap imageBitmap = (Bitmap) data.getExtras().get("data");
                Bitmap croppedImage = cropToCircle(imageBitmap);
                if (requestCode == REQUEST_PHOTO1) {
                    playerImageView[0][0].setImageBitmap(croppedImage);
                    playerImageView[0][1].setImageBitmap(croppedImage);
                    playerImageView[0][2].setImageBitmap(croppedImage);
                } else if (requestCode == REQUEST_PHOTO2) {
                    playerImageView[1][0].setImageBitmap(croppedImage);
                    playerImageView[1][1].setImageBitmap(croppedImage);
                    playerImageView[1][2].setImageBitmap(croppedImage);
                }
            }
            ready = !ready;
            if (ready) startingGameAnimation();
        }
    }

    private Bitmap cropToCircle(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, new Rect((bitmap.getWidth() - size) / 2, (bitmap.getHeight() - size) / 2, (bitmap.getWidth() + size) / 2, (bitmap.getHeight() + size) / 2), new Rect(0, 0, size, size), paint);
        return output;
    }

    private void openCamera(int requestCode) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, requestCode);
        }
    }

    private int convertDpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera(currentRequestCode);
            }
        }
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
        mp[0][0].release();
        mp[0][1].release();
        mp[0][2].release();
        mp[1][0].release();
        mp[1][1].release();
        mp[1][2].release();
    }

    private void playRaw(int i,int k){
        if(!mp[k][i].isPlaying())mp[k][i].start();
        else{
            mp[k][i].pause();
            mp[k][i].seekTo(0);
            mp[k][i].start();
        }
    }
}
