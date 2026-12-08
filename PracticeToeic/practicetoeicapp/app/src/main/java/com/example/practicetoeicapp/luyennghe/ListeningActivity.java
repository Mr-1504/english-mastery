package com.example.practicetoeicapp.luyennghe;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.database.Database;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.taikhoan.User;
import com.example.practicetoeicapp.ui.AnswerReviewItem;
import com.example.practicetoeicapp.ui.AnswerReviewUi;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;
import java.util.List;

public class ListeningActivity extends AppCompatActivity {
    final String DATABASE_NAME = "HocNgonNgu.db";
    private static final long AUDIO_PREPARE_TIMEOUT_MS = 10_000L;
    SQLiteDatabase database;
    DatabaseAccess DB;
    TextView txtscore, txtquestcount;
    RadioGroup rdgchoices;
    RadioButton btnop1, btnop2, btnop3, btnop4;
    Button btnconfirm;
    Button btnquit;
    Button btnback;
    LinearProgressIndicator progressLN;
    ImageView imageView;
    private ArrayList<CauLuyenNghe> listeningQuestions;
    private final ArrayList<AnswerReviewItem> reviewItems = new ArrayList<>();
    private MediaPlayer mediaPlayer;
    private ImageButton buttonPlayAudio;
    private QuestionRepository repository;

    User user;

    String URL = "";
    int questioncurrent = 0;
    int questiontrue = 0;
    int answer = 0;
    int score = 0;
    int studySetId;
    private final Handler audioHandler = new Handler(Looper.getMainLooper());
    private Runnable audioTimeoutRunnable;
    private boolean audioPreparing = false;
    private boolean audioPrepared = false;
    private boolean pendingAutoStart = false;
    private String preparedAudioUrl;
    private String preparingAudioUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_quiz_listening);
        DB = DatabaseAccess.getInstance(getApplicationContext());
        repository = QuestionRepository.getInstance();
        bindViews();
        loadUser();
        Intent intent = getIntent();
        studySetId = intent.getIntExtra("Bo", 0);
        listeningQuestions = new ArrayList<>();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnquit.performClick();
            }
        });
        loadQuestions();
    }

    private void loadQuestions() {
        repository.loadListening(studySetId, new QuestionRepository.DataCallback<List<CauLuyenNghe>>() {
            @Override
            public void onSuccess(List<CauLuyenNghe> data) {
                listeningQuestions.clear();
                listeningQuestions.addAll(data);
                if (listeningQuestions.isEmpty()) {
                    UiFeedback.showTransient(ListeningActivity.this,
                            getString(R.string.question_set_empty), false);
                    finish();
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
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                if (!audioPreparing) {
                    return;
                }
                audioPreparing = false;
                audioPrepared = true;
                preparedAudioUrl = preparingAudioUrl;
                preparingAudioUrl = null;
                cancelAudioTimeout();
                setAudioControlsLoading(false);
                if (pendingAutoStart) {
                    pendingAutoStart = false;
                    restartAudio();
                }
            }
        });
        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                handleAudioFailure();
                return true;
            }
        });
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                audioPrepared = true;
            }
        });

        shownextquestion(questioncurrent, listeningQuestions);

        CountDownTimer countDownTimer = new CountDownTimer(3000, 300) {
            @Override
            public void onTick(long millisUntilFinished) {
                showanswer();
            }

            @Override
            public void onFinish() {
                btnconfirm.setEnabled(true);
                shownextquestion(questioncurrent, listeningQuestions);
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

        this.buttonPlayAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onPlayAudioClicked();
            }
        });

        btnquit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doStop();
                finish();
            }
        });
    }

    public void bindViews() {
        txtscore = findViewById(R.id.txtscoreLN);
        txtquestcount = findViewById(R.id.txtquestcountLN);
        rdgchoices = findViewById(R.id.radiochoices);
        btnop1 = findViewById(R.id.op1);
        btnop2 = findViewById(R.id.op2);
        btnop3 = findViewById(R.id.op3);
        btnop4 = findViewById(R.id.op4);
        btnconfirm = findViewById(R.id.btnconfirmLN);
        btnquit = findViewById(R.id.btnQuitLN);
        imageView = findViewById(R.id.imgHinh);
        buttonPlayAudio = findViewById(R.id.ImgBT);
        btnback = findViewById(R.id.btnBackLN);
        progressLN = findViewById(R.id.progressLN);
    }

    public void loadUser() {
        database = Database.initDatabase(ListeningActivity.this, DATABASE_NAME);
        Cursor cursor = database.rawQuery("SELECT * FROM User WHERE ID_User = ?",
                new String[]{String.valueOf(DB.userId)});
        try {
            if (cursor.moveToFirst()) {
                String userId = cursor.getString(cursor.getColumnIndexOrThrow("ID_User"));
                String lastName = cursor.getString(cursor.getColumnIndexOrThrow("LastName"));
                String firstName = cursor.getString(cursor.getColumnIndexOrThrow("FirstName"));
                int Point = cursor.getInt(cursor.getColumnIndexOrThrow("Point"));
                String Email = cursor.getString(cursor.getColumnIndexOrThrow("Email"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("SDT"));
                int Role = cursor.getInt(cursor.getColumnIndexOrThrow("Role"));
                user = new User(userId, lastName, firstName, Point, Email, phone, Role);
            }
        } finally {
            cursor.close();
        }
    }

    public void shownextquestion(int pos, ArrayList<CauLuyenNghe> listeningQuestions) {
        if (pos > 0) doStop();
        int total = listeningQuestions.size();
        int current = Math.min(questioncurrent + 1, total);
        txtquestcount.setText(getString(R.string.quiz_progress, current, total));
        progressLN.setProgressCompat(total == 0 ? 0 : current * 100 / total, true);
        rdgchoices.clearCheck();
        resetOptions();
        setOptionsEnabled(true);
        if (pos == listeningQuestions.size()) {
            DB.updateScore(DB.userId, user.getPoint(), score);
            Intent intent = new Intent(ListeningActivity.this, FinishQuizLSActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("questiontrue", questiontrue);
            intent.putExtra("qcount", pos);
            intent.putExtra(AnswerReviewUi.EXTRA_REVIEW_ITEMS, reviewItems);
            startActivity(intent);
            finish();
        } else {
            Glide.with(this)
                    .load(listeningQuestions.get(pos).getImageUrl())
                    .into(imageView);

            URL = listeningQuestions.get(pos).getAudio();
            prepareAudio(URL);

            answer = Integer.valueOf(listeningQuestions.get(pos).getCorrectAnswer());
            btnop1.setText(listeningQuestions.get(pos).getAnswerA());
            btnop2.setText(listeningQuestions.get(pos).getAnswerB());
            btnop3.setText(listeningQuestions.get(pos).getAnswerC());
            btnop4.setText(listeningQuestions.get(pos).getAnswerD());
        }
    }

    public void checkans() {
        btnconfirm.setEnabled(false);
        setOptionsEnabled(false);
        String selected = getSelectedAnswerText();
        String correctAnswer = getAnswerText(answer);
        boolean correct = (btnop1.isChecked() && answer == 1)
                || (btnop2.isChecked() && answer == 2)
                || (btnop3.isChecked() && answer == 3)
                || (btnop4.isChecked() && answer == 4);
        if (correct) {
            score += 5;
            questiontrue++;
        }
        String question = getString(R.string.review_listening_question, questioncurrent + 1);
        reviewItems.add(new AnswerReviewItem(question, selected, correctAnswer, correct));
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

    private String getSelectedAnswerText() {
        if (btnop1.isChecked()) return btnop1.getText().toString();
        if (btnop2.isChecked()) return btnop2.getText().toString();
        if (btnop3.isChecked()) return btnop3.getText().toString();
        if (btnop4.isChecked()) return btnop4.getText().toString();
        return "";
    }

    private String getAnswerText(int answerIndex) {
        if (questioncurrent < 0 || questioncurrent >= listeningQuestions.size()) return "";
        CauLuyenNghe q = listeningQuestions.get(questioncurrent);
        switch (answerIndex) {
            case 1: return q.getAnswerA();
            case 2: return q.getAnswerB();
            case 3: return q.getAnswerC();
            case 4: return q.getAnswerD();
            default: return "";
        }
    }

    private void onPlayAudioClicked() {
        if (audioPreparing) {
            return;
        }
        if (audioPrepared && URL.equals(preparedAudioUrl)) {
            restartAudio();
            return;
        }
        pendingAutoStart = true;
        prepareAudio(URL);
    }

    private void prepareAudio(String url) {
        if (mediaPlayer == null) {
            return;
        }
        if (url == null || url.trim().isEmpty()) {
            handleAudioFailure();
            return;
        }
        audioPreparing = true;
        audioPrepared = false;
        preparedAudioUrl = null;
        preparingAudioUrl = url;
        setAudioControlsLoading(true);
        scheduleAudioTimeout();
        try {
            mediaPlayer.reset();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setDataSource(this, Uri.parse(url));
            mediaPlayer.prepareAsync();
        } catch (Exception e) {
            handleAudioFailure();
        }
    }

    private void restartAudio() {
        try {
            mediaPlayer.seekTo(0);
            mediaPlayer.start();
        } catch (Exception e) {
            handleAudioFailure();
        }
    }

    private void handleAudioFailure() {
        audioPreparing = false;
        audioPrepared = false;
        pendingAutoStart = false;
        preparedAudioUrl = null;
        preparingAudioUrl = null;
        cancelAudioTimeout();
        if (mediaPlayer != null) {
            try {
                mediaPlayer.reset();
            } catch (Exception ignored) {
            }
        }
        if (isFinishing() || isDestroyed()) {
            return;
        }
        setAudioControlsLoading(false);
        Toast.makeText(this, R.string.form_audio_retry, Toast.LENGTH_LONG).show();
    }

    private void scheduleAudioTimeout() {
        cancelAudioTimeout();
        audioTimeoutRunnable = new Runnable() {
            @Override
            public void run() {
                if (audioPreparing) {
                    handleAudioFailure();
                }
            }
        };
        audioHandler.postDelayed(audioTimeoutRunnable, AUDIO_PREPARE_TIMEOUT_MS);
    }

    private void cancelAudioTimeout() {
        if (audioTimeoutRunnable != null) {
            audioHandler.removeCallbacks(audioTimeoutRunnable);
            audioTimeoutRunnable = null;
        }
    }

    private void setAudioControlsLoading(boolean loading) {
        if (buttonPlayAudio == null) {
            return;
        }
        buttonPlayAudio.setEnabled(!loading);
        buttonPlayAudio.setAlpha(loading ? 0.4f : 1f);
    }

    private void resetAudioState() {
        audioPreparing = false;
        audioPrepared = false;
        pendingAutoStart = false;
        preparedAudioUrl = null;
        preparingAudioUrl = null;
        cancelAudioTimeout();
    }

    private void doStop() {
        resetAudioState();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
    }

    @Override
    protected void onDestroy() {
        resetAudioState();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }
}
