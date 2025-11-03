package com.prm392_g1.sneakerhub.client;
import com.prm392_g1.sneakerhub.entities.request.CallRequest;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
public interface CallApi {
    @POST("v1/call2/callout")
    Call<ResponseBody> makeCall(
            @Header("X-STRINGEE-AUTH") String jwtToken,
            @Body CallRequest request
    );
}
