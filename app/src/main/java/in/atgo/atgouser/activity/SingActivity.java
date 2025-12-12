package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.login;
import static in.atgo.atgouser.utils.Utiles.isvarification;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivitySelectAreaBinding;
import in.atgo.atgouser.databinding.ActivitySignBinding;
import in.atgo.atgouser.model.CCode;
import in.atgo.atgouser.model.Contry;
import in.atgo.atgouser.model.LoginUser;
import in.atgo.atgouser.model.RestResponse;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.onesignal.OneSignal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.utils.Utiles;
import retrofit2.Call;

public class SingActivity extends AppCompatActivity implements GetResult.MyListener {
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    List<CCode> cCodes = new ArrayList<>();
    String codeSelect;
    String phonenumber;

    ActivitySignBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(SingActivity.this);
        custPrograssbar = new CustPrograssbar();
        phonenumber = getIntent().getStringExtra("phone");
        binding.edAlternatmob.setText(phonenumber);
        getCode();
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.btnSign.setOnClickListener(v -> {
            if (validation()) {
                isRegister();
            }
        });

        binding.btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(SingActivity.this, LoginActivity.class));
            finish();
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

    private void isRegister() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", phonenumber);
            jsonObject.put("ccode", codeSelect);
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getForgot((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
            custPrograssbar.prograssCreate(SingActivity.this);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            if (callNo.equalsIgnoreCase("1")) {
                custPrograssbar.closePrograssBar();
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                if (response.getResult().equals("true")) {
                    Toast.makeText(SingActivity.this, "Mobile Number Already Registered", Toast.LENGTH_LONG).show();
                } else {
                    User user = new User();
                    user.setEmail(binding.edEmail.getText().toString());
                    user.setMobile(binding.edAlternatmob.getText().toString());
                    user.setName(binding.edUsername.getText().toString());
                    user.setPassword(binding.edPassword.getText().toString());
                    user.setCcode(codeSelect);
//                    user.setRcode(binding.edRefercode.getText().toString());
                    sessionManager.setUserDetails(user);
                    isvarification =1;
                    createUser(user);
                    startActivity(new Intent(SingActivity.this, VerifyPhoneActivity.class).putExtra("code", codeSelect).putExtra("phone", phonenumber));

                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Contry contry = gson.fromJson(result.toString(), Contry.class);
                cCodes = contry.getData();
                List<String> arealist = new ArrayList<>();
                for (int i = 0; i < cCodes.size(); i++) {
                    if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                        arealist.add(cCodes.get(i).getCcode());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinnercode_layout, arealist);
                dataAdapter.setDropDownViewResource(R.layout.spinnercode_layout);
                binding.spinner.setAdapter(dataAdapter);

            }
            Log.e("response", "--->" + result);
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("3")) {
                isvarification = -1;
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(SingActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equals("true")) {
                    loginUser();
                }
            }
            if(callNo.equalsIgnoreCase("4")) {
                custPrograssbar.closePrograssBar();
                isvarification = -1;
                Gson gson = new Gson();
                LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                if (response.getResult().equals("true")) {
                    Toast.makeText(SingActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                    sessionManager.setUserDetails(response.getUser());
                    sessionManager.setBooleanData(login, true);
                    OneSignal.sendTag("userId", response.getUser().getId());
                    startActivity(new Intent(SingActivity.this, HomeActivity.class));
                    finish();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void loginUser() {
        custPrograssbar.prograssCreate(SingActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", phonenumber);
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getLogin((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "4");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void createUser(User user) {
        custPrograssbar.prograssCreate(SingActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("name", user.getName());
            jsonObject.put("email", user.getEmail());
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("ccode", user.getCcode());
            jsonObject.put("password", user.getPassword());
//            jsonObject.put("refercode", user.getRcode());
            jsonObject.put("imei", Utiles.getIMEI(SingActivity.this));
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getRegister((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "3");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public boolean validation() {
        if (binding.edUsername.getText().toString().isEmpty()) {
            binding.edUsername.setError("Enter Name");
            return false;
        }
//        if (edEmail.getText().toString().isEmpty()) {
//            edEmail.setError("Enter Valid Email");
//            return false;
//        }
        if (binding.edAlternatmob.getText().toString().isEmpty()) {
            binding.edAlternatmob.setError("Enter Valid Mobile No");
            return false;
        }
     /*   if (edPassword.getText().toString().isEmpty()) {
            edPassword.setError("Enter Password");
            return false;
        }*/
        return true;
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(SingActivity.this, LoginActivity.class));
        finish();
    }
}
