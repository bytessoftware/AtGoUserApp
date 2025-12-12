package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.login;
import static  in.atgo.atgouser.utils.Utiles.isvarification;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityItemDetailsBinding;
import in.atgo.atgouser.databinding.ActivityLoginBinding;
import in.atgo.atgouser.model.LoginUser;
import in.atgo.atgouser.model.OtpRequest;
import in.atgo.atgouser.model.OtpResponse;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.retrofit.Retrofitinstance;
import in.atgo.atgouser.retrofit.UserService;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import in.atgo.atgouser.utils.Utiles;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.onesignal.OneSignal;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements GetResult.MyListener {

    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    String randomNum;
    String message;

    ActivityLoginBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(LoginActivity.this);

        Random random=new Random();
        randomNum = String.format("%04d", random.nextInt(10000));

        message="Dear user your one time password (OTP) is" +" "+randomNum+" "+ "Do not share with anyone Regards Mpluse";

        binding.btnLogin.setOnClickListener(v -> {
            if (validation()) {
                sendOtp();
            }
        });

        binding.btnSign.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SingActivity.class));
            finish();
        });

        binding.txtForgotpassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotActivity.class));
        });
    }
    private void loginUser() {
        custPrograssbar.prograssCreate(LoginActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", binding.edUsername.getText().toString());
            jsonObject.put("password", binding.edPassword.getText().toString());
            jsonObject.put("imei", Utiles.getIMEI(LoginActivity.this));
            JsonParser jsonParser = new JsonParser();

            Call<JsonObject> call = APIClient.getInterface().getLogin((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    public boolean validation() {
        if (binding.edUsername.getText().toString().isEmpty()) {
            binding.edUsername.setError("Enter Mobile No");
            return false;
        }
       /* if (edPassword.getText().toString().isEmpty()) {
            edPassword.setError("Enter Password");
            return false;
        }*/
        return true;
    }
    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            Gson gson = new Gson();
            LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
            Toast.makeText(LoginActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
            if (response.getResult().equals("true")) {
                sessionManager.setUserDetails(response.getUser());
                sessionManager.setBooleanData(login,true);
                OneSignal.sendTag("userId", response.getUser().getId());
                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                finish();
            }
        } catch (Exception e) {
            Log.e("error"," --> "+e.toString());
        }
    }

   public void sendOtp(){

       custPrograssbar.prograssCreate(LoginActivity.this);

       String phoneNumber = binding.edUsername.getText().toString();

       OtpRequest requestBody = new OtpRequest(phoneNumber);

       UserService userService = Retrofitinstance.getRetrofitInstance().create(UserService.class);
       Call<OtpResponse> call = userService.sendOtp(requestBody);


       call.enqueue(new Callback<OtpResponse>() {
           @Override
           public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
               custPrograssbar.closePrograssBar();

               if (response.isSuccessful() && response.body() != null) {

                   OtpResponse otpResponse = response.body();
                   String resCode = otpResponse.getResponseCode();
                   String result = otpResponse.getResult();
                   String msg = otpResponse.getResponseMsg();

                   if (resCode.equals("200") && result.equals("true")){

                       Toast.makeText(LoginActivity.this, "" + msg, Toast.LENGTH_LONG).show();
                       // Assuming you extract the actual OTP code and store it in a variable called 'actualOtp'
                       String actualOtp = "766848"; // Placeholder: Implement parsing here!

                       startActivity(new Intent(LoginActivity.this, VerifyPhoneActivity.class)
                               .putExtra("phone", phoneNumber)
                               .putExtra("code", "+91")
                               .putExtra("OtpCode", msg)
                       );
                       finish();

                   } else {
                       Toast.makeText(LoginActivity.this, "OTP Request Failed: " + msg, Toast.LENGTH_LONG).show();
                   }

               } else {
                   Toast.makeText(LoginActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
               }
           }

           @Override
           public void onFailure(Call<OtpResponse> call, Throwable t) {
               custPrograssbar.closePrograssBar();
               // Handle network errors (no internet, timeout, etc.)
               Toast.makeText(LoginActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
           }
       });
   }
}
