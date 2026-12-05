package com.example.practicetoeicapp.luyennghe;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.database.Database;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.taikhoan.User;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;
import java.util.List;

public class ListeningActivity extends AppCompatActivity {
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;
    TextView txtscore, txtquestcount;
    RadioGroup rdgchoices;
    RadioButton btnop1, btnop2, btnop3, btnop4;
    Button btnconfirm;
    Button btnquit;
    Button btnback;
    LinearProgressIndicator progressLN;
    ImageView imHA;
    private ArrayList<CauLuyenNghe> cauLuyenNghes;
    private MediaPlayer mediaPlayer;
    private ImageButton ImgBT;
    private QuestionRepository repository;

    User user;

    String URL = "";
    int questioncurrent = 0;
    int questiontrue = 0;
    int answer = 0;
    int score = 0;
    int idbo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_quiz_listening);
        DB = DatabaseAccess.getInstance(getApplicationContext());
        repository = QuestionRepository.getInstance();
        Anhxa();
        LayUser();
        Intent intent = getIntent();
        idbo = intent.getIntExtra("Bo", 0);
        cauLuyenNghes = new ArrayList<>();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnquit.performClick();
            }
        });
        loadQuestions();
    }

    private void loadQuestions() {
        repository.loadLuyenNghe(idbo, new QuestionRepository.DataCallback<List<CauLuyenNghe>>() {
            @Override
            public void onSuccess(List<CauLuyenNghe> data) {
                cauLuyenNghes.clear();
                cauLuyenNghes.addAll(data);
                if (cauLuyenNghes.isEmpty()) {
                    UiFeedback.showTransient(ListeningActivity.this,
                            getString(R.string.question_set_empty), false);
                    finish();
                    startActivity(new Intent(ListeningActivity.this, LuyenNgheActivity.class));
                } else {
                    startQuiz();
                }
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showError(ListeningActivity.this,
                        getString(R.string.admin_list_error));
            }
        });
    }

    private void startQuiz() {
        shownextquestion(questioncurrent, cauLuyenNghes);

        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.start();
            }
        });
        CountDownTimer countDownTimer = new CountDownTimer(3000, 300) {
            @Override
            public void onTick(long millisUntilFinished) {
                showanswer();
            }

            @Override
            public void onFinish() {
                btnconfirm.setEnabled(true);
                shownextquestion(questioncurrent, cauLuyenNghes);
            }
        };
        btnconfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkans();
                questioncurrent++;
                countDownTimer.start();
            }
        });

        this.ImgBT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MediaPlayerUtils.playURLMedia(ListeningActivity.this, mediaPlayer, URL);
            }
        });

        btnquit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                doStop();
                startActivity(new Intent(ListeningActivity.this, LuyenNgheActivity.class));
            }
        });
    }

    public void Anhxa() {
        txtscore = findViewById(R.id.txtscoreLN);
        txtquestcount = findViewById(R.id.txtquestcountLN);
        rdgchoices = findViewById(R.id.radiochoices);
        btnop1 = findViewById(R.id.op1);
        btnop2 = findViewById(R.id.op2);
        btnop3 = findViewById(R.id.op3);
        btnop4 = findViewById(R.id.op4);
        btnconfirm = findViewById(R.id.btnconfirmLN);
        btnquit = findViewById(R.id.btnQuitLN);
        imHA = findViewById(R.id.imgHinh);
        ImgBT = findViewById(R.id.ImgBT);
        btnback = findViewById(R.id.btnBackLN);
        progressLN = findViewById(R.id.progressLN);
    }

    public void LayUser() {
        database = Database.initDatabase(ListeningActivity.this, DATABASE_NAME);
        Cursor cursor = database.rawQuery("SELECT * FROM User WHERE ID_User = ?",
                new String[]{String.valueOf(DB.iduser)});
        try {
            if (cursor.moveToFirst()) {
                String Iduser = cursor.getString(cursor.getColumnIndexOrThrow("ID_User"));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow("LastName"));
                String firstName = cursor.getString(cursor.getColumnIndexOrThrow("FirstName"));
                int Point = cursor.getInt(cursor.getColumnIndexOrThrow("Point"));
                String Email = cursor.getString(cursor.getColumnIndexOrThrow("Email"));
                String SDT = cursor.getString(cursor.getColumnIndexOrThrow("SDT"));
                int Role = cursor.getInt(cursor.getColumnIndexOrThrow("Role"));
                user = new User(Iduser, lastName, firstName, Point, Email, SDT, Role);
            }
        } finally {
            cursor.close();
        }
    }

    public void shownextquestion(int pos, ArrayList<CauLuyenNghe> cauLuyenNghes) {
        if (pos > 0) doStop();
        int total = cauLuyenNghes.size();
        int current = Math.min(questioncurrent + 1, total);
        txtquestcount.setText(getString(R.string.quiz_progress, current, total));
        progressLN.setProgressCompat(total == 0 ? 0 : current * 100 / total, true);
        rdgchoices.clearCheck();
        resetOptions();
        setOptionsEnabled(true);
        if (pos == cauLuyenNghes.size()) {
            DB.capnhatdiem(DB.iduser, user.getPoint(), score);
            Intent intent = new Intent(ListeningActivity.this, FinishQuizLSActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("questiontrue", questiontrue);
            intent.putExtra("qcount", pos);
            startActivity(intent);
            finish();
        } else {
            Glide.with(this)
                    .load(cauLuyenNghes.get(pos).getHinhAnhUrl())
                    .into(imHA);

            URL = cauLuyenNghes.get(pos).getAudio();

            answer = Integer.valueOf(cauLuyenNghes.get(pos).getDapanTrue());
            btnop1.setText(cauLuyenNghes.get(pos).getDapanA());
            btnop2.setText(cauLuyenNghes.get(pos).getDapanB());
            btnop3.setText(cauLuyenNghes.get(pos).getDapanC());
            btnop4.setText(cauLuyenNghes.get(pos).getDapanD());
        }
    }

    public void checkans() {
        btnconfirm.setEnabled(false);
        setOptionsEnabled(false);
        boolean correct = (btnop1.isChecked() && answer == 1)
                || (btnop2.isChecked() && answer == 2)
                || (btnop3.isChecked() && answer == 3)
                || (btnop4.isChecked() && answer == 4);
        if (correct) {
            score += 5;
            questiontrue++;
        }
        UiFeedback.showAnswer(this, correct);
        txtscore.setText(getString(R.string.quiz_score, score));
    }

    public void showanswer() {
        resetOptions();
        RadioButton[] options = {btnop1, btnop2, btnop3, btnop4};
        for (int i = 0; i < options.length; i++) {
            if (i + 1 == answer) {
                options[i].setBackgroundResource(R.drawable.bg_option_correct);
            } else if (options[i].isChecked()) {
                options[i].setBackgroundResource(R.drawable.bg_option_wrong);
            }
        }
    }

    private void resetOptions() {
        btnop1.setBackgroundResource(R.drawable.bg_option_selector);
        btnop2.setBackgroundResource(R.drawable.bg_option_selector);
        btnop3.setBackgroundResource(R.drawable.bg_option_selector);
        btnop4.setBackgroundResource(R.drawable.bg_option_selector);
    }

    private void setOptionsEnabled(boolean enabled) {
        btnop1.setEnabled(enabled);
        btnop2.setEnabled(enabled);
        btnop3.setEnabled(enabled);
        btnop4.setEnabled(enabled);
    }

    private void doStop() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
    }
}
