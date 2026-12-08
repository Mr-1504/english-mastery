package com.example.practicetoeicapp.sapxepcau;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;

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
import java.util.Random;

public class ArrangeSentencesActivity extends AppCompatActivity {

    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    private int presCounter = 0;
    private String[] keys = {"part1", "part2", "part3", "part4"};
    private String textAnswer = "ENGLISH";
    private int maxPresCounter = 4;
    Button btnquit, btnback;
    LinearProgressIndicator progressSXC;
    TextView textScreen, textTitle;
    TextView tvQuestionCount, tvScore, tvAnswerFeedbackSXC;
    ArrayList<CauSapXep> sentenceArrangementQuestions;
    private final ArrayList<AnswerReviewItem> reviewItems = new ArrayList<>();
    Animation smallbigforth;
    int studySetId;
    private int score = 0;
    int counter;
    int questionIndex = 1;
    private boolean currentQuestionWrong = false;
    QuestionRepository repository;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_arrange_sentences);
        DB = DatabaseAccess.getInstance(getApplicationContext());
        repository = QuestionRepository.getInstance();
        bindViews();

        Intent intent = getIntent();
        studySetId = intent.getIntExtra("idbo", 0);
        sentenceArrangementQuestions = new ArrayList<>();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnquit.performClick();
            }
        });
        loadUser();
        loadQuestions();
    }

    private void loadQuestions() {
        repository.loadSentenceArrangement(studySetId, new QuestionRepository.DataCallback<List<CauSapXep>>() {
            @Override
            public void onSuccess(List<CauSapXep> data) {
                sentenceArrangementQuestions.clear();
                sentenceArrangementQuestions.addAll(data);
                if (sentenceArrangementQuestions.isEmpty()) {
                    UiFeedback.showTransient(ArrangeSentencesActivity.this,
                            getString(R.string.question_set_empty), false);
                    finish();
                } else {
                    startGame();
                }
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showError(ArrangeSentencesActivity.this,
                        getString(R.string.admin_list_error));
            }
        });
    }

    private void startGame() {
        textAnswer = sentenceArrangementQuestions.get(0).getAnswer();

        smallbigforth = AnimationUtils.loadAnimation(this, R.anim.smallbigforth);

        keys[0] = sentenceArrangementQuestions.get(0).getPart1();
        keys[1] = sentenceArrangementQuestions.get(0).getPart2();
        keys[2] = sentenceArrangementQuestions.get(0).getPart3();
        keys[3] = sentenceArrangementQuestions.get(0).getPart4();

        updateHeader();

        keys = shuffleArray(keys);

        counter = 0;
        while (counter < keys.length) {
            if (counter < 1) {
                addView(((LinearLayout) findViewById(R.id.layoutPart1)), keys[counter], ((EditText) findViewById(R.id.editDapAn)));
            } else if (counter < 2) {
                addView(((LinearLayout) findViewById(R.id.layoutPart2)), keys[counter], ((EditText) findViewById(R.id.editDapAn)));
            } else if (counter < 3) {
                addView(((LinearLayout) findViewById(R.id.layoutPart3)), keys[counter], ((EditText) findViewById(R.id.editDapAn)));
            } else {
                addView(((LinearLayout) findViewById(R.id.layoutPart4)), keys[counter], ((EditText) findViewById(R.id.editDapAn)));
            }
            counter++;
        }

        btnquit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void bindViews() {
        textScreen = findViewById(R.id.textSXC);
        textTitle = findViewById(R.id.textOption);
        tvQuestionCount = findViewById(R.id.tvQuestionSXC);
        tvScore = findViewById(R.id.tvScoreSXC);
        tvAnswerFeedbackSXC = findViewById(R.id.tvAnswerFeedbackSXC);
        btnquit = findViewById(R.id.btnQuitSXC);
        btnback = findViewById(R.id.btnBackSXC);
        progressSXC = findViewById(R.id.progressSXC);
    }

    public void loadUser() {
        database = Database.initDatabase(ArrangeSentencesActivity.this, DATABASE_NAME);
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
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        textView.setMinHeight(dp(48));
        textView.setPadding(dp(14), dp(10), dp(14), dp(10));
        textView.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (presCounter < maxPresCounter) {
                    if (presCounter == 0)
                        editText.setText("");

                    int chuoi = 0;

                    if (editText.getText().toString().equals("") || chuoi == 3) {
                        editText.setText(editText.getText().toString() + text);
                        chuoi++;
                    } else {
                        editText.setText(editText.getText().toString() + " " + text);
                        chuoi++;
                    }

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
        int total = sentenceArrangementQuestions.size();
        int current = Math.min(questionIndex, total);
        tvQuestionCount.setText(getString(R.string.quiz_progress, current, total));
        tvScore.setText(getString(R.string.quiz_score, score));
        progressSXC.setProgressCompat(total == 0 ? 0 : current * 100 / total, true);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private void doValidate() {
        presCounter = 0;

        EditText editText = findViewById(R.id.editDapAn);
        LinearLayout Part1 = findViewById(R.id.layoutPart1);
        LinearLayout Part2 = findViewById(R.id.layoutPart2);
        LinearLayout Part3 = findViewById(R.id.layoutPart3);
        LinearLayout Part4 = findViewById(R.id.layoutPart4);

        String userAnswer = editText.getText().toString();
        boolean correct = userAnswer.equals(textAnswer);

        if (correct) {
            if (!currentQuestionWrong) {
                score += 5;
                reviewItems.add(new AnswerReviewItem(textAnswer, userAnswer, textAnswer, true));
            }
            if (questionIndex == sentenceArrangementQuestions.size()) {
                DB.updateScore(DB.userId, user.getPoint(), score);
                int correctCount = 0;
                for (AnswerReviewItem item : reviewItems) {
                    if (item.isCorrect()) correctCount++;
                }
                Intent intent = new Intent(ArrangeSentencesActivity.this, FinishSXCActivity.class);
                intent.putExtra("score", score);
                intent.putExtra("questiontrue", correctCount);
                intent.putExtra("qcount", sentenceArrangementQuestions.size());
                intent.putExtra(AnswerReviewUi.EXTRA_REVIEW_ITEMS, reviewItems);
                startActivity(intent);
                finish();
                return;
            } else {
                UiFeedback.showAnswer(ArrangeSentencesActivity.this, true);
                textAnswer = sentenceArrangementQuestions.get(questionIndex).getAnswer();
                keys[0] = sentenceArrangementQuestions.get(questionIndex).getPart1();
                keys[1] = sentenceArrangementQuestions.get(questionIndex).getPart2();
                keys[2] = sentenceArrangementQuestions.get(questionIndex).getPart3();
                keys[3] = sentenceArrangementQuestions.get(questionIndex).getPart4();
                editText.setText("");
                questionIndex++;
                currentQuestionWrong = false;
                tvAnswerFeedbackSXC.setVisibility(View.GONE);
                tvAnswerFeedbackSXC.setText("");
            }
        } else {
            if (!currentQuestionWrong) {
                reviewItems.add(new AnswerReviewItem(textAnswer, userAnswer, textAnswer, false));
            }
            currentQuestionWrong = true;
            UiFeedback.showAnswer(ArrangeSentencesActivity.this, false);
            tvAnswerFeedbackSXC.setText(getString(R.string.vocab_correct_answer, textAnswer));
            tvAnswerFeedbackSXC.setVisibility(View.VISIBLE);
            editText.setText("");
        }

        updateHeader();

        keys = shuffleArray(keys);
        Part1.removeAllViews();
        Part2.removeAllViews();
        Part3.removeAllViews();
        Part4.removeAllViews();

        counter = 0;
        while (counter < keys.length) {
            if (counter < 1) {
                addView(Part1, keys[counter], editText);
            } else if (counter < 2) {
                addView(Part2, keys[counter], editText);
            } else if (counter < 3) {
                addView(Part3, keys[counter], editText);
            } else {
                addView(Part4, keys[counter], editText);
            }
            counter++;
        }
    }
}
