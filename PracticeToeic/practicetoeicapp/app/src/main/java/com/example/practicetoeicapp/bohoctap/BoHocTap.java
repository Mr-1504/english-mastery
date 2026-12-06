package com.example.practicetoeicapp.bohoctap;


import java.io.Serializable;

public class BoHocTap implements Serializable {
    private int studySetId;
    private int order;
    private String name;

    public BoHocTap() {

    }
    public BoHocTap(int studySetId, int order, String name) {
        this.studySetId = studySetId;
        this.order = order;
        name = name;
    }

    public int getStudySetId() {
        return studySetId;
    }

    public void setStudySetId(int studySetId) {
        this.studySetId = studySetId;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        name = name;
    }
}
