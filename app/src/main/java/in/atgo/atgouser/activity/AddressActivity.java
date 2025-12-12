package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.Utiles.isRef;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityAboutsBinding;
import in.atgo.atgouser.databinding.ActivityAddressBinding;
import in.atgo.atgouser.model.Address;
import in.atgo.atgouser.model.Area;
import in.atgo.atgouser.model.AreaD;
import in.atgo.atgouser.model.AreaPC;
import in.atgo.atgouser.model.PinCode;
import in.atgo.atgouser.model.UpdateAddress;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.SessionManager;
import in.atgo.atgouser.utils.Utiles;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/*import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;*/
import retrofit2.Call;

public class AddressActivity extends BaseActivity implements GetResult.MyListener {
    SessionManager sessionManager;
    String areaSelect,pinSelect;
    List<AreaD> areaDS = new ArrayList<>();
    List<PinCode> areaPC = new ArrayList<>();
    User user;
    Address address;

    ActivityAddressBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(AddressActivity.this);
        user = sessionManager.getUserDetails();
        address = (Address) getIntent().getSerializableExtra("MyClass");
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                areaSelect = areaDS.get(position).getName();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e("test","test");
            }
        });
        binding.spinnerPC.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                pinSelect = areaPC.get(position).getName();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e("test","test");
            }
        });
        getArea();
        getPinCode();
        if (address != null)
            setcountaint(address);

        binding.txtSave.setOnClickListener(v -> {
            if (validation()) {
                if (address != null) {
                    updateUser(address.getId());
                } else {
                    updateUser("0");
                }
            }
        });
    }
    private void setcountaint(Address address) {
        binding.edUsername.setText("" + address.getName());
        binding.edType.setText("" + address.getName());
        binding.edHoousno.setText("" + address.getHno());
        binding.edSociety.setText("" + address.getSociety());
        binding.edPinno.setText("" + address.getPincode());
        binding.edLandmark.setText("" + address.getLandmark());
        binding.edType.setText("" + address.getType());
    }

    private void getArea() {
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getArea((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");
    }
    private void getPinCode() {
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getPinCode((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "3");
    }

  /*  @OnClick(R.id.txt_save)
    public void onViewClicked() {
        if (validation()) {
            if (address != null) {
                updateUser(address.getId());
            } else {
                updateUser("0");
            }
        }
    }*/

    private void updateUser(String aid) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("aid", aid);
            jsonObject.put("name", binding.edUsername.getText().toString());
            jsonObject.put("hno", binding.edHoousno.getText().toString());
            jsonObject.put("society", binding.edSociety.getText().toString());
            jsonObject.put("area", areaSelect);
            jsonObject.put("landmark", binding.edLandmark.getText().toString());
            //jsonObject.put("pincode", edPinno.getText().toString());
            jsonObject.put("pincode", pinSelect);
            jsonObject.put("type", binding.edType.getText().toString());
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("password", user.getPassword());
            jsonObject.put("imei", Utiles.getIMEI(AddressActivity.this));
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().updateAddress((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                UpdateAddress response = gson.fromJson(result.toString(), UpdateAddress.class);
                Toast.makeText(AddressActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equals("true")) {
                    sessionManager.setAddress(response.getAddress());
                    isRef = true;
                    finish();
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Area area = gson.fromJson(result.toString(), Area.class);
                areaDS = area.getData();
                List<String> arrayList = new ArrayList<>();
                for (int i = 0; i < areaDS.size(); i++) {
                    if (areaDS.get(i).getStatus().equalsIgnoreCase("1")) {
                        arrayList.add(areaDS.get(i).getName());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arrayList);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinner.setAdapter(dataAdapter);
                int spinnerPosition = dataAdapter.getPosition(address.getArea());
                binding.spinner.setSelection(spinnerPosition);
            }
            else if (callNo.equalsIgnoreCase("3")) {
                Gson gson = new Gson();
                AreaPC area = gson.fromJson(result.toString(), AreaPC.class);
                areaPC = area.getData();
                List<String> arrayList = new ArrayList<>();
                for (int i = 0; i < areaPC.size(); i++) {
                    if (areaPC.get(i).getStatus().equalsIgnoreCase("1")) {
                        arrayList.add(areaPC.get(i).getName());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arrayList);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerPC.setAdapter(dataAdapter);
                int spinnerPosition = dataAdapter.getPosition(address.getPincode());
                binding.spinnerPC.setSelection(spinnerPosition);
            }
        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public boolean validation() {
        if (binding.edUsername.getText().toString().isEmpty()) {
            binding.edUsername.setError("Enter Name");
            return false;
        }
        if (binding.edHoousno.getText().toString().isEmpty()) {
            binding.edHoousno.setError("Enter House No");
            return false;
        }
        if (binding.edSociety.getText().toString().isEmpty()) {
            binding.edSociety.setError("Enter Society");
            return false;
        }
        if (binding.edLandmark.getText().toString().isEmpty()) {
            binding.edLandmark.setError("Enter Landmark");
            return false;
        }
      /*  if (edPinno.getText().toString().isEmpty()) {
            edPinno.setError("Enter Pincode");
            return false;
        }*/
        return true;
    }


}
