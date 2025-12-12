package in.atgo.atgouser.fragment;

import static in.atgo.atgouser.utils.SessionManager.iscart;
import static in.atgo.atgouser.utils.Utiles.productItems;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.HomeActivity;
import in.atgo.atgouser.activity.ItemDetailsActivity;
import in.atgo.atgouser.adepter.ItemAdp1;
import in.atgo.atgouser.adepter.ReletedItemAllAdp;
import in.atgo.atgouser.databinding.FragmentCategoryBinding;
import in.atgo.atgouser.databinding.FragmentSubcategoryBinding;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.utils.SessionManager;


public class PopularFragment extends Fragment implements ReletedItemAllAdp.ItemClickListener {

    FragmentCategoryBinding binding;
    SessionManager sessionManager;
    User userData;
  //  ReletedItemAllAdp itemAdp;
    ItemAdp1 itemAdp;
    public PopularFragment() {

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCategoryBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        sessionManager = new SessionManager(getActivity());
        userData = sessionManager.getUserDetails();
        HomeActivity.getInstance().setFrameMargin(0);
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        itemAdp = new ItemAdp1(getActivity(), productItems);
        binding.recyclerView.setAdapter(itemAdp);
        return view;
    }
    @Override
    public void onItemClick(ProductItem productItem, int position) {
        getActivity().startActivity(new Intent(getActivity(), ItemDetailsActivity.class).putExtra("MyClass", productItem).putParcelableArrayListExtra("MyList", productItem.getPrice()));
    }
    @Override
    public void onResume() {
        super.onResume();
        HomeActivity.getInstance().titleChange();
        HomeActivity.getInstance().setFrameMargin(60);
        if(itemAdp!=null){
            itemAdp.notifyDataSetChanged();
        }
        if (iscart) {
            iscart = false;
            CardFragment fragment = new CardFragment();
            HomeActivity.getInstance().callFragment(fragment);
        }
    }
}
