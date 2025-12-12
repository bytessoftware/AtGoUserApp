package in.atgo.atgouser.fragment;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.HomeActivity;
import in.atgo.atgouser.activity.LoginActivity;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.databinding.CustomeMycardBinding;
import in.atgo.atgouser.databinding.FragmentCardBinding;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;


public class CardFragment extends Fragment {

    private FragmentCardBinding binding;

    DatabaseHelper databaseHelper;
    List<MyCart> myCarts;

    StaggeredGridLayoutManager gridLayoutManager;

    SessionManager sessionManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCardBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        databaseHelper = new DatabaseHelper(getActivity());
        sessionManager = new SessionManager(getActivity());
        HomeActivity.getInstance().serchviewShow();
        myCarts = new ArrayList<>();

        gridLayoutManager = new StaggeredGridLayoutManager(1, 1);
        binding.myRecyclerView.setLayoutManager(gridLayoutManager);
        Cursor res = databaseHelper.getAllData();
        if (res.getCount() == 0) {
            binding.lvlNotfound.setVisibility(View.VISIBLE);
            binding.txtNotfound.setText("Cart Empty");
            binding.lvlbacket.setVisibility(View.GONE);

        }
        while (res.moveToNext()) {
            MyCart rModel = new MyCart();
            rModel.setId(res.getString(0));
            rModel.setPid(res.getString(1));
            rModel.setImage(res.getString(2));
            rModel.setTitle(res.getString(3));
            rModel.setWeight(res.getString(4));
            rModel.setCost(res.getString(5));
            rModel.setQty(res.getString(6));
            rModel.setDiscount(res.getInt(7));
            rModel.setMqty(res.getInt(8));
            myCarts.add(rModel);
        }

        ItemAdp itemAdp = new ItemAdp(getActivity(), myCarts);
        binding.myRecyclerView.setAdapter(itemAdp);
        updateItem();
        binding.txtCountinue.setOnClickListener(v -> onContinueClicked());

        return view;
    }

    double total = 0;


    public class ItemAdp extends RecyclerView.Adapter<ItemAdp.ViewHolder> {
        final int[] count = {0};
        double[] totalAmount = {0};
        DatabaseHelper helper = new DatabaseHelper(getActivity());
        private List<MyCart> mData;
        private LayoutInflater mInflater;
        Context mContext;
        SessionManager sessionManager;

        public ItemAdp(Context context, List<MyCart> data) {
            this.mInflater = LayoutInflater.from(context);
            this.mData = data;
            this.mContext = context;
            WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            Point size = new Point();
            display.getSize(size);
            sessionManager = new SessionManager(mContext);
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            CustomeMycardBinding binding = CustomeMycardBinding.inflate(inflater, parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int i) {
            MyCart cart = mData.get(i);
            Glide.with(holder.itemView.getContext())
                    .load(APIClient.baseUrl + "/" + cart.getImage())
                    .thumbnail(Glide.with(getActivity()).load(R.drawable.lodingimage))
                    .into(holder.binding.imgIcon);
            double res = (Double.parseDouble(cart.getCost()) * myCarts.get(i).getDiscount()) / 100;
            res = Double.parseDouble(cart.getCost()) - res;
            holder.binding.txtGram.setText("  " + cart.getWeight() + "  ");
            holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(res));
            holder.binding.txtTitle.setText("" + cart.getTitle());
            MyCart myCart = new MyCart();
            myCart.setPid(cart.getPid());
            myCart.setImage(cart.getImage());
            myCart.setTitle(cart.getTitle());
            myCart.setWeight(cart.getWeight());
            myCart.setCost(cart.getCost());
            myCart.setDiscount(cart.getDiscount());
            myCart.setMqty(cart.getMqty());
            int qrt = helper.getCard(myCart.getPid(), myCart.getCost());
            if (qrt != -1) {
                count[0] = qrt;
                holder.binding.txtcount.setText("" + count[0]);
                holder.binding.txtcount.setVisibility(View.VISIBLE);
                holder.binding.imgMins.setVisibility(View.VISIBLE);
            } else {
                holder.binding.txtcount.setVisibility(View.INVISIBLE);
                holder.binding.imgMins.setVisibility(View.INVISIBLE);
            }
            double ress = (Double.parseDouble(myCart.getCost()) / 100.0f) * myCart.getDiscount();
            ress = Double.parseDouble(myCart.getCost()) - ress;
            double temp = ress * qrt;
            totalAmount[0] = totalAmount[0] + temp;
            holder.binding.imgMins.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    count[0] = Integer.parseInt(holder.binding.txtcount.getText().toString());
                    count[0] = count[0] - 1;
                    if (count[0] <= 0) {
                        holder.binding.txtcount.setVisibility(View.INVISIBLE);
                        holder.binding.imgMins.setVisibility(View.INVISIBLE);
                        holder.binding.txtcount.setText("" + count[0]);
                        helper.deleteRData(myCart.getPid(), myCart.getCost());
                        myCarts.remove(cart);

                        totalAmount[0] = totalAmount[0] - Double.parseDouble(myCart.getCost());
                        Toast.makeText(getActivity(), "" + myCart.getTitle() + " " + myCart.getWeight() + " is Remove", Toast.LENGTH_LONG).show();
                        if (totalAmount[0] == 0) {
                            binding.lvlbacket.setVisibility(View.GONE);
                        }
                        notifyDataSetChanged();
                        updateItem();
                    } else {
                        holder.binding.txtcount.setVisibility(View.VISIBLE);
                        holder.binding.txtcount.setText("" + count[0]);
                        myCart.setQty(String.valueOf(count[0]));
                        totalAmount[0] = totalAmount[0] - Double.parseDouble(myCart.getCost());
                        helper.insertData(myCart);
                        notifyDataSetChanged();
                        updateItem();
                    }
                }
            });
            holder.binding.imgPlus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Integer.parseInt(holder.binding.txtcount.getText().toString()) < myCart.getMqty()) {
                        holder.binding.txtcount.setVisibility(View.VISIBLE);
                        holder.binding.imgMins.setVisibility(View.VISIBLE);
                        count[0] = Integer.parseInt(holder.binding.txtcount.getText().toString());
                        totalAmount[0] = totalAmount[0] + Double.parseDouble(myCart.getCost());
                        count[0] = count[0] + 1;
                        holder.binding.txtcount.setText("" + count[0]);
                        myCart.setQty(String.valueOf(count[0]));
                        helper.insertData(myCart);
                        updateItem();
                    }else {
                        Toast.makeText(getActivity(), "Exceeded the limit ", Toast.LENGTH_SHORT).show();

                    }

                }
            });
            holder.binding.imgDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AlertDialog myDelete = new AlertDialog.Builder(getActivity())
                            .setTitle("Delete")
                            .setMessage("Do you want to Delete")
                            .setIcon(R.drawable.ic_delete)
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int whichButton) {
                                    Log.d("sdj", "" + whichButton);
                                    dialog.dismiss();
                                    totalAmount[0] = totalAmount[0] - Double.parseDouble(myCart.getCost());
                                    helper.deleteRData(myCart.getPid(), myCart.getCost());
                                    myCarts.remove(cart);
                                    updateItem();
                                    notifyDataSetChanged();
                                }

                            })
                            .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    Log.d("sdj", "" + which);
                                    dialog.dismiss();
                                }
                            })
                            .create();
                    myDelete.show();
                }
            });

        }

        @Override
        public int getItemCount() {
            return mData.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            CustomeMycardBinding binding;

            public ViewHolder(CustomeMycardBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    public void updateItem() {
        Cursor res = databaseHelper.getAllData();
        double totalRs = 0;
        double ress = 0;
        int totalItem = 0;
        if (res.getCount() == 0) {
            binding.lvlNotfound.setVisibility(View.VISIBLE);
            binding.txtNotfound.setText("Cart Empty");
            binding.lvlbacket.setVisibility(View.GONE);
        }
        while (res.moveToNext()) {
            MyCart rModel = new MyCart();
            rModel.setCost(res.getString(5));
            rModel.setQty(res.getString(6));
            rModel.setDiscount(res.getInt(7));
            ress = (Double.parseDouble(res.getString(5)) * rModel.getDiscount()) / 100;
            ress = Double.parseDouble(res.getString(5)) - ress;
            double temp = Integer.parseInt(res.getString(6)) * ress;
            totalRs = totalRs + temp;
            totalItem = totalItem + Integer.parseInt(res.getString(6));
        }
        total = Double.parseDouble(String.valueOf(totalRs));
        binding.txtItem.setText(totalItem + " Items");
        binding.totleAmount.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(totalRs));
        HomeActivity.getInstance().setFrameMargin(60);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void onContinueClicked() {
        if (sessionManager.getBooleanData(SessionManager.login)) {
            HomeActivity.getInstance().serchviewHide();
            HomeActivity.getInstance().titleChange("Placed Order Now");
            PlaceOrderFragment fragment = new PlaceOrderFragment();
            HomeActivity.getInstance().callFragment(fragment);
        } else {
            startActivity(new Intent(getActivity(), LoginActivity.class));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        HomeActivity.getInstance().serchviewShow();
        HomeActivity.getInstance().setFrameMargin(60);
        HomeActivity.getInstance().titleChange("MyCart");

    }
}
