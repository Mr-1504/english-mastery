package com.example.practicetoeicapp.hoctuvung;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;
import java.util.List;

public class DSTuVungActivity extends AppCompatActivity {

    ImageView imgback;
    GridView vocabularyItems;
    Button Ontap;
    ArrayList<TuVung> vocabularyList;
    DSTuVungAdapter adapter;
    QuestionRepository repository;

    int studySetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ds_tuvung);

        Intent intent = getIntent();
        studySetId = intent.getIntExtra("idbo", 0);

        vocabularyItems = findViewById(R.id.lgvTuVung);
        Ontap = findViewById(R.id.btnOnTap);
        imgback = findViewById(R.id.imgVBackDSTV);
        vocabularyList = new ArrayList<>();
        adapter = new DSTuVungAdapter(DSTuVungActivity.this,
                R.layout.row_dstuvung, vocabularyList);
        vocabularyItems.setAdapter(adapter);
        repository = QuestionRepository.getInstance();
        loadVocabulary();

        imgback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DSTuVungActivity.this, HocTuVungActivity.class));
            }
        });

        Ontap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent ontap = new Intent(DSTuVungActivity.this, WordMattersActivity.class);
                ontap.putExtra("idbo", studySetId);
                startActivity(ontap);
            }
        });
    }

    private void loadVocabulary() {
        repository.loadVocabulary(studySetId, new QuestionRepository.DataCallback<List<TuVung>>() {
            @Override
            public void onSuccess(List<TuVung> data) {
                vocabularyList.clear();
                vocabularyList.addAll(data);
                adapter.notifyDataSetChanged();
                if (vocabularyList.isEmpty()) {
                    UiFeedback.showTransient(DSTuVungActivity.this,
                            getString(R.string.question_set_empty), false);
                }
            }

            @Override
            public void onError(Exception e) {
                UiFeedback.showError(DSTuVungActivity.this,
                        getString(R.string.admin_list_error));
            }
        });
    }
}
