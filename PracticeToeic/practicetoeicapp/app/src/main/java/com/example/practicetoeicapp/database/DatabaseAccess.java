package com.example.practicetoeicapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;



import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Map;

public class DatabaseAccess {
    private SQLiteOpenHelper openHelper;
    SQLiteDatabase db;
    final  String DATABASE_NAME = "HocNgonNgu.db";
    FirebaseDatabase rootNode; //f_instanse
    DatabaseReference userref; //f_db
    private static DatabaseAccess instance;
    Cursor c= null;
    public String userId;
    Map<String,String> user; // Map lưu dữ liệu dạng String : String --> Hoten: Duc
    Map<String,Long> score; //Firebase sử dụng kiểu Long thay vì Int
    Map<String,Long> role;
    private DatabaseAccess(Context context){
        this.openHelper=new DatabaseOpenHelper(context);

    }

    public  static  DatabaseAccess getInstance(Context context){
        if(instance==null){
            instance = new DatabaseAccess(context);
        }
        return instance;
    }

    public void open(){
        this.db = openHelper.getWritableDatabase();
    }
    public  void close(){
        if(db!=null){
            this.db.close();
        }
    }
    public Boolean insertData(String userId, String lastName, String firstName, String email, String phone, int score, int role)
    {
        db = openHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ID_User",userId);
        contentValues.put("LastName", lastName);
        contentValues.put("FirstName", firstName);
        contentValues.put("Point",score);
        contentValues.put("Email",email);
        contentValues.put("SDT",phone);
        contentValues.put("Role", role);
        long result = db.insert("User",null,contentValues);
        if(result==-1) {
            return false;
        }
        else {
            return true;
        }

    }
    public int getCachedRole() {
        if (userId == null || userId.isEmpty()) {
            return 1;
        }
        db = openHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select * from User where ID_User = ?", new String[]{userId});
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndexOrThrow("Role"));
            }
            return 1;
        } finally {
            cursor.close();
        }
    }

    public Boolean accountExists(String email)
    {
        db = openHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery("Select * from User where Email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;

    }

    public void refreshUser(String userId) {

        db = openHelper.getWritableDatabase();
        rootNode = FirebaseDatabase.getInstance();
        userref = rootNode.getReference("User").child(userId);
        Cursor cursor = db.rawQuery("Select * from User where ID_User = ?", new String[]{userId});
        if(cursor.getCount() >0)
        {
            userref.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    user = (Map<String, String>) dataSnapshot.getValue();
                    score = (Map<String, Long>) dataSnapshot.getValue();
                    role = (Map<String, Long>) dataSnapshot.getValue();
                    if (user == null || score == null || role == null) {
                        return;
                    }
                    db = openHelper.getWritableDatabase();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("LastName", user.get("lastName"));
                    contentValues.put("FirstName", user.get("firstName"));
                    int Point = score.get("point").intValue();
                    contentValues.put("Point", Point);
                    contentValues.put("SDT",user.get("sdt"));
                    int Role = role.get("role").intValue();
                    contentValues.put("Role", Role);
                    db.update("User",contentValues,"ID_User = ?", new String[]{userId});
                }

                @Override
                public void onCancelled(DatabaseError error) {

                }
            });
        }
        else
        {
            rootNode = FirebaseDatabase.getInstance();
            userref = rootNode.getReference("User").child(userId);

            userref.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange( DataSnapshot dataSnapshot) {
                    user = (Map<String, String>) dataSnapshot.getValue();
                    score = (Map<String, Long>) dataSnapshot.getValue();
                    role = (Map<String, Long>) dataSnapshot.getValue();
                    if (user == null || score == null || role == null) {
                        return;
                    }
                    db = openHelper.getWritableDatabase();

                    ContentValues contentValues = new ContentValues();
                    contentValues.put("ID_User",userId);
                    contentValues.put("LastName", user.get("lastName"));
                    contentValues.put("FirstName", user.get("firstName"));
                    int Point = score.get("point").intValue();
                    contentValues.put("Point", Point);
                    contentValues.put("Email",user.get("email"));
                    contentValues.put("SDT",user.get("sdt"));
                    int Role = role.get("role").intValue();
                    contentValues.put("Role", Role);
                    db.insert("User",null,contentValues);
                }

                @Override
                public void onCancelled(DatabaseError error) {

                }
            });
        }
        cursor.close();
    }

    public Boolean updateProfileInfo(String userId, String lastName, String firstName, String phone){
        rootNode = FirebaseDatabase.getInstance();
        userref = rootNode.getReference("User").child(userId);

        userref.child("lastName").setValue(lastName);
        userref.child("firstName").setValue(firstName);
        userref.child("sdt").setValue(phone);


        db = openHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("LastName", lastName);
        contentValues.put("FirstName", firstName);
        contentValues.put("SDT",phone);
        Cursor cursor = db.rawQuery("Select * from User where ID_User = ?", new String[]{userId});
        if(cursor.getCount()>0) {
            long result = db.update("User",contentValues,"ID_User = ?", new String[]{userId});
            cursor.close();
            if(result==-1) {
                return false;
            }
            else {
                return true;
            }
        }
        else {
            cursor.close();
            return  false;
        }
    }

    public void updateAvatar(String userId, String avatarUrl) {
        rootNode = FirebaseDatabase.getInstance();
        userref = rootNode.getReference("User").child(userId);
        userref.child("avatarUrl").setValue(avatarUrl);
    }

    public Boolean updateScore(String userId,int Point, int PointPlus){

        //Cập Nhật User lên FireBase
        rootNode = FirebaseDatabase.getInstance();
        userref = rootNode.getReference("User").child(userId);
        userref.child("point").setValue(Point+PointPlus);
        
        //Cập nhật dữ liệu lên SQLite
        db = openHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("Point", Point + PointPlus);
        Cursor cursor = db.rawQuery("Select * from User where ID_User = ?", new String[]{userId});
        if(cursor.getCount() >0) {
            long result = db.update("User",contentValues,"ID_User = ?", new String[]{userId});
            if(result==-1) {
                return false;
            }
            else {
                return true;
            }
        }
        else {
            return  false;
        }
    }






}
