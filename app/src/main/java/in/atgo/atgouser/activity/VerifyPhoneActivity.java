package in.atgo.atgouser.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityOtpBinding;
import in.atgo.atgouser.databinding.ActivityTramsAndConditionBinding;
import in.atgo.atgouser.model.LoginUser;
import in.atgo.atgouser.model.OtpRequest;
import in.atgo.atgouser.model.OtpResponse;
import in.atgo.atgouser.model.RestResponse;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.retrofit.Retrofitinstance;
import in.atgo.atgouser.retrofit.UserService;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import in.atgo.atgouser.utils.Utiles;
import com.google.android.gms.tasks.TaskExecutors;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.onesignal.OneSignal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyPhoneActivity extends AppCompatActivity implements GetResult.MyListener  {
    private String verificationId;
   // private FirebaseAuth mAuth;

    //implements GetResult.MyListener
    String phonenumber;
    String phonecode;
    String random;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;

    ActivityOtpBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(VerifyPhoneActivity.this);
        custPrograssbar = new CustPrograssbar();
        if (Utiles.isvarification == 2) {
            user = (User) getIntent().getSerializableExtra("user");
        } else {
            user = sessionManager.getUserDetails();
        }
       // mAuth = FirebaseAuth.getInstance();
        phonenumber = getIntent().getStringExtra("phone");
        phonecode = getIntent().getStringExtra("code");
        random=getIntent().getStringExtra("OtpCode");
//        sendVerificationCode(phonecode + phonenumber);
        binding.txtMob.setText("We have sent you an SMS on " + phonecode + " " + phonenumber + "\n with 6 digit verification code");
        try {
            new CountDownTimer(60000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished);
                    binding.btnTimer.setText(seconds + " Secound Wait");
                }

                @Override
                public void onFinish() {
                    binding.btnReenter.setVisibility(View.VISIBLE);
                    binding.btnTimer.setVisibility(View.GONE);
                }
            }.start();
        } catch (Exception e) {
            e.printStackTrace();
        }

        binding.btnSend.setOnClickListener(v -> {
            if (validation()) {
                loginUser();
            }
        });

        binding.btnReenter.setOnClickListener(v -> {
            sendOtp();
            binding.btnReenter.setVisibility(View.GONE);
            binding.btnTimer.setVisibility(View.VISIBLE);

            try {
                new CountDownTimer(60000, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished);
                        binding.btnTimer.setText(seconds + " Secound Wait");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnReenter.setVisibility(View.VISIBLE);
                        binding.btnTimer.setVisibility(View.GONE);
                    }
                }.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void verifyCode(String code) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        //signInWithCredential(credential);
    }

    private void loginUser() {
        custPrograssbar.prograssCreate(VerifyPhoneActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", phonenumber);
            jsonObject.put("otp", binding.edOtp1.getText());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().verifyLogin((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "3");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void sendVerificationCode(String number) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                number,
                60,
                TimeUnit.SECONDS,
                this,
                mCallBack
        );
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        @Override
        public void onCodeSent(String s, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(s, forceResendingToken);
            verificationId = s;
        }

        @Override
        public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
            String code = phoneAuthCredential.getSmsCode();
            if (code != null) {
                binding.edOtp1.setText(""+code);
              /*  edOtp1.setText("" + code.substring(0, 1));
                edOtp2.setText("" + code.substring(1, 2));
                edOtp3.setText("" + code.substring(2, 3));
                edOtp4.setText("" + code.substring(3, 4));
                edOtp5.setText("" + code.substring(4, 5));
                edOtp6.setText("" + code.substring(5, 6));*/
                verifyCode(code);
            }
        }
        @Override
        public void onVerificationFailed(FirebaseException e) {
      /*      User user1 = new User();
            user1.setId("0");
            user1.setName("User");
            user1.setEmail("helloatgo@gmail.com");
            user1.setMobile("+91 9415778282");
            sessionManager.setUserDetails( user1);*/
            Toast.makeText(VerifyPhoneActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    };

    private void createUser() {
        custPrograssbar.prograssCreate(VerifyPhoneActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("name", user.getName());
            jsonObject.put("email", user.getEmail());
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("ccode", user.getCcode());
            jsonObject.put("password", "");
//            jsonObject.put("refercode", user.getRcode());
            jsonObject.put("imei", Utiles.getIMEI(VerifyPhoneActivity.this));
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getRegister((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void updateUser() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("name", user.getName());
            jsonObject.put("email", user.getEmail());
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("ccode", user.getCcode());
            jsonObject.put("password", user.getPassword());
            jsonObject.put("imei", Utiles.getIMEI(VerifyPhoneActivity.this));
            JsonParser jsonParser = new JsonParser();
         /*   Call<JsonObject> call = APIClient.getInterface().updateProfile((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");*/
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            Log.e("response", "--->" + result);
            custPrograssbar.closePrograssBar();
            Gson gson1 = new Gson();
            RestResponse responsee = gson1.fromJson(result.toString(), RestResponse.class);

            if (responsee.getResponseCode().equals("200")) {
                if (callNo.equalsIgnoreCase("1")) {
                    Utiles.isvarification = -1;
                    Gson gson = new Gson();
                    RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                    Toast.makeText(VerifyPhoneActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                    if (response.getResult().equals("true")) {
                        startActivity(new Intent(VerifyPhoneActivity.this, LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        finish();
                    }
                } else if (callNo.equalsIgnoreCase("2")) {
                    Utiles.isvarification = -1;
                    Gson gson = new Gson();
                    LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                    Toast.makeText(VerifyPhoneActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                    if (response.getResult().equals("true")) {
                        sessionManager.setUserDetails( response.getUser());
                        startActivity(new Intent(VerifyPhoneActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        finish();
                    }
                }
                else if(callNo.equalsIgnoreCase("3")){
                    custPrograssbar.closePrograssBar();
                    Utiles.isvarification = -1;
                    Gson gson = new Gson();
                    LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                    if (response.getResult().equals("true")) {

//                        if (binding.edOtp1.getText().toString().equals(random)){
//                            Toast.makeText(this, "Otp Verified", Toast.LENGTH_SHORT).show();
                            sessionManager.setUserDetails(response.getUser());
                            sessionManager.setBooleanData(SessionManager.login,true);
//                            OneSignal.sendTag("userId", response.getUser().getId());
                            startActivity(new Intent(VerifyPhoneActivity.this, HomeActivity.class));
                            finish();

                      /*  }else {
                            Toast.makeText(this, "Enter Valid Otp", Toast.LENGTH_SHORT).show();
                        }*/

                        //Toast.makeText(VerifyPhoneActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();

                        // startActivity(new Intent(VerifyPhoneActivity.this, HomeActivity.class));
                        //finish();
                    }
                    else {
                        startActivity(new Intent(VerifyPhoneActivity.this, SingActivity.class).
                                putExtra("phone", phonenumber));
                        finish();
//                        Toast.makeText(VerifyPhoneActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                        finish();

                    }
                }
            } else{
                startActivity(new Intent(VerifyPhoneActivity.this, SingActivity.class).
                        putExtra("phone", phonenumber));
                finish();
                Toast.makeText(this, responsee.getResponseMsg(), Toast.LENGTH_SHORT).show();
            }



        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean validation() {

        if (binding.edOtp1.getText().toString().isEmpty()) {
            binding.edOtp1.setError("");
            return false;
        }

        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        /*startActivity(new Intent(VerifyPhoneActivity.this, SingActivity.class).putExtra("phone", phonenumber));
        finish();
*/
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        startActivity(new Intent(VerifyPhoneActivity.this, LoginActivity.class).putExtra("phone", phonenumber));
        finish();
    }

    public void sendOtp(){
        custPrograssbar.prograssCreate(VerifyPhoneActivity.this);

        String phoneNumber = phonenumber;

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

                        Toast.makeText(VerifyPhoneActivity.this, "" + msg, Toast.LENGTH_LONG).show();
                        // Assuming you extract the actual OTP code and store it in a variable called 'actualOtp'
                        String actualOtp = "766848"; // Placeholder: Implement parsing here!

                      /*  startActivity(new Intent(VerifyPhoneActivity.this, VerifyPhoneActivity.class)
                                .putExtra("phone", phoneNumber)
                                .putExtra("code", "+91")
                                .putExtra("OtpCode", msg)
                        );
                        finish();*/

                    } else {
                        Toast.makeText(VerifyPhoneActivity.this, "OTP Request Failed: " + msg, Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(VerifyPhoneActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                custPrograssbar.closePrograssBar();
                // Handle network errors (no internet, timeout, etc.)
                Toast.makeText(VerifyPhoneActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
