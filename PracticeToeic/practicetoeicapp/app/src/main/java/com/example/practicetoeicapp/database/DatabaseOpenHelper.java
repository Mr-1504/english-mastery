package com.example.practicetoeicapp.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.readystatesoftware.sqliteasset.SQLiteAssetHelper;


public class DatabaseOpenHelper extends SQLiteAssetHelper {
    public  static final  String DBNAME = "HocNgonNgu.db";
    public  static final  int DBVERSION = 2;

    public DatabaseOpenHelper(@Nullable Context context) {
        super(context, DBNAME, null,DBVERSION);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        Database.migrateUserTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Database.migrateUserTable(db);
    }

}
