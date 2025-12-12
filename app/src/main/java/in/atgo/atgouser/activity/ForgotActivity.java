package in.atgo.atgouser.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityFeedBackBinding;
import in.atgo.atgouser.databinding.ActivityForgotBinding;
import in.atgo.atgouser.model.CCode;
import in.atgo.atgouser.model.Contry;
import in.atgo.atgouser.model.OtpRequest;
import in.atgo.atgouser.model.OtpResponse;
import in.atgo.atgouser.model.RestResponse;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.retrofit.Retrofitinstance;
import in.atgo.atgouser.retrofit.UserService;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


import in.atgo.atgouser.utils.Utiles;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotActivity extends AppCompatActivity implements GetResult.MyListener {
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    List<CCode> cCodes = new ArrayList<>();
    String codeSelect;

    ActivityForgotBinding binding;
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {// app icon in action bar clicked; go home
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        custPrograssbar = new CustPrograssbar();
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        sessionManager = new SessionManager(ForgotActivity.this);

        getCode();
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e("tem", parent.toString());
            }
        });

        binding.btnSend.setOnClickListener(v -> {
            if (v.getId() == R.id.btn_send) {
//                forgotPassword();
                sendOtp();
            }
        });
    }

    private void getCode() {
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getCode((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");
    }

    public boolean validation() {
        if (binding.edMobile.getText().toString().isEmpty()) {
            binding.edMobile.setError("Enter Mobile");
            return false;
        }
        return true;
    }

    private void forgotPassword() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", binding.edMobile.getText().toString());
            jsonObject.put("ccode", codeSelect);
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getForgot((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
            custPrograssbar.prograssCreate(ForgotActivity.this);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                if (response.getResult().equals("true")) {
                    Utiles.isvarification = 0;
                    startActivity(new Intent(ForgotActivity.this, VerifyPhoneActivity.class).putExtra("code", codeSelect).putExtra("phone", binding.edMobile.getText().toString()));
                } else {
                    Toast.makeText(ForgotActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();

                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Contry contry = gson.fromJson(result.toString(), Contry.class);
                cCodes = contry.getData();
                List<String> list = new ArrayList<>();
                for (int i = 0; i < cCodes.size(); i++) {
                    if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                        list.add(cCodes.get(i).getCcode());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinner.setAdapter(dataAdapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void sendOtp(){
        custPrograssbar.prograssCreate(ForgotActivity.this);

        String phoneNumber = binding.edMobile.getText().toString();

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

                        Toast.makeText(ForgotActivity.this, "" + msg, Toast.LENGTH_LONG).show();
                        // Assuming you extract the actual OTP code and store it in a variable called 'actualOtp'
                        String actualOtp = "766848"; // Placeholder: Implement parsing here!

                        startActivity(new Intent(ForgotActivity.this, VerifyPhoneActivity.class)
                                .putExtra("phone", phoneNumber)
                                .putExtra("code", "+91")
                                .putExtra("OtpCode", msg)
                        );
                        finish();

                    } else {
                        Toast.makeText(ForgotActivity.this, "OTP Request Failed: " + msg, Toast.LENGTH_LONG).show();
                    }

                } else {
                    Toast.makeText(ForgotActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                custPrograssbar.closePrograssBar();
                // Handle network errors (no internet, timeout, etc.)
                Toast.makeText(ForgotActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
