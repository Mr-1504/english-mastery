package com.example.practicetoeicapp.hoctuvung;

import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.practicetoeicapp.R;
import com.example.practicetoeicapp.data.QuestionRepository;
import com.example.practicetoeicapp.luyennghe.MediaPlayerUtils;
import com.example.practicetoeicapp.ui.UiFeedback;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DSTuVungActivity extends AppCompatActivity {

    ImageView imgback;
    GridView vocabularyItems;
    Button Ontap;
    ArrayList<TuVung> vocabularyList;
    DSTuVungAdapter adapter;
    QuestionRepository repository;
    private MediaPlayer mediaPlayer;
    private TextToSpeech textToSpeech;
    private boolean ttsReady = false;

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
        adapter.setOnVocabularyClickListener(this::speakVocabulary);
        vocabularyItems.setAdapter(adapter);
        repository = QuestionRepository.getInstance();
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        mediaPlayer.setOnPreparedListener(MediaPlayer::start);
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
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

    private void speakVocabulary(TuVung vocabulary) {
        if (vocabulary == null) {
            return;
        }
        stopAudio();
        String audioUrl = vocabulary.getAudio();
        if (audioUrl != null && !audioUrl.trim().isEmpty()) {
            MediaPlayerUtils.playURLMedia(this, mediaPlayer, audioUrl);
            return;
        }
        String word = vocabulary.getAnswer();
        if (ttsReady && textToSpeech != null && word != null && !word.trim().isEmpty()) {
            textToSpeech.speak(word, TextToSpeech.QUEUE_FLUSH, null, "vocab_" + vocabulary.getVocabularyId());
        }
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.reset();
            } catch (IllegalStateException ignored) {
            }
        }
        if (textToSpeech != null) {
            try {
                textToSpeech.stop();
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopAudio();
    }

    @Override
    protected void onDestroy() {
        if (mediaPlayer != null) {
            stopAudio();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
        super.onDestroy();
    }
}
