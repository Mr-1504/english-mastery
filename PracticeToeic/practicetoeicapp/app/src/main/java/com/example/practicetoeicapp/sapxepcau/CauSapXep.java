package com.example.practicetoeicapp.sapxepcau;

import java.io.Serializable;

public class CauSapXep implements Serializable {
    private int questionId;
    private int studySetId;
    private String answer;
    private  String part1;
    private  String part2;
    private  String part3;
    private  String part4;

    public CauSapXep(int questionId, int studySetId, String answer, String part1, String part2, String part3, String part4) {
        this.questionId = questionId;
        this.studySetId = studySetId;
        answer = answer;
        this.part1 = part1;
        this.part2 = part2;
        this.part3 = part3;
        this.part4 = part4;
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

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        answer = answer;
    }

    public String getPart1() {
        return part1;
    }

    public void setPart1(String part1) {
        this.part1 = part1;
    }

    public String getPart2() {
        return part2;
    }

    public void setPart2(String part2) {
        this.part2 = part2;
    }

    public String getPart3() {
        return part3;
    }

    public void setPart3(String part3) {
        this.part3 = part3;
    }

    public String getPart4() {
        return part4;
    }

    public void setPart4(String part4) {
        this.part4 = part4;
    }
}
