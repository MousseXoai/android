package com.prm392_g1.sneakerhub.repositories;

import android.util.Log;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.prm392_g1.sneakerhub.entities.User;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private static final String DATABASE_URL = "https://sneaker-hub-70299-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private static final String USERS_NODE = "users";

    private DatabaseReference databaseReference;

    public UserRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        databaseReference = database.getReference(USERS_NODE);
    }

    // Interface for callbacks
    public interface UserCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface UserListCallback {
        void onSuccess(List<User> users);
        void onError(String error);
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public void saveUser(User user, UserCallback callback) {
        databaseReference.child(user.id).setValue(user)
            .addOnSuccessListener(aVoid -> callback.onSuccess(user))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getUserById(String userId, UserCallback callback) {
        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                User user = dataSnapshot.getValue(User.class);
                if (user != null) {
                    callback.onSuccess(user);
                } else {
                    callback.onError("User not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void getAllUsers(UserListCallback callback) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<User> users = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        users.add(user);
                    }
                }
                callback.onSuccess(users);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void deleteUser(String userId, UserCallback callback) {
        databaseReference.child(userId).removeValue()
            .addOnSuccessListener(aVoid -> callback.onSuccess(null))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void updateUserBanStatus(String userId, boolean isBanned, UserCallback callback) {
        databaseReference.child(userId).child("is_banned").setValue(isBanned)
            .addOnSuccessListener(aVoid -> callback.onSuccess(null))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public <T> void getChildByKey(String key, String value, Class<T> clazz, DataCallback<T> callback) {
        databaseReference.orderByChild(key).equalTo(value).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (!dataSnapshot.exists()) {
                            Log.d("AuthService", "User not found");
                            Log.d("AuthService", "DataSnapshot: " + dataSnapshot);
                            callback.onError("User not found");
                            return;
                        }

                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            T data = snapshot.getValue(clazz);
                            if (data != null) {
                                Log.d("Firebase", "Data found: " + data);
                                callback.onSuccess(data);
                                return;
                            }
                        }

                        Log.d("Firebase", "Data is null for: " + value);
                        callback.onError("Data is null");
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e("Firebase", "Database error: " + databaseError.getMessage());
                        callback.onError(databaseError.getMessage());
                    }
                });
    }

    public void update(String userId, User user, DataCallback<Void> callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onError("User ID cannot be null or empty");
            return;
        }

        databaseReference.child(userId).setValue(user)
            .addOnSuccessListener(aVoid -> {
                Log.d("UserRepository", "User updated successfully: " + userId);
                callback.onSuccess(null);
            })
            .addOnFailureListener(e -> {
                Log.e("UserRepository", "Error updating user: " + e.getMessage());
                callback.onError(e.getMessage());
            });
    }

    public void checkPhoneNumberExists(String phoneNumber, String excludeUserId, DataCallback<Boolean> callback) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            callback.onError("Phone number cannot be null or empty");
            return;
        }

        databaseReference.orderByChild("phone_number").equalTo(phoneNumber)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    boolean exists = false;

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        User user = snapshot.getValue(User.class);
                        if (user != null && user.id != null) {
                            if (excludeUserId == null || !user.id.equals(excludeUserId)) {
                                exists = true;
                                break;
                            }
                        }
                    }

                    Log.d("UserRepository", "Phone number " + phoneNumber + " exists for another user: " + exists);
                    callback.onSuccess(exists);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e("UserRepository", "Error checking phone number: " + databaseError.getMessage());
                    callback.onError(databaseError.getMessage());
                }
            });
    }

}
