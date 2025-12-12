package in.atgo.atgouser.activity;

import android.os.Bundle;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityCoupunBinding;
import in.atgo.atgouser.databinding.ActivityFeedBackBinding;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;

import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;

public class FeedBackActivity extends BaseActivity implements GetResult.MyListener {

    User user;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;

    ActivityFeedBackBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedBackBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(FeedBackActivity.this);
        user = sessionManager.getUserDetails();
        custPrograssbar = new CustPrograssbar();

        binding.btnSubmit.setOnClickListener(v -> {
            if (validation()) {
                userFeedBack();
            }
        });
    }

    private void userFeedBack() {
        custPrograssbar.prograssCreate(FeedBackActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            if (binding.edFeedback.getText().toString().isEmpty()) {
                jsonObject.put("msg", "NA");
            } else {
                jsonObject.put("msg", binding.edFeedback.getText().toString());
            }

            jsonObject.put("rate", String.valueOf(binding.ratingBar.getRating()));
            jsonObject.put("uid", user.getId());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().sendFeed((JsonObject) jsonParser.parse(jsonObject.toString()));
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
        try {
            if (result != null) {

                JSONObject object = new JSONObject(result.toString());
                Toast.makeText(FeedBackActivity.this, "" + object.getString("ResponseMsg"), Toast.LENGTH_SHORT).show();
                if (object.getString("Result").equals("true")) {
                    binding.ratingBar.setRating(0.0f);
                    binding.edFeedback.setText("");
                }

            }
        } catch (Exception e) {
            e.toString();
        }
    }

    /*  @OnClick(R.id.btn_submit)
      public void onViewClicked() {
          if (validation()) {
              userFeedBack();
          }
      }*/
    private boolean validation() {
      /*  if (edFeedback.getText().toString().isEmpty()) {
            edFeedback.setText("NA");
            return false;
        }*/
        if (String.valueOf(binding.ratingBar.getRating()).equals("0.0")) {
            Toast.makeText(FeedBackActivity.this, "Give Rating", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}
