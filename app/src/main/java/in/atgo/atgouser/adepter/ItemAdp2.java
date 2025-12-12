package in.atgo.atgouser.adepter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.ItemDetailsActivity;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.databinding.CustomePrizeBinding;
import in.atgo.atgouser.databinding.ReleteditemCustomed2Binding;
import in.atgo.atgouser.fragment.ItemListFragment;
import in.atgo.atgouser.model.Price;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.model.SpinnerModel;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

public class ItemAdp2 extends RecyclerView.Adapter<ItemAdp2.ViewHolder> {

    private List<ProductItem> mData;
    private LayoutInflater mInflater;
    Context mContext;
    SessionManager sessionManager;
    ItemListFragment itemListFragment = new ItemListFragment();
    private ItemClickListener mClickListener;

    public ItemAdp2(Context context, List<ProductItem> data) {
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
        ReleteditemCustomed2Binding binding =
                ReleteditemCustomed2Binding.inflate(mInflater, parent, false);

        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        ProductItem datum = mData.get(position);

        if (datum.getStock() == 0)
            holder.binding.lvlOutofstock.setVisibility(View.VISIBLE);
        else
            holder.binding.lvlOutofstock.setVisibility(View.GONE);

        Glide.with(mContext)
                .load(APIClient.baseUrl + "/" + datum.getProductImage())
                .thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize))
                .into(holder.binding.imgIcon);

        holder.binding.txtTitle.setText(datum.getProductName());

        holder.binding.imgIcon.setOnClickListener(v -> {
            Intent i = new Intent(mContext, ItemDetailsActivity.class);
            i.putExtra("MyClass", datum);
            i.putParcelableArrayListExtra("MyList", datum.getPrice());
            mContext.startActivity(i);
        });

        if (datum.getmDiscount() > 0) {
            holder.binding.lvlOffer.setVisibility(View.VISIBLE);
            holder.binding.txtOffer.setText(datum.getmDiscount() + "% Off");
        } else {
            holder.binding.lvlOffer.setVisibility(View.GONE);
        }

        // Spinner Data
        List<SpinnerModel> arrayList = new ArrayList<>();
        for (Price p : datum.getPrice()) {
            arrayList.add(new SpinnerModel(p, datum.getmDiscount()));
        }

        SpinnerAdapter dataAdapter = new SpinnerAdapter(mContext, arrayList);
        holder.binding.spinner.setAdapter(dataAdapter);

        holder.binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {

                Price price = datum.getPrice().get(pos);

                holder.binding.txtSpinner.setText(price.getProductType());

                if (datum.getmDiscount() > 0) {
                    double res = (Double.parseDouble(price.getProductPrice()) / 100.0f) * datum.getmDiscount();
                    res = Double.parseDouble(price.getProductPrice()) - res;

                    holder.binding.txtItemOffer.setVisibility(View.VISIBLE);
                    holder.binding.txtItemOffer.setText(sessionManager.getStringData(SessionManager.currncy) + price.getProductPrice());
                    holder.binding.txtItemOffer.setPaintFlags(holder.binding.txtItemOffer.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

                    holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(res));
                } else {
                    holder.binding.txtItemOffer.setVisibility(View.GONE);
                    holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + price.getProductPrice());
                }

                setJoinPlayrList(holder.binding.lvlSubitem, datum, price);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }


    // ================== VIEW HOLDER =================== //
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        ReleteditemCustomed2Binding binding;

        ViewHolder(ReleteditemCustomed2Binding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null)
                mClickListener.onItemClick(view, getAdapterPosition());
        }
    }

    // ================= Callbacks ================== //
    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }

    void setClickListener(ItemClickListener listener) {
        this.mClickListener = listener;
    }


    // ================== CUSTOM LAYOUT (Add/Remove Cart) =================== //
    private void setJoinPlayrList(ViewGroup parent, ProductItem datum, Price price) {

        parent.removeAllViews();

        CustomePrizeBinding bind = CustomePrizeBinding.inflate(LayoutInflater.from(mContext), parent, false);

        DatabaseHelper helper = new DatabaseHelper(parent.getContext());
        final int[] count = {0};

        MyCart myCart = new MyCart();
        myCart.setPid(datum.getId());
        myCart.setImage(datum.getProductImage());
        myCart.setTitle(datum.getProductName());
        myCart.setWeight(price.getProductType());
        myCart.setCost(price.getProductPrice());
        myCart.setDiscount(datum.getmDiscount());
        myCart.setMqty(datum.getMqty());

        int qrt = helper.getCard(myCart.getPid(), myCart.getCost());
        if (qrt != -1) {
            count[0] = qrt;
            bind.txtcount.setText(String.valueOf(count[0]));
            bind.lvlAddremove.setVisibility(View.VISIBLE);
            bind.lvlAddcart.setVisibility(View.GONE);
        } else {
            bind.lvlAddremove.setVisibility(View.GONE);
            bind.lvlAddcart.setVisibility(View.VISIBLE);
        }

        // ---- MINUS ----
        bind.imgMins.setOnClickListener(v -> {
            count[0] = Integer.parseInt(bind.txtcount.getText().toString());
            count[0]--;

            if (count[0] <= 0) {
                helper.deleteRData(myCart.getPid(), myCart.getCost());
                bind.lvlAddremove.setVisibility(View.GONE);
                bind.lvlAddcart.setVisibility(View.VISIBLE);
            } else {
                bind.txtcount.setText("" + count[0]);
                myCart.setQty(String.valueOf(count[0]));
                helper.insertData(myCart);
            }

            itemListFragment.updateItem();
        });

        // ---- PLUS ----
        bind.imgPlus.setOnClickListener(v -> {
            if (Integer.parseInt(bind.txtcount.getText().toString()) < datum.getMqty()) {

                count[0] = Integer.parseInt(bind.txtcount.getText().toString());
                count[0]++;

                bind.txtcount.setText("" + count[0]);
                myCart.setQty(String.valueOf(count[0]));
                helper.insertData(myCart);

                itemListFragment.updateItem();
            } else {
                Toast.makeText(mContext, "Exceeded the limit", Toast.LENGTH_SHORT).show();
            }
        });

        // ---- ADD BUTTON ----
        bind.lvlAddcart.setOnClickListener(v -> {
            bind.lvlAddcart.setVisibility(View.GONE);
            bind.lvlAddremove.setVisibility(View.VISIBLE);

            count[0] = 1;
            bind.txtcount.setText("1");
            myCart.setQty("1");

            helper.insertData(myCart);

            itemListFragment.updateItem();
        });

        parent.addView(bind.getRoot());
    }
}
