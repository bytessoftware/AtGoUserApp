package in.atgo.atgouser.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityNotificationDetailsBinding;
import in.atgo.atgouser.databinding.ActivityPopratesBinding;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;

public class PopRatesActivity extends Activity implements GetResult.MyListener {
    User user;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    String id;

    ActivityPopratesBinding binding;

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
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = ActivityPopratesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(PopRatesActivity.this);
        user = sessionManager.getUserDetails();
        custPrograssbar = new CustPrograssbar();
        Intent intent = getIntent();
        id = intent.getStringExtra("oid");

        binding.imgVgood.setOnClickListener(v -> {
            selectRate = 1;
            imgClick(1);
        });

        binding.imgGood.setOnClickListener(v -> {
            selectRate = 2;
            imgClick(2);
        });

        binding.imgNotgood.setOnClickListener(v -> {
            selectRate = 3;
            imgClick(3);
        });

        binding.btnSubmit.setOnClickListener(v -> {
            if (validation()) {
                UserFeedBack();
            }
        });
    }

    private void UserFeedBack() {
        custPrograssbar.prograssCreate(PopRatesActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("msg", binding.edFeedback.getText().toString());
            jsonObject.put("rate", String.valueOf(selectRate));
            jsonObject.put("uid", user.getId());
            jsonObject.put("oid", id);
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().rates((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        custPrograssbar.closePrograssBar();
        if (result != null) {
            try {
                JSONObject object = new JSONObject(result.toString());
                Toast.makeText(PopRatesActivity.this, "" + object.getString("ResponseMsg"), Toast.LENGTH_SHORT).show();
                if (object.getString("Result").equals("true")) {
                    binding.edFeedback.setText("");
                    finish();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean validation() {
        if (selectRate == 0) {
            Toast.makeText(PopRatesActivity.this, "Pleas select Rates..", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    int selectRate = 0;

 /*   @OnClick({R.id.img_vgood, R.id.img_good, R.id.img_notgood, R.id.btn_submit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.img_vgood:
                selectRate = 1;
                imgClick(1);
                break;
            case R.id.img_good:
                selectRate = 2;
                imgClick(2);
                break;
            case R.id.img_notgood:
                selectRate = 3;
                imgClick(3);
                break;
            case R.id.btn_submit:
                if (validation()) {
                    UserFeedBack();
                }
                break;
            default:
                break;
        }
    }*/

    public void imgClick(int item) {
        switch (item) {
            case 1:
                binding.lvlGood.setBackgroundResource(R.drawable.rounded_search);
                binding.lvlVgood.setBackgroundResource(R.drawable.rounded_search1);
                binding.lvlNotgood.setBackgroundResource(R.drawable.rounded_search);
                break;
            case 2:
                binding.lvlGood.setBackgroundResource(R.drawable.rounded_search1);
                binding.lvlVgood.setBackgroundResource(R.drawable.rounded_search);
                binding.lvlNotgood.setBackgroundResource(R.drawable.rounded_search);
                break;
            case 3:
                binding.lvlGood.setBackgroundResource(R.drawable.rounded_search);
                binding.lvlVgood.setBackgroundResource(R.drawable.rounded_search);
                binding.lvlNotgood.setBackgroundResource(R.drawable.rounded_search1);
                break;
            default:
                break;
        }
    }
}
