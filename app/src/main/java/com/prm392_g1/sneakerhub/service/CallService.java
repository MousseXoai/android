package com.prm392_g1.sneakerhub.service;

import android.util.Log;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.prm392_g1.sneakerhub.entities.request.CallRequest;
import com.prm392_g1.sneakerhub.client.CallApi;
import com.prm392_g1.sneakerhub.client.ApiClient;

import java.util.Collections;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallService {
    public void makeCall(String jwtToken, String customerPhone, String otp) {
        CallRequest.From from = new CallRequest.From("external", "842871010764", "STRINGEE_NUMBER");
        CallRequest.To to = new CallRequest.To("external", customerPhone, "TO_NUMBER");
        CallRequest.Action action = new CallRequest.Action("talk",
                "Xin chào, mã OTP của bạn là: ." + otp.replaceAll("", ", ").trim() + "Xin nhắc lại, mã OTP của bạn là:  " + otp.replaceAll("", ", ").trim());

        CallRequest request = new CallRequest(
                from,
                Collections.singletonList(to),
                "https://example.com/answerurl",
                Collections.singletonList(action)
        );

        CallApi api = ApiClient.getClient().create(CallApi.class);
        api.makeCall(jwtToken, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("Stringee", "Call success: " + response.message());
                } else {
                    Log.e("Stringee", "Call failed: " + response.code() + " - " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("Stringee", "Call error: " + t.getMessage());
            }
        });
    }

    public static String generateCallJwt() {
        String apiKeySid = "SK.0.s9QtFwp3NmoJeYB9K3QgzZ8GU3NxMG5f";
        String apiKeySecret = "NlJvSVNrd0VETlQxbVRJY1owcGdDUFpDekdzYk56Sg==";

        Algorithm algorithm = Algorithm.HMAC256(apiKeySecret);

        String token = JWT.create()
                .withHeader(Map.of(
                        "typ", "JWT",
                        "alg", "HS256",
                        "cty", "stringee-api;v=1"
                ))
                .withJWTId("1")
                .withIssuer(apiKeySid)
                .withClaim("rest_api", true)
                .sign(algorithm);

        return token;
    }
}
