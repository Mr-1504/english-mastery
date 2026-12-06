package com.example.practicetoeicapp.data;

import com.example.practicetoeicapp.bohoctap.BoHocTap;
import com.example.practicetoeicapp.dienkhuyet.CauDienKhuyet;
import com.example.practicetoeicapp.hoctuvung.TuVung;
import com.example.practicetoeicapp.luyennghe.CauLuyenNghe;
import com.example.practicetoeicapp.sapxepcau.CauSapXep;
import com.example.practicetoeicapp.tracnghiem.CauTracNghiem;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionRepository {
    public interface DataCallback<T> {
        void onSuccess(T data);

        void onError(Exception e);
    }

    private static QuestionRepository instance;
    private final FirebaseFirestore db;

    private QuestionRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized QuestionRepository getInstance() {
        if (instance == null) {
            instance = new QuestionRepository();
        }
        return instance;
    }

    public void loadStudySets(DataCallback<List<BoHocTap>> callback) {
        db.collection(FirestoreContract.COL_BO_CAU_HOI)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> callback.onSuccess(toStudySetList(snapshot)))
                .addOnFailureListener(callback::onError);
    }

    public void loadStudySetsWithContent(String contentCollection,
                                         DataCallback<List<BoHocTap>> callback) {
        db.collection(FirestoreContract.COL_BO_CAU_HOI)
                .get(Source.SERVER)
                .addOnSuccessListener(studySetSnapshot -> {
                    List<BoHocTap> studySets = toStudySetList(studySetSnapshot);
                    if (studySets.isEmpty()) {
                        callback.onSuccess(studySets);
                        return;
                    }

                    List<Task<QuerySnapshot>> checks = new ArrayList<>();
                    for (BoHocTap studySet : studySets) {
                        checks.add(db.collection(contentCollection)
                                .whereEqualTo(FirestoreContract.F_ID_BO, studySet.getStudySetId())
                                .limit(1)
                                .get(Source.SERVER));
                    }

                    Tasks.whenAllSuccess(checks).addOnSuccessListener(results -> {
                        List<BoHocTap> result = new ArrayList<>();
                        for (int i = 0; i < studySets.size(); i++) {
                            QuerySnapshot snapshot = (QuerySnapshot) results.get(i);
                            if (snapshot != null && !snapshot.isEmpty()) {
                                result.add(studySets.get(i));
                            }
                        }
                        callback.onSuccess(result);
                    }).addOnFailureListener(callback::onError);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadStudySetById(int studySetId, DataCallback<BoHocTap> callback) {
        loadById(FirestoreContract.COL_BO_CAU_HOI, studySetId,
                document -> toStudySet(document), callback);
    }

    public void createStudySet(String name, DataCallback<Integer> callback) {
        loadStudySets(new DataCallback<List<BoHocTap>>() {
            @Override
            public void onSuccess(List<BoHocTap> data) {
                int maxOrder = 0;
                for (BoHocTap item : data) {
                    if (item.getOrder() > maxOrder) {
                        maxOrder = item.getOrder();
                    }
                }
                final int order = maxOrder + 1;
                reserveId(FirestoreContract.COL_BO_CAU_HOI, new DataCallback<Integer>() {
                    @Override
                    public void onSuccess(Integer id) {
                        Map<String, Object> values = new HashMap<>();
                        values.put(FirestoreContract.F_ID_BO, id);
                        values.put(FirestoreContract.F_STT, order);
                        values.put(FirestoreContract.F_TEN_BO, name);
                        db.collection(FirestoreContract.COL_BO_CAU_HOI)
                                .document(String.valueOf(id))
                                .set(values)
                                .addOnSuccessListener(unused -> callback.onSuccess(id))
                                .addOnFailureListener(callback::onError);
                    }

                    @Override
                    public void onError(Exception e) {
                        callback.onError(e);
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateStudySet(int studySetId, int order, String name, DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_STT, order);
        values.put(FirestoreContract.F_TEN_BO, name);
        db.collection(FirestoreContract.COL_BO_CAU_HOI)
                .document(String.valueOf(studySetId))
                .set(values, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void deleteStudySet(int studySetId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_BO_CAU_HOI, studySetId, callback);
    }

    public void loadMultipleChoice(int studySetId, DataCallback<List<CauTracNghiem>> callback) {
        db.collection(FirestoreContract.COL_TRAC_NGHIEM)
                .whereEqualTo(FirestoreContract.F_ID_BO, studySetId)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<CauTracNghiem> list = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        list.add(toMultipleChoice(document));
                    }
                    Collections.sort(list, (a, b) -> Integer.compare(a.getQuestionId(), b.getQuestionId()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadMultipleChoiceById(int questionId, DataCallback<CauTracNghiem> callback) {
        loadById(FirestoreContract.COL_TRAC_NGHIEM, questionId, document -> toMultipleChoice(document), callback);
    }

    public void createMultipleChoice(int studySetId, String content, String answerA, String answerB,
                                 String answerC, String answerD, String correctAnswer,
                                 DataCallback<Integer> callback) {
        reserveId(FirestoreContract.COL_TRAC_NGHIEM, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer id) {
                Map<String, Object> values = new HashMap<>();
                values.put(FirestoreContract.F_ID_CAU, id);
                values.put(FirestoreContract.F_ID_BO, studySetId);
                values.put(FirestoreContract.F_NOI_DUNG, content);
                values.put(FirestoreContract.F_DAP_AN_A, answerA);
                values.put(FirestoreContract.F_DAP_AN_B, answerB);
                values.put(FirestoreContract.F_DAP_AN_C, answerC);
                values.put(FirestoreContract.F_DAP_AN_D, answerD);
                values.put(FirestoreContract.F_DAP_AN_TRUE, correctAnswer);
                createDocument(FirestoreContract.COL_TRAC_NGHIEM, id, values, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateMultipleChoice(int questionId, int studySetId, String content, String answerA,
                                 String answerB, String answerC, String answerD,
                                 String correctAnswer, DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_CAU, questionId);
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_NOI_DUNG, content);
        values.put(FirestoreContract.F_DAP_AN_A, answerA);
        values.put(FirestoreContract.F_DAP_AN_B, answerB);
        values.put(FirestoreContract.F_DAP_AN_C, answerC);
        values.put(FirestoreContract.F_DAP_AN_D, answerD);
        values.put(FirestoreContract.F_DAP_AN_TRUE, correctAnswer);
        updateDocument(FirestoreContract.COL_TRAC_NGHIEM, questionId, values, callback);
    }

    public void deleteMultipleChoice(int questionId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_TRAC_NGHIEM, questionId, callback);
    }

    public void loadFillBlanks(int studySetId, DataCallback<List<CauDienKhuyet>> callback) {
        db.collection(FirestoreContract.COL_DIEN_KHUYET)
                .whereEqualTo(FirestoreContract.F_ID_BO, studySetId)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<CauDienKhuyet> list = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        list.add(toFillBlank(document));
                    }
                    Collections.sort(list, (a, b) -> Integer.compare(a.getQuestionId(), b.getQuestionId()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadFillBlankById(int questionId, DataCallback<CauDienKhuyet> callback) {
        loadById(FirestoreContract.COL_DIEN_KHUYET, questionId, document -> toFillBlank(document), callback);
    }

    public void createFillBlank(int studySetId, String content, String answer, String hint,
                                 DataCallback<Integer> callback) {
        reserveId(FirestoreContract.COL_DIEN_KHUYET, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer id) {
                Map<String, Object> values = new HashMap<>();
                values.put(FirestoreContract.F_ID_CAU, id);
                values.put(FirestoreContract.F_ID_BO, studySetId);
                values.put(FirestoreContract.F_NOI_DUNG, content);
                values.put(FirestoreContract.F_DAP_AN, answer);
                values.put(FirestoreContract.F_GOI_Y, hint);
                createDocument(FirestoreContract.COL_DIEN_KHUYET, id, values, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateFillBlank(int questionId, int studySetId, String content, String answer,
                                 String hint, DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_CAU, questionId);
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_NOI_DUNG, content);
        values.put(FirestoreContract.F_DAP_AN, answer);
        values.put(FirestoreContract.F_GOI_Y, hint);
        updateDocument(FirestoreContract.COL_DIEN_KHUYET, questionId, values, callback);
    }

    public void deleteFillBlank(int questionId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_DIEN_KHUYET, questionId, callback);
    }

    public void loadSentenceArrangement(int studySetId, DataCallback<List<CauSapXep>> callback) {
        db.collection(FirestoreContract.COL_SAP_XEP_CAU)
                .whereEqualTo(FirestoreContract.F_ID_BO, studySetId)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<CauSapXep> list = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        list.add(toSentenceArrangement(document));
                    }
                    Collections.sort(list, (a, b) -> Integer.compare(a.getQuestionId(), b.getQuestionId()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadSentenceArrangementById(int questionId, DataCallback<CauSapXep> callback) {
        loadById(FirestoreContract.COL_SAP_XEP_CAU, questionId, document -> toSentenceArrangement(document), callback);
    }

    public void createSentenceArrangement(int studySetId, String answer, String part1, String part2,
                                String part3, String part4, DataCallback<Integer> callback) {
        reserveId(FirestoreContract.COL_SAP_XEP_CAU, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer id) {
                Map<String, Object> values = new HashMap<>();
                values.put(FirestoreContract.F_ID_CAU, id);
                values.put(FirestoreContract.F_ID_BO, studySetId);
                values.put(FirestoreContract.F_DAP_AN, answer);
                values.put(FirestoreContract.F_PART_1, part1);
                values.put(FirestoreContract.F_PART_2, part2);
                values.put(FirestoreContract.F_PART_3, part3);
                values.put(FirestoreContract.F_PART_4, part4);
                createDocument(FirestoreContract.COL_SAP_XEP_CAU, id, values, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateSentenceArrangement(int questionId, int studySetId, String answer, String part1,
                                String part2, String part3, String part4,
                                DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_CAU, questionId);
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_DAP_AN, answer);
        values.put(FirestoreContract.F_PART_1, part1);
        values.put(FirestoreContract.F_PART_2, part2);
        values.put(FirestoreContract.F_PART_3, part3);
        values.put(FirestoreContract.F_PART_4, part4);
        updateDocument(FirestoreContract.COL_SAP_XEP_CAU, questionId, values, callback);
    }

    public void deleteSentenceArrangement(int questionId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_SAP_XEP_CAU, questionId, callback);
    }

    public void loadListening(int studySetId, DataCallback<List<CauLuyenNghe>> callback) {
        db.collection(FirestoreContract.COL_LUYEN_NGHE)
                .whereEqualTo(FirestoreContract.F_ID_BO, studySetId)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<CauLuyenNghe> list = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        list.add(toListening(document));
                    }
                    Collections.sort(list, (a, b) -> Integer.compare(a.getLessonId(), b.getLessonId()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadListeningById(int lessonId, DataCallback<CauLuyenNghe> callback) {
        loadById(FirestoreContract.COL_LUYEN_NGHE, lessonId, document -> toListening(document), callback);
    }

    public void createListening(int studySetId, String answerA, String answerB, String answerC,
                                String answerD, String correctAnswer, String imageUrl,
                                String audio, DataCallback<Integer> callback) {
        reserveId(FirestoreContract.COL_LUYEN_NGHE, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer id) {
                Map<String, Object> values = new HashMap<>();
                values.put(FirestoreContract.F_ID_BAI, id);
                values.put(FirestoreContract.F_ID_BO, studySetId);
                values.put(FirestoreContract.F_DAP_AN_A, answerA);
                values.put(FirestoreContract.F_DAP_AN_B, answerB);
                values.put(FirestoreContract.F_DAP_AN_C, answerC);
                values.put(FirestoreContract.F_DAP_AN_D, answerD);
                values.put(FirestoreContract.F_DAP_AN_TRUE, correctAnswer);
                values.put(FirestoreContract.F_HINH_ANH_URL, imageUrl);
                values.put(FirestoreContract.F_AUDIO, audio);
                createDocument(FirestoreContract.COL_LUYEN_NGHE, id, values, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateListening(int lessonId, int studySetId, String answerA, String answerB,
                                String answerC, String answerD, String correctAnswer,
                                String imageUrl, String audio, DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_BAI, lessonId);
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_DAP_AN_A, answerA);
        values.put(FirestoreContract.F_DAP_AN_B, answerB);
        values.put(FirestoreContract.F_DAP_AN_C, answerC);
        values.put(FirestoreContract.F_DAP_AN_D, answerD);
        values.put(FirestoreContract.F_DAP_AN_TRUE, correctAnswer);
        values.put(FirestoreContract.F_HINH_ANH_URL, imageUrl);
        values.put(FirestoreContract.F_AUDIO, audio);
        updateDocument(FirestoreContract.COL_LUYEN_NGHE, lessonId, values, callback);
    }

    public void deleteListening(int lessonId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_LUYEN_NGHE, lessonId, callback);
    }

    public void loadVocabulary(int studySetId, DataCallback<List<TuVung>> callback) {
        db.collection(FirestoreContract.COL_TU_VUNG)
                .whereEqualTo(FirestoreContract.F_ID_BO, studySetId)
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {
                    List<TuVung> list = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        list.add(toVocabulary(document));
                    }
                    Collections.sort(list, (a, b) -> Integer.compare(a.getVocabularyId(), b.getVocabularyId()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onError);
    }

    public void loadVocabularyById(int vocabularyId, DataCallback<TuVung> callback) {
        loadById(FirestoreContract.COL_TU_VUNG, vocabularyId, document -> toVocabulary(document), callback);
    }

    public void createVocabulary(int studySetId, String answer, String meaning, String wordType,
                             String audio, String imageUrl, DataCallback<Integer> callback) {
        reserveId(FirestoreContract.COL_TU_VUNG, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer id) {
                Map<String, Object> values = new HashMap<>();
                values.put(FirestoreContract.F_ID_TU, id);
                values.put(FirestoreContract.F_ID_BO, studySetId);
                values.put(FirestoreContract.F_DAP_AN, answer);
                values.put(FirestoreContract.F_DICH_NGHIA, meaning);
                values.put(FirestoreContract.F_LOAI_TU, wordType);
                values.put(FirestoreContract.F_AUDIO, audio);
                values.put(FirestoreContract.F_ANH_URL, imageUrl);
                createDocument(FirestoreContract.COL_TU_VUNG, id, values, callback);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void updateVocabulary(int vocabularyId, int studySetId, String answer, String meaning,
                             String wordType, String audio, String imageUrl,
                             DataCallback<Void> callback) {
        Map<String, Object> values = new HashMap<>();
        values.put(FirestoreContract.F_ID_TU, vocabularyId);
        values.put(FirestoreContract.F_ID_BO, studySetId);
        values.put(FirestoreContract.F_DAP_AN, answer);
        values.put(FirestoreContract.F_DICH_NGHIA, meaning);
        values.put(FirestoreContract.F_LOAI_TU, wordType);
        values.put(FirestoreContract.F_AUDIO, audio);
        values.put(FirestoreContract.F_ANH_URL, imageUrl);
        updateDocument(FirestoreContract.COL_TU_VUNG, vocabularyId, values, callback);
    }

    public void deleteVocabulary(int vocabularyId, DataCallback<Void> callback) {
        deleteDocument(FirestoreContract.COL_TU_VUNG, vocabularyId, callback);
    }

    private void reserveId(String counterField, DataCallback<Integer> callback) {
        DocumentReference counter = db.collection(FirestoreContract.COL_META)
                .document(FirestoreContract.DOC_COUNTERS);
        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(counter);
            long current = 0;
            if (snapshot.exists()) {
                Long value = snapshot.getLong(counterField);
                if (value != null) {
                    current = value;
                }
            }
            long next = current + 1;
            Map<String, Object> values = new HashMap<>();
            values.put(counterField, next);
            transaction.set(counter, values, SetOptions.merge());
            return next;
        }).addOnSuccessListener(value -> callback.onSuccess(value.intValue()))
                .addOnFailureListener(callback::onError);
    }

    private void createDocument(String collection, int id, Map<String, Object> values,
                                DataCallback<Integer> callback) {
        db.collection(collection)
                .document(String.valueOf(id))
                .set(values)
                .addOnSuccessListener(unused -> callback.onSuccess(id))
                .addOnFailureListener(callback::onError);
    }

    private void updateDocument(String collection, int id, Map<String, Object> values,
                                DataCallback<Void> callback) {
        db.collection(collection)
                .document(String.valueOf(id))
                .set(values, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    private void deleteDocument(String collection, int id, DataCallback<Void> callback) {
        db.collection(collection)
                .document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    private interface DocumentMapper<T> {
        T map(DocumentSnapshot document);
    }

    private <T> void loadById(String collection, int id, DocumentMapper<T> mapper,
                              DataCallback<T> callback) {
        db.collection(collection)
                .document(String.valueOf(id))
                .get(Source.SERVER)
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        callback.onSuccess(mapper.map(document));
                    } else {
                        callback.onError(new IllegalStateException("Document not found"));
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    private List<BoHocTap> toStudySetList(QuerySnapshot snapshot) {
        List<BoHocTap> list = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            list.add(toStudySet(document));
        }
        Collections.sort(list, (a, b) -> Integer.compare(a.getOrder(), b.getOrder()));
        return list;
    }

    private BoHocTap toStudySet(DocumentSnapshot document) {
        return new BoHocTap(
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asInt(document.get(FirestoreContract.F_STT)),
                asString(document.get(FirestoreContract.F_TEN_BO)));
    }

    private CauTracNghiem toMultipleChoice(DocumentSnapshot document) {
        return new CauTracNghiem(
                asInt(document.get(FirestoreContract.F_ID_CAU)),
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asString(document.get(FirestoreContract.F_NOI_DUNG)),
                asString(document.get(FirestoreContract.F_DAP_AN_A)),
                asString(document.get(FirestoreContract.F_DAP_AN_B)),
                asString(document.get(FirestoreContract.F_DAP_AN_C)),
                asString(document.get(FirestoreContract.F_DAP_AN_D)),
                asString(document.get(FirestoreContract.F_DAP_AN_TRUE)));
    }

    private CauDienKhuyet toFillBlank(DocumentSnapshot document) {
        return new CauDienKhuyet(
                asInt(document.get(FirestoreContract.F_ID_CAU)),
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asString(document.get(FirestoreContract.F_NOI_DUNG)),
                asString(document.get(FirestoreContract.F_DAP_AN)),
                asString(document.get(FirestoreContract.F_GOI_Y)));
    }

    private CauSapXep toSentenceArrangement(DocumentSnapshot document) {
        return new CauSapXep(
                asInt(document.get(FirestoreContract.F_ID_CAU)),
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asString(document.get(FirestoreContract.F_DAP_AN)),
                asString(document.get(FirestoreContract.F_PART_1)),
                asString(document.get(FirestoreContract.F_PART_2)),
                asString(document.get(FirestoreContract.F_PART_3)),
                asString(document.get(FirestoreContract.F_PART_4)));
    }

    private CauLuyenNghe toListening(DocumentSnapshot document) {
        return new CauLuyenNghe(
                asInt(document.get(FirestoreContract.F_ID_BAI)),
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asString(document.get(FirestoreContract.F_DAP_AN_A)),
                asString(document.get(FirestoreContract.F_DAP_AN_B)),
                asString(document.get(FirestoreContract.F_DAP_AN_C)),
                asString(document.get(FirestoreContract.F_DAP_AN_D)),
                asString(document.get(FirestoreContract.F_DAP_AN_TRUE)),
                asString(document.get(FirestoreContract.F_HINH_ANH_URL)),
                asString(document.get(FirestoreContract.F_AUDIO)));
    }

    private TuVung toVocabulary(DocumentSnapshot document) {
        return new TuVung(
                asInt(document.get(FirestoreContract.F_ID_TU)),
                asInt(document.get(FirestoreContract.F_ID_BO)),
                asString(document.get(FirestoreContract.F_DAP_AN)),
                asString(document.get(FirestoreContract.F_DICH_NGHIA)),
                asString(document.get(FirestoreContract.F_LOAI_TU)),
                asString(document.get(FirestoreContract.F_AUDIO)),
                asString(document.get(FirestoreContract.F_ANH_URL)));
    }

    private static int asInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
