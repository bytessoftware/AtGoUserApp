package in.atgo.atgouser.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityAboutsBinding;
import in.atgo.atgouser.databinding.ActivityChanegPasswordBinding;
import in.atgo.atgouser.model.RestResponse;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;

public class ChanegPasswordActivity extends AppCompatActivity implements GetResult.MyListener {

    String phoneNumber;

    ActivityChanegPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChanegPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        phoneNumber = getIntent().getStringExtra("phone");
        binding.btnSubmit.setOnClickListener(v -> {
            if (validation()) {
                setPassword();
            }
        });
    }

  /*  @OnClick(R.id.btn_submit)
    public void onClick() {
        if (validation())
            setPassword();
    }*/

    public boolean validation() {

        if (binding.edPassword.getText().toString().isEmpty()) {
            binding.edPassword.setError("Enter Password");
            return false;
        }
        if (binding.edConpassword.getText().toString().isEmpty()) {
            binding.edConpassword.setError("Enter Confirm");
            return false;
        }
        if (!binding.edConpassword.getText().toString().equals(binding.edPassword.getText().toString())) {
            binding.edConpassword.setError("Mismatch Password");
            binding.edPassword.setError("Mismatch Password");
            return false;
        }
        return true;
    }
    private void setPassword() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("pin", phoneNumber);
            jsonObject.put("password", binding.edPassword.getText().toString());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getPinmatch((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");


        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    @Override
    public void callback(JsonObject result, String callNo) {
        Gson gson = new Gson();
        RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
        Toast.makeText(ChanegPasswordActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
        if (response.getResult().equals("true")) {
            Intent intent = new Intent(ChanegPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }
}
