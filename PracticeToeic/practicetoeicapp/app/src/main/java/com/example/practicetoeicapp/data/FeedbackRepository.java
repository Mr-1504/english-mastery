package com.example.practicetoeicapp.data;

import com.example.practicetoeicapp.BuildConfig;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeedbackRepository {

    public interface SubmitCallback {
        void onSuccess();

        void onError(Exception e);
    }

    private static FeedbackRepository instance;
    private final FirebaseFirestore db;

    private FeedbackRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FeedbackRepository getInstance() {
        if (instance == null) {
            instance = new FeedbackRepository();
        }
        return instance;
    }

    public void submit(String content, List<String> imageUrls, String userName,
                       SubmitCallback callback) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            callback.onError(new IllegalStateException("Please sign in again"));
            return;
        }

        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_NOI_DUNG, content);
        values.put(FirestoreContract.F_HINH_ANH_URLS, new ArrayList<>(imageUrls));
        values.put(FirestoreContract.F_USER_ID, user.getUid());
        values.put(FirestoreContract.F_EMAIL,
                user.getEmail() == null ? "" : user.getEmail());
        values.put(FirestoreContract.F_TEN_NGUOI_GUI,
                userName == null ? "" : userName.trim());
        values.put(FirestoreContract.F_TRANG_THAI, "moi");
        values.put(FirestoreContract.F_APP_VERSION, BuildConfig.VERSION_NAME);
        values.put(FirestoreContract.F_THOI_GIAN, FieldValue.serverTimestamp());

        db.collection(FirestoreContract.COL_FEEDBACK)
                .add(values)
                .addOnSuccessListener(documentReference -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }
}
