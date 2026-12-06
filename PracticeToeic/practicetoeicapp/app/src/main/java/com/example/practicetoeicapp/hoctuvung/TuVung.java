package com.example.practicetoeicapp.hoctuvung;

import java.io.Serializable;

public class TuVung implements Serializable {
    private int vocabularyId;
    private int studySetId;
    private String answer;
    private String meaning;
    private String wordType;
    private String audio;
    private String imageUrl;

    public TuVung(int vocabularyId, int studySetId, String answer, String meaning, String wordType, String audio, String imageUrl) {
        this.vocabularyId = vocabularyId;
        this.studySetId = studySetId;
        this.answer = answer;
        this.meaning = meaning;
        this.wordType = wordType;
        this.audio = audio;
        this.imageUrl = imageUrl;
    }

    public int getVocabularyId() {
        return vocabularyId;
    }

    public void setVocabularyId(int vocabularyId) {
        this.vocabularyId = vocabularyId;
    }

    public int getStudySetId() {
        return studySetId;
    }

    public void setStudySetId(int studySetId) {
        this.studySetId = studySetId;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getWordType() {
        return wordType;
    }

    public void setWordType(String wordType) {
        this.wordType = wordType;
    }

    public String getAudio() {
        return audio;
    }

    public void setAudio(String audio) {
        this.audio = audio;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
