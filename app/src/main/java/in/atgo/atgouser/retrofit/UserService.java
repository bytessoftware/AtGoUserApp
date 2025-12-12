package in.atgo.atgouser.retrofit;


import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;

import in.atgo.atgouser.model.OtpRequest;
import in.atgo.atgouser.model.OtpResponse;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface UserService {

    @POST(APIClient.APPEND_URL + "cat.php")
    Call<JsonObject> getCat(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "subcategory.php")
    Call<JsonObject> getSubcategory(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "product.php")
    Call<JsonObject> getGetProduct(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "home.php")
    Call<JsonObject> getHome(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "loginotp.php")
    Call<JsonObject> getLogin(@Body JsonObject object);
    @POST(APIClient.APPEND_URL + "verify_otp.php")
    Call<JsonObject> verifyLogin(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "forgot.php")
    Call<JsonObject> getForgot(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "pinmatch.php")
    Call<JsonObject> getPinmatch(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "register.php")
    Call<JsonObject> getRegister(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "timeslot.php")
    Call<JsonObject> getTimeslot(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "paymentgateway.php")
    Call<JsonObject> getpaymentgateway(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "search.php")
    Call<JsonObject> getSearch(@Body JsonObject object);

  /*  @POST(APIClient.APPEND_URL + "profile.php")
    Call<JsonObject> updateProfile(@Body JsonObject object);*/

    @Multipart
    @POST(APIClient.APPEND_URL + "profile.php")
    Call<JsonObject> updateProfile(
            @Part("uid") RequestBody uid,
            @Part("name") RequestBody name,
            @Part("email") RequestBody email,
            @Part("mobile") RequestBody mobile,
            @Part("ccode") RequestBody ccode,
            @Part("imei") RequestBody imei,
            @Part("password") RequestBody password,
            @Part MultipartBody.Part photo
    );

    @POST(APIClient.APPEND_URL + "delete_profile.php")
    Call<JsonObject> deleteProfile(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "order.php")
    Call<JsonObject> order(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "history.php")
    Call<JsonObject> getHistory(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "plist.php")
    Call<JsonObject> getPlist(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "feed.php")
    Call<JsonObject> sendFeed(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "rate.php")
    Call<JsonObject> rates(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "status.php")
    Call<JsonObject> getStatus(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "noti.php")
    Call<JsonObject> getNoti(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "notiset.php")
    Call<JsonObject> getNotiSet(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "ocancle.php")
    Call<JsonObject> getOdercancle(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "area.php")
    Call<JsonObject> getArea(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "pincode.php")
    Call<JsonObject> getPinCode(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "code.php")
    Call<JsonObject> getCode(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "n_read.php")
    Call<JsonObject> readNoti(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "alist.php")
    Call<JsonObject> getAddress(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "add_del.php")
    Call<JsonObject> deleteAddress(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "address.php")
    Call<JsonObject> updateAddress(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "couponlist.php")
    Call<JsonObject> getCoupuns(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "check_coupon.php")
    Call<JsonObject> checkCoupun(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "related.php")
    Call<JsonObject> related(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "wallet_up.php")
    Call<JsonObject> walletUpdate(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "getdata.php")
    Call<JsonObject> getDta(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "wallet_report.php")
    Call<JsonObject> getHistry(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "offerslider.php")
    Call<JsonObject> offerSlider(@Body JsonObject object);

    @POST(APIClient.APPEND_URL + "notices.php")
    Call<JsonObject> notices(@Body JsonObject object);

    @GET("v2/sendSMS")
    Call<JsonArray> SendSms(
            @Query("username") String username,
            @Query("message") String message,
            @Query("sendername") String sendername,
            @Query("smstype") String smstype,
            @Query("numbers") String numbers,
            @Query("apikey") String apikey,
            @Query("peid") String peid,
            @Query("templateid") String templateid
    );

    @POST(APIClient.APPEND_URL+"login_otp.php") // Your new endpoint path
    Call<OtpResponse> sendOtp(
            @Body OtpRequest requestBody // Use the Request Model and the @Body annotation
    );
}
