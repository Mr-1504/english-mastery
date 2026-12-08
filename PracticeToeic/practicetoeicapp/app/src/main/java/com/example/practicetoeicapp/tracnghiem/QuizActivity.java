package com.example.practicetoeicapp.tracnghiem;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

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

public class QuizActivity extends AppCompatActivity {

    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;
    TextView txtscore, txtquestcount, txtquestion, txttime;
    RadioGroup rdgchoices;
    RadioButton btnop1, btnop2, btnop3, btnop4;
    Button btnconfirm;
    Button btnquit;
    Button btnback;
    LinearProgressIndicator progressTN;
    private ArrayList<CauTracNghiem> multipleChoiceQuestions;
    private final ArrayList<AnswerReviewItem> reviewItems = new ArrayList<>();
    int questioncurrent = 0;
    int questiontrue = 0;
    int answer = 0;
    int score = 0;
    int studySetId;
    QuestionRepository repository;

    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        DB = DatabaseAccess.getInstance(getApplicationContext());
        repository = QuestionRepository.getInstance();
        bindViews();

        loadUser();
        Intent intent = getIntent();
        studySetId = intent.getIntExtra("Bo", 0);
        txttime.setText(" ");

        multipleChoiceQuestions = new ArrayList<>();
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnquit.performClick();
            }
        });
        loadQuestions();
    }

    public void bindViews() {
        txtscore = findViewById(R.id.txtscoreTN);
        txtquestcount = findViewById(R.id.txtquestcountTN);
        txtquestion = findViewById(R.id.txtquestionTN);
        txttime = findViewById(R.id.txttimeTN);
        rdgchoices = findViewById(R.id.radiochoices);
        btnop1 = findViewById(R.id.op1);
        btnop2 = findViewById(R.id.op2);
        btnop3 = findViewById(R.id.op3);
        btnop4 = findViewById(R.id.op4);
        btnconfirm = findViewById(R.id.btnconfirmTN);
        btnquit = findViewById(R.id.btnQuitTN);
        btnback = findViewById(R.id.btnBackTN);
        progressTN = findViewById(R.id.progressTN);
    }

    private void loadQuestions() {
        repository.loadMultipleChoice(studySetId, new QuestionRepository.DataCallback<List<CauTracNghiem>>() {
            @Override
            public void onSuccess(List<CauTracNghiem> data) {
                multipleChoiceQuestions.clear();
                multipleChoiceQuestions.addAll(data);
                if (multipleChoiceQuestions.isEmpty()) {
                    UiFeedback.showTransient(QuizActivity.this,
                            getString(R.string.question_set_empty), false);
                    finish();
                                    } else {
                    startQuiz();
                }
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showError(QuizActivity.this,
                        getString(R.string.admin_list_error));
            }
        });
    }

    private void startQuiz() {
        shownextquestion(questioncurrent, multipleChoiceQuestions);

        CountDownTimer countDownTimer = new CountDownTimer(3000, 300) {
            @Override
            public void onTick(long millisUntilFinished) {
                showanswer();
            }

            @Override
            public void onFinish() {
                btnconfirm.setEnabled(true);
                shownextquestion(questioncurrent, multipleChoiceQuestions);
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

        btnquit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    public void loadUser() {
        database = Database.initDatabase(QuizActivity.this, DATABASE_NAME);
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

    public void shownextquestion(int pos, ArrayList<CauTracNghiem> multipleChoiceQuestions) {
        int total = multipleChoiceQuestions.size();
        int current = Math.min(questioncurrent + 1, total);
        txtquestcount.setText(getString(R.string.quiz_progress, current, total));
        progressTN.setProgressCompat(total == 0 ? 0 : current * 100 / total, true);
        rdgchoices.clearCheck();
        resetOptions();
        setOptionsEnabled(true);
        if (pos == multipleChoiceQuestions.size()) {
            DB.updateScore(DB.userId, user.getPoint(), score);
            Intent intent = new Intent(QuizActivity.this, FinishQuizActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("questiontrue", questiontrue);
            intent.putExtra("qcount", pos);
            intent.putExtra(AnswerReviewUi.EXTRA_REVIEW_ITEMS, reviewItems);
            startActivity(intent);
            finish();
        } else {
            answer = Integer.valueOf(multipleChoiceQuestions.get(pos).getCorrectAnswer());
            txtquestion.setText(multipleChoiceQuestions.get(pos).getContent());
            btnop1.setText(multipleChoiceQuestions.get(pos).getAnswerA());
            btnop2.setText(multipleChoiceQuestions.get(pos).getAnswerB());
            btnop3.setText(multipleChoiceQuestions.get(pos).getAnswerC());
            btnop4.setText(multipleChoiceQuestions.get(pos).getAnswerD());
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
            questiontrue++;
            score += 5;
        }
        reviewItems.add(new AnswerReviewItem(multipleChoiceQuestions.get(questioncurrent).getContent(),
                selected, correctAnswer, correct));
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
        if (questioncurrent < 0 || questioncurrent >= multipleChoiceQuestions.size()) return "";
        CauTracNghiem q = multipleChoiceQuestions.get(questioncurrent);
        switch (answerIndex) {
            case 1: return q.getAnswerA();
            case 2: return q.getAnswerB();
            case 3: return q.getAnswerC();
            case 4: return q.getAnswerD();
            default: return "";
        }
    }
}
