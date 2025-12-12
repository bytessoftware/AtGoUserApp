package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.Utiles.isvarification;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityProfileBinding;
import in.atgo.atgouser.model.CCode;
import in.atgo.atgouser.model.Contry;
import in.atgo.atgouser.model.LoginUser;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import in.atgo.atgouser.utils.Utiles;

import com.bumptech.glide.Glide;
import com.github.drjacky.imagepicker.ImagePicker;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;

public class ProfileActivity extends BaseActivity implements GetResult.MyListener {

    // Request codes

    SessionManager sessionManager;
    User user;
    List<CCode> cCodes = new ArrayList<>();
    String codeSelect;

    ActivityProfileBinding binding;

    String selectedImagePath = "";
    private static final int PICK_IMAGE = 1001;

    CustPrograssbar custPrograssbar;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    if (result.getData() != null && result.getData().getData() != null) {
                        Uri uri = result.getData().getData();
                        handleSelectedImage(uri);
                    }
                } else if (result.getResultCode() == ImagePicker.RESULT_ERROR) {
                    Toast.makeText(this, ImagePicker.getError(result.getData()), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Image selection cancelled!", Toast.LENGTH_SHORT).show();
                }
            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(ProfileActivity.this);
        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails();
        setcountaint(user);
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

        // 🎯 NEW: Set click listeners for image and save/delete 🎯
        binding.imgProfile.setOnClickListener(v -> showPictureDialog());
        binding.txtEditPhoto.setOnClickListener(v -> showPictureDialog());
        binding.txtSave.setOnClickListener(v -> handleSaveClick());
        binding.txtDeleteAcc.setOnClickListener(v -> handleDeleteClick());
    }

    private void setcountaint(User user) {
        binding.edUsername.setText("" + user.getName());
        binding.edEmail.setText("" + user.getEmail());
        binding.edAlternatmob.setText("" + user.getMobile());
        binding.edPassword.setText("" + user.getPassword());
        // TODO: Load existing user profile image if available (using a library like Glide/Picasso)

        String photoUrl = user.getPhoto();

        if (photoUrl != null && !photoUrl.isEmpty()) {
            // load photo
            Glide.with(this).load(APIClient.baseUrl+ "/"+photoUrl).into(binding.imgProfile);
        } else {
            // set default image
            binding.imgProfile.setImageResource(R.drawable.ic_perm_);
        }

    }

    private void handleSaveClick() {
        if (validation()) {
            if (binding.edAlternatmob.getText().toString().equalsIgnoreCase(user.getMobile()) && codeSelect.equalsIgnoreCase(user.getCcode())) {
                updateUser();
            } else {
                isvarification = 2;
                User user1 = new User();
                user1.setId(user.getId());
                user1.setEmail(binding.edEmail.getText().toString());
                user1.setMobile(binding.edAlternatmob.getText().toString());
                user1.setName(binding.edUsername.getText().toString());
                user1.setPassword(binding.edPassword.getText().toString());
                user1.setCcode(codeSelect);
                startActivity(new Intent(ProfileActivity.this, VerifyPhoneActivity.class).putExtra("code", codeSelect).putExtra("phone", binding.edAlternatmob.getText().toString()).putExtra("user", user1));
            }
        }
    }

    private void handleDeleteClick() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete your profile?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    deleteUser(); // Your existing delete logic
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }


   /* private void updateUser() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("name", binding.edUsername.getText().toString());
            jsonObject.put("email", binding.edEmail.getText().toString());
            jsonObject.put("mobile", binding.edAlternatmob.getText().toString());
            jsonObject.put("ccode", codeSelect);
            jsonObject.put("password", binding.edPassword.getText().toString());
            jsonObject.put("imei", Utiles.getIMEI(ProfileActivity.this));
            // TODO: Add image upload logic here if a new image was selected

            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().updateProfile((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }*/

    private RequestBody toRequestBody(String value) {
        return RequestBody.create(value, MediaType.parse("text/plain"));
    }
    private void updateUser() {
        custPrograssbar.prograssCreate(ProfileActivity.this);
        // ---------- IMAGE PART ----------
        MultipartBody.Part imagePart;

        if (selectedImagePath != null && !selectedImagePath.isEmpty()) {

            File file = new File(selectedImagePath);

            RequestBody requestFile =
                    RequestBody.create(file, MediaType.parse("image/*"));

            imagePart = MultipartBody.Part.createFormData(
                    "photo",
                    file.getName(),
                    requestFile
            );

        } else {
            // Send empty part if no new image selected
            RequestBody empty = RequestBody.create("", MediaType.parse("text/plain"));
            imagePart = MultipartBody.Part.createFormData("photo", "", empty);
        }

        // ---------- TEXT FIELDS ----------
        RequestBody uid = toRequestBody(user.getId());
        RequestBody name = toRequestBody(binding.edUsername.getText().toString());
        RequestBody email = toRequestBody(binding.edEmail.getText().toString());
        RequestBody mobile = toRequestBody(binding.edAlternatmob.getText().toString());
        RequestBody ccode = toRequestBody("+91");
        RequestBody imei = toRequestBody(Utiles.getIMEI(ProfileActivity.this));
        RequestBody password = toRequestBody(binding.edPassword.getText().toString());

        // ---------- API CALL ----------
        Call<JsonObject> call = APIClient.getInterface().updateProfile(
                uid, name, email, mobile, ccode, imei, password, imagePart
        );

        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
//        getResult.callForLogin(call, "updateProfile");
        getResult.callForLogin(call, "1");
    }

    private void deleteUser() {
        custPrograssbar.prograssCreate(ProfileActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            // TODO: Add image upload logic here if a new image was selected

            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().deleteProfile((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "4");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void getCode() {
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getCode((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            if (callNo.equalsIgnoreCase("1")) {
                custPrograssbar.closePrograssBar();
                Gson gson = new Gson();
                LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                Toast.makeText(ProfileActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equals("true")) {
                    sessionManager.setUserDetails( response.getUser());
                    startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                    finish();
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                custPrograssbar.closePrograssBar();
                Gson gson = new Gson();
                Contry contry = gson.fromJson(result.toString(), Contry.class);
                cCodes = contry.getData();
                List<String> arrayList = new ArrayList<>();
                for (int i = 0; i < cCodes.size(); i++) {
                    if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                        arrayList.add(cCodes.get(i).getCcode());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arrayList);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinner.setAdapter(dataAdapter);
                int spinnerPosition = dataAdapter.getPosition(user.getCcode());
                binding.spinner.setSelection(spinnerPosition);
            } else if (callNo.equalsIgnoreCase("4")) {
                custPrograssbar.closePrograssBar();
                Gson gson = new Gson();
                LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                Toast.makeText(ProfileActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equals("true")) {
                    sessionManager.logoutUser();
                    startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                    finish();
                }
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

        if (binding.edEmail.getText().toString().isEmpty() || !isEmailValid(binding.edEmail.getText().toString())) {
            binding.edEmail.setError("Enter Valid Email");
            return false;
        }
        if (binding.edAlternatmob.getText().toString().isEmpty()) {
            binding.edAlternatmob.setError("Enter Valid mobile");
            return false;
        }
        return true;
    }

    public static boolean isEmailValid(String email) {
        boolean isValid = false;
        String expression = "^[\\w\\.-]+@[\\w\\-]+\\.+[A-Z]{2,4}$";
        CharSequence inputStr = email;

        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);
        if (matcher.matches()) {
            isValid = true;
        }
        return isValid;
    }

    // --- Profile Image Functionality ---

    private void showPictureDialog() {
        AlertDialog.Builder pictureDialog = new AlertDialog.Builder(this);
        pictureDialog.setTitle("Select Action");
        String[] pictureDialogItems = {
                "Select photo from gallery",
                "Capture photo from camera"
        };
        pictureDialog.setItems(pictureDialogItems, (dialog, which) -> {
            switch (which) {
                case 0:
                    pickImageFromGallery();
                    break;
                case 1:
                    pickImageFromCamera();
                    break;
            }
        });
        pictureDialog.show();
    }

    private void pickImageFromGallery() {
        Intent intent = ImagePicker.with(this)
                .galleryOnly()
                .crop()
                .maxResultSize(1080, 1080, true)
                .createIntent();

        imagePickerLauncher.launch(intent);
    }

    private void handleSelectedImage(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            binding.imgProfile.setImageBitmap(bitmap);

            selectedImagePath = getRealPathFromURI(uri);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor == null) {
            return uri.getPath();
        } else {
            cursor.moveToFirst();
            int index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            String path = cursor.getString(index);
            cursor.close();
            return path;
        }
    }
    private void pickImageFromCamera() {
        Intent intent = ImagePicker.with(this)
                .cameraOnly()               // only camera
                .crop()                     // crop
                .maxResultSize(1080, 1080, true)  // size limit
                .createIntent();

        imagePickerLauncher.launch(intent);
    }

}