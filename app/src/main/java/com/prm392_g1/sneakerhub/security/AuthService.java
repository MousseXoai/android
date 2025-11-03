package com.prm392_g1.sneakerhub.security;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.constraintlayout.motion.utils.ViewSpline;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.entities.UserRole;
import com.prm392_g1.sneakerhub.enums.RoleEnum;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.repositories.UserRoleRepository;

import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class AuthService {
    private static final String JWT_SECRET = "quanuirhfehvh78222h3fh2398fhfwgeffu2378fh82h8723hf9wevub8w"; // Khóa bí mật để mã hóa JWT
    private static final String PREF_NAME = "Authentication"; // Tên của SharedPreferences nơi lưu trữ token
    private static final String KEY_FIREBASE_PHONE = "phone_number"; // Chìa khóa dùng để truy vấn theo số điện thoại người dùng
    private final Context context; // Context của ứng dụng
    private final UserRepository userRepository; // Repository để tương tác với dữ liệu người dùng
    private final UserRoleRepository userRoleRepository; // Repository để lấy thông tin vai trò người dùng

    public AuthService(Context context) {
        this.context = context;
        this.userRepository = new UserRepository();
        this.userRoleRepository = new UserRoleRepository();
    }

    // Interface callback để xử lý kết quả xác thực
    public interface AuthCallback {
        void onSuccess(Boolean isAdmin); // Khi xác thực thành công, trả về thông tin về quyền admin
        void onError(String error); // Khi có lỗi xảy ra
    }

    // Phương thức xác thực người dùng với số điện thoại và mật khẩu
    public void authenticate(String phone, String password, AuthCallback callback) {
        // Tìm người dùng theo số điện thoại trong Firebase
        userRepository.getChildByKey(KEY_FIREBASE_PHONE, phone, User.class, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                // Kiểm tra mật khẩu người dùng thông qua BCrypt
                BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPassword());

                if(user.is_banned){
                    callback.onError("User was banned"); // Kiểm tra xem người dùng có bị cấm hay không
                }

                if (result.verified) {
                    // Lấy vai trò của người dùng
                    userRoleRepository.getUserRolesByUserId(user.id, new UserRoleRepository.UserRoleListCallback() {
                        @Override
                        public void onSuccess(List<UserRole> userRoles) {
                            // Xác định vai trò của người dùng và tạo JWT token
                            String role = userRoles.get(0).getRole_type();
                            String email = user.email;
                            Boolean isAdmin = role.equals(RoleEnum.ADMIN.getValue());

                            // Tạo token JWT
                            String jwt = JWT.create()
                                    .withClaim("phone", phone) // Thêm số điện thoại vào claim
                                    .withClaim("role", role)   // Thêm vai trò vào claim
                                    .withClaim("email", email) // Thêm email vào claim
                                    .withIssuedAt(new Date())  // Thời gian phát hành token
                                    .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // Hạn sử dụng của token là 1 ngày
                                    .sign(Algorithm.HMAC256(JWT_SECRET)); // Mã hóa token với khóa bí mật

                            saveToken(jwt); // Lưu token vào SharedPreferences
                            Log.d("AuthService", "Login success, token saved: " + jwt);
                            callback.onSuccess(isAdmin); // Trả kết quả thành công cho callback
                        }

                        @Override
                        public void onError(String error) {
                            callback.onError("Get role failed: " + error); // Lỗi khi lấy vai trò người dùng
                        }
                    });
                } else {
                    callback.onError("Incorrect phone or password"); // Mật khẩu không đúng
                }
            }

            @Override
            public void onError(String message) {
                callback.onError("Incorrect phone or password"); // Lỗi khi tìm người dùng
            }
        });
    }

    // Lưu token JWT vào SharedPreferences
    private void saveToken(String token) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString("Bearer ", token).apply(); // Lưu token vào SharedPreferences
    }

    // Lấy token đã lưu trong SharedPreferences
    public String getSavedToken() {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getString("Bearer ", null); // Lấy token từ SharedPreferences
    }

    // Đăng xuất (xóa token khỏi SharedPreferences)
    public void logout() {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().remove("Bearer ").apply(); // Xóa token khỏi SharedPreferences
    }

    // Kiểm tra xem người dùng đã đăng nhập hay chưa (dựa vào token)
    public boolean isLoggedIn() {
        String token = getSavedToken();
        if (token == null) return false; // Nếu không có token thì người dùng chưa đăng nhập

        try {
            Algorithm algorithm = Algorithm.HMAC256(JWT_SECRET); // Tạo thuật toán xác thực token
            JWTVerifier verifier = JWT.require(algorithm).build(); // Tạo JWTVerifier
            DecodedJWT jwt = verifier.verify(token); // Xác minh token

            return jwt.getExpiresAt().after(new Date()); // Kiểm tra xem token còn hiệu lực không
        } catch (Exception e) {
            return false; // Lỗi xác minh token (token không hợp lệ)
        }
    }

    // Lấy số điện thoại từ token
    public String getPhoneFromToken() {
        String token = getSavedToken();
        if (token == null) return null; // Nếu không có token thì trả về null

        try {
            Algorithm algorithm = Algorithm.HMAC256(JWT_SECRET); // Tạo thuật toán xác thực token
            JWTVerifier verifier = JWT.require(algorithm).build(); // Tạo JWTVerifier
            DecodedJWT jwt = verifier.verify(token); // Xác minh token

            return jwt.getClaim("phone").asString(); // Lấy số điện thoại từ claim của token
        } catch (Exception e) {
            return null; // Nếu có lỗi thì trả về null
        }
    }

    // Lấy vai trò người dùng từ token
    public String getRoleFromToken() {
        String token = getSavedToken();
        if (token == null) return null; // Nếu không có token thì trả về null

        try {
            Algorithm algorithm = Algorithm.HMAC256(JWT_SECRET); // Tạo thuật toán xác thực token
            JWTVerifier verifier = JWT.require(algorithm).build(); // Tạo JWTVerifier
            DecodedJWT jwt = verifier.verify(token); // Xác minh token

            return jwt.getClaim("role").asString(); // Lấy vai trò người dùng từ claim của token
        } catch (Exception e) {
            return null; // Nếu có lỗi thì trả về null
        }
    }

    // Kiểm tra xem người dùng có phải là Admin không
    public boolean isUserAdmin() {
        String role = getRoleFromToken(); // Lấy vai trò từ token
        return role != null && role.equals(RoleEnum.ADMIN.getValue()); // Kiểm tra nếu vai trò là Admin
    }

    // Cập nhật mật khẩu của người dùng theo số điện thoại
    public void updatePasswordByPhone(String phone, String hashedPassword, Consumer<Boolean> callback) {
        userRepository.getChildByKey(KEY_FIREBASE_PHONE, phone, User.class, new UserRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user.id == null || user.id.isEmpty()) {
                    callback.accept(false); // Nếu không tìm thấy người dùng, trả về false
                    return;
                }

                user.setPassword(hashedPassword); // Cập nhật mật khẩu mới cho người dùng

                // Cập nhật người dùng trong cơ sở dữ liệu
                userRepository.update(user.id, user, new UserRepository.DataCallback<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.accept(true); // Cập nhật thành công
                    }

                    @Override
                    public void onError(String message) {
                        callback.accept(false); // Lỗi khi cập nhật
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.accept(false); // Lỗi khi tìm người dùng
            }
        });
    }

}
