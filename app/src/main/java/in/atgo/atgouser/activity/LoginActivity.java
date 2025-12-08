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
import in.atgo.atgouser.model.LoginUser;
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

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements GetResult.MyListener {

    @BindView(R.id.ed_username)
    EditText edUsername;
    @BindView(R.id.ed_password)
    EditText edPassword;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    String randomNum;
    String message;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        ButterKnife.bind(this);
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(LoginActivity.this);

        Random random=new Random();
        randomNum = String.format("%04d", random.nextInt(10000));

        message="Dear user your one time password (OTP) is" +" "+randomNum+" "+ "Do not share with anyone Regards Mpluse";

    }
    @OnClick({R.id.btn_login, R.id.btn_sign, R.id.txt_forgotpassword})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_login:

                if (validation()) {
                    //isvarification=3;
                    sendOtp();

                }
                break;
            case R.id.btn_sign:
                startActivity(new Intent(LoginActivity.this, SingActivity.class));
                finish();
                break;
            case R.id.txt_forgotpassword:
                startActivity(new Intent(LoginActivity.this, ForgotActivity.class));
                break;
            default:
                break;
        }
    }
    private void loginUser() {
        custPrograssbar.prograssCreate(LoginActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", edUsername.getText().toString());
            jsonObject.put("password", edPassword.getText().toString());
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
        if (edUsername.getText().toString().isEmpty()) {
            edUsername.setError("Enter Mobile No");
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
       UserService userService = Retrofitinstance.getRetrofitInstance().create(UserService.class);
       Call call=userService.SendSms(
               "mpluse1",
               message,
               "MPEOTP",
               "TRANS",
               edUsername.getText().toString(),
               "de509d06-c445-4d1b-a80b-fe95f8021b61",
               "1401629230000044867",
               "1407165788968521357"
       );

       call.enqueue(new Callback() {
           @Override
           public void onResponse(Call call, Response response) {
               custPrograssbar.closePrograssBar();
               try {
                   Log.d("response",response.body().toString());
                   JSONArray jsonArray = new JSONArray(new Gson().toJson(response.body()));
                   JSONObject jsonObject=jsonArray.getJSONObject(0);
                   String res=jsonObject.getString("status");
                   if (res.equals("success")){
                       Toast.makeText(LoginActivity.this, ""+jsonObject.getString("msg"), Toast.LENGTH_SHORT).show();

                       startActivity(new Intent(LoginActivity.this, VerifyPhoneActivity.class).putExtra("phone",edUsername.getText().toString()).putExtra("code","+91").putExtra("OtpCode",randomNum));
                       finish();

                   }else {
                       Toast.makeText(LoginActivity.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                   }


               } catch (Exception e) {
                   Toast.makeText(LoginActivity.this, ""+e, Toast.LENGTH_SHORT).show();
                   throw new RuntimeException(e);
               }


           }

           @Override
           public void onFailure(Call call, Throwable t) {
               Toast.makeText(LoginActivity.this, ""+t, Toast.LENGTH_SHORT).show();

           }
       });


   }





}
