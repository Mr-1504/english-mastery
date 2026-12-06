package com.example.practicetoeicapp.admin.tuvung;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.admin.AdminListController;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.hoctuvung.TuVung;

import java.util.ArrayList;
import java.util.List;

public class AdminTuVungActivity extends AppCompatActivity {
    ArrayList<TuVung> vocabularyList;
    AdminTuVungAdapter adapter;
    AdminListController listController;
    QuestionRepository repository;
    int studySetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_tuvung);
        studySetId = getIntent().getIntExtra("idBoTuVung", 0);
        listController = new AdminListController(this,
                R.string.admin_tuvung_content,
                R.string.admin_list_subtitle,
                true,
                R.string.admin_list_empty_add);
        repository = QuestionRepository.getInstance();
        vocabularyList = new ArrayList<>();
        adapter = new AdminTuVungAdapter(AdminTuVungActivity.this, vocabularyList);
        listController.listView.setAdapter(adapter);

        listController.bindBack(v -> finish());
        listController.bindAdd(v -> {
            Intent intent = new Intent(AdminTuVungActivity.this, AddTuVungActivity.class);
            intent.putExtra("idBoTuVung", studySetId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVocabulary();
    }

    private void loadVocabulary() {
        listController.showLoading();
        repository.loadVocabulary(studySetId, new QuestionRepository.DataCallback<List<TuVung>>() {
            @Override
            public void onSuccess(List<TuVung> data) {
                vocabularyList.clear();
                vocabularyList.addAll(data);
                adapter.notifyDataSetChanged();
                listController.showContent(data.isEmpty());
            }

            @Override
            public void onError(Exception e) {
                listController.showError();
            }
        });
    }
}
