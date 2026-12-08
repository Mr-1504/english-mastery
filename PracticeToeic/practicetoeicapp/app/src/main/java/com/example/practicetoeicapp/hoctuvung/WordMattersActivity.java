package com.example.practicetoeicapp.hoctuvung;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import com.bumptech.glide.Glide;
import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.database.Database;
import com.example.practicetoeicapp.database.DatabaseAccess;
import com.example.practicetoeicapp.luyennghe.MediaPlayerUtils;
import com.example.practicetoeicapp.taikhoan.User;
import com.example.practicetoeicapp.ui.AnswerReviewItem;
import com.example.practicetoeicapp.ui.AnswerReviewUi;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordMattersActivity extends AppCompatActivity {

    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    private int presCounter = 0;
    private String[] keys = {"a", "b", "c", "d", "e", "f", "g",
            "v", "w", "x", "y", "z"};

    private MediaPlayer mediaPlayer;
    String URL = "";
    String UL = "hello";

    private String textAnswer = "ENGLISH";
    private int maxPresCounter = 0;
    private TextView textScreen, textQuestion, textTitle;
    private TextView tvWordCount, tvScore, tvAnswerFeedback;
    private ImageButton buttonListen;
    private ImageView imgview;
    private Button btnquit, btnback;
    private LinearProgressIndicator progressVocabulary;
    private ArrayList<TuVung> vocabularyList;
    private final ArrayList<AnswerReviewItem> reviewItems = new ArrayList<>();
    private Animation smallbigforth;
    private int studySetId;
    private int score = 0;
    private int counter;
    private int wordIndex = 1;
    private int correctCount = 0;
    private boolean currentWordWrong = false;
    private QuestionRepository repository;
    User user;
    Animation smalltobig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_matters);
        smalltobig = AnimationUtils.loadAnimation(WordMattersActivity.this, R.anim.smalltobig);

        DB = DatabaseAccess.getInstance(getApplicationContext());
        repository = QuestionRepository.getInstance();
        bindViews();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnquit.performClick();
            }
        });
        loadUser();

        Intent intent = getIntent();
        studySetId = intent.getIntExtra("idbo", 0);
        vocabularyList = new ArrayList<>();
        loadVocabulary();
    }

    private void loadVocabulary() {
        repository.loadVocabulary(studySetId, new QuestionRepository.DataCallback<List<TuVung>>() {
            @Override
            public void onSuccess(List<TuVung> data) {
                vocabularyList.clear();
                vocabularyList.addAll(data);
                if (vocabularyList.isEmpty()) {
                    UiFeedback.showTransient(WordMattersActivity.this,
                            getString(R.string.question_set_empty), false);
                    finish();
                } else {
                    startWordGame();
                }
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showError(WordMattersActivity.this,
                        getString(R.string.admin_list_error));
            }
        });
    }

    private void startWordGame() {
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.start();
            }
        });

        showWord(0);
        textQuestion.setText("(" + vocabularyList.get(0).getWordType() + ") - " + "(" + vocabularyList.get(0).getMeaning() + ")");
        textAnswer = vocabularyList.get(0).getAnswer();
        updateHeader();
        URL = vocabularyList.get(0).getAudio();

        smallbigforth = AnimationUtils.loadAnimation(this, R.anim.smallbigforth);

        keys = new String[textAnswer.length()];
        for (int i = 0; i < textAnswer.length(); i++) {
            keys[i] = String.valueOf(textAnswer.charAt(i));
        }

        keys = shuffleArray(keys);

        counter = 0;
        while (counter < keys.length) {
            if (counter < 4) {
                addView(((LinearLayout) findViewById(R.id.layoutParent1)), keys[counter], ((EditText) findViewById(R.id.editText)));
            } else if (counter < 8) {
                addView(((LinearLayout) findViewById(R.id.layoutParent2)), keys[counter], ((EditText) findViewById(R.id.editText)));
            } else {
                addView(((LinearLayout) findViewById(R.id.layoutParent3)), keys[counter], ((EditText) findViewById(R.id.editText)));
            }
            counter++;
        }

        buttonListen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doStop();
                if (UL.equals(URL)) {
                    MediaPlayerUtils.playURLMedia(WordMattersActivity.this, mediaPlayer, UL);
                } else {
                    UL = URL;
                    MediaPlayerUtils.playURLMedia(WordMattersActivity.this, mediaPlayer, URL);
                }
            }
        });

        btnquit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        maxPresCounter = textAnswer.length();
    }

    private void showWord(int position) {
        Glide.with(this)
                .load(vocabularyList.get(position).getImageUrl())
                .into(imgview);
        imgview.startAnimation(smalltobig);
    }

    private void bindViews() {
        textQuestion = findViewById(R.id.textQuestion);
        imgview = findViewById(R.id.imgview);
        textScreen = findViewById(R.id.textScreen);
        textTitle = findViewById(R.id.textTitle);
        tvWordCount = findViewById(R.id.tvWord);
        tvScore = findViewById(R.id.tvScore);
        tvAnswerFeedback = findViewById(R.id.tvAnswerFeedback);
        buttonListen = findViewById(R.id.ListenTuVung);
        btnquit = findViewById(R.id.btnQuitHTV);
        btnback = findViewById(R.id.btnBackHTV);
        progressVocabulary = findViewById(R.id.progressHTV);
    }

    public void loadUser() {
        database = Database.initDatabase(WordMattersActivity.this, DATABASE_NAME);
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

    private String[] shuffleArray(String[] ar) {
        Random rnd = new Random();
        for (int i = ar.length - 1; i > 0; i--) {
            int index = rnd.nextInt(i + 1);
            String a = ar[index];
            ar[index] = ar[i];
            ar[i] = a;
        }
        return ar;
    }

    private void addView(LinearLayout viewParent, final String text, final EditText editText) {
        LinearLayout.LayoutParams linearLayoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        linearLayoutParams.setMargins(dp(4), dp(4), dp(4), dp(4));

        final TextView textView = new TextView(this);

        textView.setLayoutParams(linearLayoutParams);
        textView.setBackgroundResource(R.drawable.bg_chip);
        textView.setTextColor(ContextCompat.getColor(this, R.color.app_on_primary_container));
        textView.setGravity(Gravity.CENTER);
        textView.setText(text);
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        textView.setMinWidth(dp(48));
        textView.setMinHeight(dp(48));
        textView.setPadding(dp(12), dp(10), dp(12), dp(10));

        textView.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (presCounter < maxPresCounter) {
                    if (presCounter == 0)
                        editText.setText("");

                    editText.setText(editText.getText().toString() + text);
                    textView.startAnimation(smallbigforth);
                    textView.animate().alpha(0).setDuration(300);
                    presCounter++;
                    textView.setClickable(false);

                    if (presCounter == maxPresCounter)
                        doValidate();
                }
            }
        });
        viewParent.addView(textView);
    }

    private void updateHeader() {
        int total = vocabularyList.size();
        tvWordCount.setText(getString(R.string.vocab_progress, Math.min(wordIndex, total), total));
        tvScore.setText(getString(R.string.quiz_score, score));
        progressVocabulary.setProgressCompat(total == 0 ? 0 : Math.min(wordIndex, total) * 100 / total, true);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private void doValidate() {
        presCounter = 0;

        EditText editText = findViewById(R.id.editText);
        LinearLayout linearLayout1 = findViewById(R.id.layoutParent1);
        LinearLayout linearLayout2 = findViewById(R.id.layoutParent2);
        LinearLayout linearLayout3 = findViewById(R.id.layoutParent3);

        String userAnswer = editText.getText().toString();
        if (userAnswer.equals(textAnswer)) {
            if (!currentWordWrong) {
                score += 5;
                correctCount++;
                reviewItems.add(new AnswerReviewItem(
                        getString(R.string.review_vocab_question, textQuestion.getText().toString()),
                        userAnswer,
                        textAnswer,
                        true));
            }
            if (wordIndex == vocabularyList.size()) {
                DB.updateScore(DB.userId, user.getPoint(), score);
                Intent intent = new Intent(WordMattersActivity.this, FinishHTVActivity.class);
                intent.putExtra("score", score);
                intent.putExtra("questiontrue", correctCount);
                intent.putExtra("qcount", vocabularyList.size());
                intent.putExtra(AnswerReviewUi.EXTRA_REVIEW_ITEMS, reviewItems);
                startActivity(intent);
                finish();
                return;
            } else {
                if (wordIndex > 0) doStop();
                UiFeedback.showAnswer(WordMattersActivity.this, true);
                showWord(wordIndex);
                textQuestion.setText("(" + vocabularyList.get(wordIndex).getWordType() + ") - " + "(" + vocabularyList.get(wordIndex).getMeaning() + ")");
                textAnswer = vocabularyList.get(wordIndex).getAnswer();
                URL = vocabularyList.get(wordIndex).getAudio();
                keys = new String[textAnswer.length()];
                for (int i = 0; i < textAnswer.length(); i++) {
                    keys[i] = String.valueOf(textAnswer.charAt(i));
                }
                maxPresCounter = textAnswer.length();
                editText.setText("");
                wordIndex++;
                currentWordWrong = false;
                tvAnswerFeedback.setVisibility(View.GONE);
                tvAnswerFeedback.setText("");
                updateHeader();
            }
        } else {
            if (!currentWordWrong) {
                reviewItems.add(new AnswerReviewItem(
                        getString(R.string.review_vocab_question, textQuestion.getText().toString()),
                        userAnswer,
                        textAnswer,
                        false));
            }
            currentWordWrong = true;
            UiFeedback.showAnswer(WordMattersActivity.this, false);
            tvAnswerFeedback.setText(getString(R.string.vocab_correct_answer, textAnswer));
            tvAnswerFeedback.setVisibility(View.VISIBLE);
            playCurrentWordAudio();
            editText.setText("");
        }

        keys = shuffleArray(keys);
        linearLayout1.removeAllViews();
        linearLayout2.removeAllViews();
        linearLayout3.removeAllViews();

        counter = 0;
        while (counter < keys.length) {
            if (counter < 4) {
                addView(linearLayout1, keys[counter], editText);
            } else if (counter < 8) {
                addView(linearLayout2, keys[counter], editText);
            } else {
                addView(linearLayout3, keys[counter], editText);
            }
            counter++;
        }
    }

    private void playCurrentWordAudio() {
        if (mediaPlayer == null || URL == null || URL.trim().isEmpty()) {
            return;
        }
        doStop();
        UL = URL;
        MediaPlayerUtils.playURLMedia(WordMattersActivity.this, mediaPlayer, URL);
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
