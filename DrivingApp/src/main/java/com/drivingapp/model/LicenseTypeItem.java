package com.drivingapp.model;

public class LicenseTypeItem {
    private int id;
    private String code;
    private String name;

    public LicenseTypeItem(int id, String code) {
        this.id = id;
        this.code = code;
    }

    public LicenseTypeItem(int id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name != null ? code + " - " + name : code;
    }
} 