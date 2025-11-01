package com.example.stoperica;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView stopericaText, timerText;
    private EditText satiUnos, minuteUnos, sekundeUnos;

    private Button startButtonStoperica, stopButtonStoperica, resetButtonStoperica;
    private Button startButtonTimer, stopButtonTimer, resetButtonTimer;

    // Stoperica
    private Handler stopericaHandler = new Handler();
    private long stopericaStartTime = 0;
    private boolean stopericaRadi = false;

    // Timer
    private CountDownTimer countDownTimer;
    private boolean timerRadi = false;
    private long vrijemePreostalo = 0;

    private Runnable stopericaRunnable = new Runnable() {
        @Override
        public void run() {
            long proteklo = System.currentTimeMillis() - stopericaStartTime;
            int sekunde = (int) (proteklo / 1000);
            int minute = sekunde / 60;
            int sati = minute / 60;
            sekunde = sekunde % 60;
            minute = minute % 60;

            String vrijeme = String.format(Locale.getDefault(), "%02d:%02d:%02d", sati, minute, sekunde);
            stopericaText.setText(vrijeme);

            if (stopericaRadi) {
                stopericaHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Povezivanje elemenata
        stopericaText = findViewById(R.id.stoperica);
        timerText = findViewById(R.id.timer);

        satiUnos = findViewById(R.id.satiUnos);
        minuteUnos = findViewById(R.id.minuteUnos);
        sekundeUnos = findViewById(R.id.sekundeUnos);

        startButtonStoperica = findViewById(R.id.startButtonStoperica);
        stopButtonStoperica = findViewById(R.id.stopButtonStoperica);
        resetButtonStoperica = findViewById(R.id.resetButtonStoperica);

        startButtonTimer = findViewById(R.id.startButtonTimer);
        stopButtonTimer = findViewById(R.id.stopButtonTimer);
        resetButtonTimer = findViewById(R.id.resetButtonTimer);

        // === Hint nestaje kada polje dobije fokus ===
        satiUnos.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) satiUnos.setHint("");
        });
        minuteUnos.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) minuteUnos.setHint("");
        });
        sekundeUnos.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) sekundeUnos.setHint("");
        });

        // Stoperica dugmadi
        startButtonStoperica.setOnClickListener(v -> {
            zaustaviTimer();
            pokreniStopericu();
        });

        stopButtonStoperica.setOnClickListener(v -> zaustaviStopericu());

        resetButtonStoperica.setOnClickListener(v -> resetujStopericu());

        // Timer dugmadi
        startButtonTimer.setOnClickListener(v -> {
            zaustaviStopericu();
            pokreniTimer();
        });

        stopButtonTimer.setOnClickListener(v -> zaustaviTimer());

        resetButtonTimer.setOnClickListener(v -> resetujTimer());
    }

    // === Stoperica metode ===
    private void pokreniStopericu() {
        if (!stopericaRadi) {
            stopericaStartTime = System.currentTimeMillis();
            stopericaHandler.post(stopericaRunnable);
            stopericaRadi = true;
        }
    }

    private void zaustaviStopericu() {
        if (stopericaRadi) {
            stopericaHandler.removeCallbacks(stopericaRunnable);
            stopericaRadi = false;
        }
    }

    private void resetujStopericu() {
        zaustaviStopericu();
        stopericaText.setText("00:00:00");
    }

    // === Timer metode ===
    private void pokreniTimer() {
        if (timerRadi) return;

        int sati = parseEditText(satiUnos);
        int minute = parseEditText(minuteUnos);
        int sekunde = parseEditText(sekundeUnos);

        vrijemePreostalo = (sati * 3600 + minute * 60 + sekunde) * 1000;

        if (vrijemePreostalo <= 0) {
            Toast.makeText(this, "Unesi ispravno vrijeme!", Toast.LENGTH_SHORT).show();
            return;
        }

        countDownTimer = new CountDownTimer(vrijemePreostalo, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                vrijemePreostalo = millisUntilFinished;
                osvjeziTimerText();
            }

            @Override
            public void onFinish() {
                timerRadi = false;
                timerText.setText("00:00:00");
                Toast.makeText(MainActivity.this, "VRIJEME ISTEKLO!", Toast.LENGTH_SHORT).show();
            }
        };

        countDownTimer.start();
        timerRadi = true;
    }

    private void zaustaviTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        timerRadi = false;
    }

    private void resetujTimer() {
        zaustaviTimer();
        timerText.setText("00:00:00");
    }

    private void osvjeziTimerText() {
        int sekunde = (int) (vrijemePreostalo / 1000);
        int minute = sekunde / 60;
        int sati = minute / 60;
        sekunde %= 60;
        minute %= 60;

        String vrijeme = String.format(Locale.getDefault(), "%02d:%02d:%02d", sati, minute, sekunde);
        timerText.setText(vrijeme);
    }

    // === Sigurno parsiranje EditText-a ===
    private int parseEditText(EditText editText) {
        String text = editText.getText().toString();
        if (text.isEmpty()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
