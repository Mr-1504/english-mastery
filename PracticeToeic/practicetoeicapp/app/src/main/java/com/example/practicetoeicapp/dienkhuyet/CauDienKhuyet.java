package com.example.practicetoeicapp.dienkhuyet;

import java.io.Serializable;

public class CauDienKhuyet implements Serializable {
    private int questionId;
    private int studySetId;
    private String content;
    private String answer;
    private String hint;

    public CauDienKhuyet(int questionId, int studySetId, String content, String answer, String hint) {
        this.questionId = questionId;
        this.studySetId = studySetId;
        this.content = content;
        this.answer = answer;
        this.hint = hint;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public int getStudySetId() {
        return studySetId;
    }

    public void setStudySetId(int studySetId) {
        this.studySetId = studySetId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }
}
