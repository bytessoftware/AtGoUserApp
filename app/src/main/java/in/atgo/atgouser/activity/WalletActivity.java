package in.atgo.atgouser.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityWallateHistryBinding;
import in.atgo.atgouser.databinding.ActivityWalletBinding;
import in.atgo.atgouser.model.Payment;
import in.atgo.atgouser.model.PaymentItem;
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

import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.fragment.OrderSumrryFragment;
import retrofit2.Call;

public class WalletActivity extends BaseActivity implements GetResult.MyListener {
    String payment = "";
    int postionss;
    CustPrograssbar custPrograssbar;
    List<PaymentItem> paymentList;
    User user;
    SessionManager sessionManager;

    ActivityWalletBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(WalletActivity.this);
        user = sessionManager.getUserDetails();

        custPrograssbar = new CustPrograssbar();
        getSupportActionBar().setElevation(0);
        getSupportActionBar().setTitle("Wallet");
        binding.txtWallet.setText(getIntent().getStringExtra("wallat"));


        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                payment = binding.spinner.getItemAtPosition(position).toString();
                postionss = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.txtPay.setOnClickListener(view -> {

            String amountStr = binding.edAmount.getText().toString().trim();

            if (!TextUtils.isEmpty(amountStr)) {

                if (payment.equalsIgnoreCase("Razorpay")) {

                    int total = Integer.parseInt(amountStr);

                    startActivity(
                            new Intent(WalletActivity.this, RazerpayActivity.class)
                                    .putExtra("amount", total)
                                    .putExtra("detail", paymentList.get(postionss))
                    );

                } else if (payment.equalsIgnoreCase("Paypal")) {

                    double total = Double.parseDouble(amountStr);

                    startActivity(
                            new Intent(WalletActivity.this, PaypalActivity.class)
                                    .putExtra("amount", total)
                                    .putExtra("detail", paymentList.get(postionss))
                    );
                }

            } else {
                binding.edAmount.setError("Enter Amount");
            }

        });

        getPayment();
    }

    private void getPayment() {
        custPrograssbar.prograssCreate(WalletActivity.this);
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getpaymentgateway((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");
    }

    private void sendPyment() {
        try {
            custPrograssbar.prograssCreate(WalletActivity.this);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", user.getId());
            jsonObject.put("wallet", binding.edAmount.getText().toString());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().walletUpdate((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");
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
                Payment payment = gson.fromJson(result.toString(), Payment.class);
                List<String> arealist = new ArrayList<>();
                for (int i = 0; i < payment.getData().size(); i++) {
                    if (payment.getData().get(i).getwShow().equalsIgnoreCase("1")) {
                        arealist.add(payment.getData().get(i).getTitle());
                    }
                }
                paymentList = payment.getData();
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinnercode_layout, arealist);
                dataAdapter.setDropDownViewResource(R.layout.spinnercode_layout);
                binding.spinner.setAdapter(dataAdapter);

            }
            if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(WalletActivity.this, restResponse.getResponseMsg(), Toast.LENGTH_SHORT).show();
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    binding.txtWallet.setText(sessionManager.getStringData(SessionManager.currncy) + restResponse.getWallet());
                    binding.edAmount.setText("");
                }
            }
        } catch (Exception e) {
            Log.e("Errror", "" + e.toString());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (OrderSumrryFragment.paymentsucsses == 1) {
            OrderSumrryFragment.paymentsucsses = 0;
            sendPyment();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.option_menu, menu);

        // return true so that the menu pop up is opened
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.item_more) {
            startActivity(new Intent(this, WallateHistryActivity.class));
        } else if (itemId == android.R.id.home) {
            finish();
        }
        return true;
    }
}