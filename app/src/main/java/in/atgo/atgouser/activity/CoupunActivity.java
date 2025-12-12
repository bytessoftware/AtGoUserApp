package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.coupon;
import static in.atgo.atgouser.utils.SessionManager.couponid;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import in.atgo.atgouser.R;
import in.atgo.atgouser.adepter.CouponAdp;
import in.atgo.atgouser.databinding.ActivityAboutsBinding;
import in.atgo.atgouser.databinding.ActivityCoupunBinding;
import in.atgo.atgouser.model.Coupon;
import in.atgo.atgouser.model.Couponlist;
import in.atgo.atgouser.model.RestResponse;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;


public class CoupunActivity extends BaseActivity implements GetResult.MyListener, CouponAdp.RecyclerTouchListener {

    CustPrograssbar custPrograssbar;
    User user;
    SessionManager sessionManager;
    int amount = 0;
    String payment;

    ActivityCoupunBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoupunBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getSupportActionBar().setTitle("Apply Coupons");
        amount = getIntent().getIntExtra("amount", 0);
        payment = getIntent().getStringExtra("payment");
        sessionManager = new SessionManager(CoupunActivity.this);
        user = sessionManager.getUserDetails();
        custPrograssbar = new CustPrograssbar();
        binding.recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        binding.recyclerView.setItemAnimator(new DefaultItemAnimator());
        binding.img.setVisibility(View.GONE);
        binding.txt.setVisibility(View.GONE);

        getCoupuns();

    }

    private void getCoupuns() {
        custPrograssbar.prograssCreate(CoupunActivity.this);
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getCoupuns((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void chackCoupuns(String cid) {
        try {
            custPrograssbar.prograssCreate(CoupunActivity.this);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", user.getId());
            jsonObject.put("cid", cid);
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().checkCoupun((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");
        } catch (JSONException e) {
            e.printStackTrace();
            binding.img.setVisibility(View.VISIBLE);
            binding.txt.setVisibility(View.VISIBLE);
        }


    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Coupon coupon = gson.fromJson(result.toString(), Coupon.class);
                if (coupon.getResult().equalsIgnoreCase("true")) {
                    CouponAdp couponAdp = new CouponAdp(this, coupon.getCouponlist(), this, amount);
                    binding.recyclerView.setAdapter(couponAdp);
                    binding.img.setVisibility(View.GONE);
                    binding.txt.setVisibility(View.GONE);

                }
                else {
                    binding.img.setVisibility(View.VISIBLE);
                    binding.txt.setVisibility(View.VISIBLE);

                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(CoupunActivity.this, response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equalsIgnoreCase("true")) {
                    finish();
                } else {
                    sessionManager.setIntData(coupon, 0);
                    binding.img.setVisibility(View.VISIBLE);
                    binding.txt.setVisibility(View.VISIBLE);

                }
            }

        } catch (Exception e) {
            sessionManager.setIntData(coupon, 0);
            binding.img.setVisibility(View.VISIBLE);
            binding.txt.setVisibility(View.VISIBLE);

        }

    }

    @Override
    public void onClickItem(View v, Couponlist coupon) {
        if(!getIntent().getStringExtra("home").equals("home")) {
            try {
                if (coupon.getMinAmt() < amount) {
                    sessionManager.setIntData(SessionManager.coupon, Integer.parseInt(coupon.getCValue()));
                    sessionManager.setIntData(couponid, Integer.parseInt(coupon.getId()));

                    chackCoupuns(coupon.getId());
                } else {
                    Toast.makeText(CoupunActivity.this, "Sorry this coupon code is not applied", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                e.toString();
            }
        }


    }

}