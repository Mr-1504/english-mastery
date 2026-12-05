package com.example.practicetoeicapp.database;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Database {
    public static SQLiteDatabase initDatabase(Activity activity, String databaseName){
        try {
            String outFileName = activity.getApplicationInfo().dataDir + "/ /" + databaseName;
            Log.e("Huynh_outFileName",outFileName);
            File f = new File(outFileName);
            if(!f.exists()) {
                InputStream e = activity.getAssets().open(databaseName);
                File folder = new File(activity.getApplicationInfo().dataDir + "/databases/");
                if (!folder.exists()) {
                    folder.mkdir();
                }
                FileOutputStream myOutput = new FileOutputStream(outFileName);
                byte[] buffer = new byte[1024];

                int length;
                while ((length = e.read(buffer)) > 0) {
                    myOutput.write(buffer, 0, length);
                }

                myOutput.flush();
                myOutput.close();
                e.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        SQLiteDatabase db = activity.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null);
        migrateUserTable(db);
        return db;
    }

    static void migrateUserTable(SQLiteDatabase db) {
        if (!hasColumn(db, "User", "LastName") || !hasColumn(db, "User", "FirstName")
                || !hasColumn(db, "User", "ID_User")) {
            db.execSQL("DROP TABLE IF EXISTS User");
            db.execSQL("CREATE TABLE User ("
                    + "ID_User TEXT NOT NULL PRIMARY KEY,"
                    + "LastName TEXT NOT NULL,"
                    + "FirstName TEXT NOT NULL,"
                    + "Point INTEGER NOT NULL,"
                    + "Email TEXT NOT NULL,"
                    + "SDT TEXT NOT NULL,"
                    + "Role INTEGER NOT NULL)");
        }
    }

    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        try {
            int nameIndex = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (column.equalsIgnoreCase(cursor.getString(nameIndex))) {
                    return true;
                }
            }
            return false;
        } finally {
            cursor.close();
        }
    }
}
