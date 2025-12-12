package in.atgo.atgouser.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.HomeActivity;
import in.atgo.atgouser.adepter.SubCategoryAdp;
import in.atgo.atgouser.databinding.FragmentSubcategoryBinding;
import in.atgo.atgouser.model.SubCategory;
import in.atgo.atgouser.model.SubcatItem;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.SessionManager;
import retrofit2.Call;

public class SubCategoryFragment extends Fragment implements GetResult.MyListener, SubCategoryAdp.RecyclerTouchListener {
    private FragmentSubcategoryBinding binding;
    private SubCategoryAdp adapter;
    private List<SubcatItem> categoryList;
    private SessionManager sessionManager;
    private User user;
    private int cid = 0;

    public SubCategoryFragment() {
        // Required empty public constructor
    }

    public static SubCategoryFragment newInstance(int categoryId, String title) {
        SubCategoryFragment fragment = new SubCategoryFragment();
        Bundle args = new Bundle();
        args.putInt("id", categoryId);
        args.putString("titel", title);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentSubcategoryBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // Retrieve arguments
        if (getArguments() != null) {
            cid = getArguments().getInt("id", 0);
            String title = getArguments().getString("titel");
            if (title != null) {
                binding.txtTitel.setText(title);
            } else {
                binding.txtTitel.setVisibility(View.GONE);
            }
        }

        // Set up session and user info
        sessionManager = new SessionManager(getActivity());
        user = sessionManager.getUserDetails();

        // Configure recycler view
        categoryList = new ArrayList<>();
        binding.recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        binding.recyclerView.setItemAnimator(new DefaultItemAnimator());

        // Adjust margin for HomeActivity frame
        HomeActivity.getInstance().setFrameMargin(60);

        // Load subcategories
        fetchSubCategories();

        return view;
    }

    private void fetchSubCategories() {
        HomeActivity.custPrograssbar.prograssCreate(getActivity());

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("category_id", cid);

            JsonParser parser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface()
                    .getSubcategory((JsonObject) parser.parse(jsonObject.toString()));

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
            HomeActivity.custPrograssbar.closePrograssBar();

            if ("1".equals(callNo) && result != null) {
                Gson gson = new Gson();
                SubCategory category = gson.fromJson(result, SubCategory.class);
                Log.d("subcatresponse", result.toString());

                if ("true".equalsIgnoreCase(category.getResult()) && category.getData() != null) {
                    categoryList = category.getData();
                    if (!categoryList.isEmpty()) {
                        adapter = new SubCategoryAdp(getActivity(), categoryList, this);
                        binding.recyclerView.setAdapter(adapter);
                        binding.lvlNotfound.setVisibility(View.GONE);
                    } else {
                        showNotFound(category.getResponseMsg());
                    }
                } else {
                    showNotFound(category.getResponseMsg());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showNotFound(String message) {
        binding.lvlNotfound.setVisibility(View.VISIBLE);
        binding.txtNotfound.setText(message != null ? message : "No data found");
    }

    @Override
    public void onClickItem(View v, int cid, int scid) {
        HomeActivity.homeActivity.showMenu();
        Bundle args = new Bundle();
        args.putInt("cid", cid);
        args.putInt("scid", scid);

        Fragment fragment = new ItemListFragment();
        fragment.setArguments(args);
        HomeActivity.getInstance().callFragment(fragment);
    }

    @Override
    public void onLongClickItem(View v, int position) {
        // Optional: Handle long click if needed
    }

    @Override
    public void onResume() {
        super.onResume();
        HomeActivity.getInstance().serchviewShow();
        HomeActivity.getInstance().setFrameMargin(30);
        if (user != null) {
            HomeActivity.getInstance().titleChange("Welcome To AtGo");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
