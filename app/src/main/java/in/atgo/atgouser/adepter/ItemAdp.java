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

import androidx.annotation.NonNull;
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
import in.atgo.atgouser.databinding.ItemCustomeBinding;
import in.atgo.atgouser.fragment.ItemListFragment;
import in.atgo.atgouser.model.Price;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.model.SpinnerModel;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

public class ItemAdp extends RecyclerView.Adapter<ItemAdp.ViewHolder> {

    private final List<ProductItem> mData;
    private final LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    private final Context mContext;
    private final SessionManager sessionManager;

    public ItemAdp(Context context, List<ProductItem> data) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.mContext = context;

        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);

        sessionManager = new SessionManager(mContext);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomeBinding binding = ItemCustomeBinding.inflate(mInflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductItem datum = mData.get(position);

        if (datum.getStock() == 0) {
            holder.binding.lvlOutofstock.setVisibility(View.VISIBLE);
        } else {
            holder.binding.lvlOutofstock.setVisibility(View.GONE);
        }

        Glide.with(mContext)
                .load(APIClient.baseUrl + "/" + datum.getProductImage())
                .thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize))
                .into(holder.binding.imgIcon);

        holder.binding.txtTitle.setText(datum.getProductName());

        holder.binding.imgIcon.setOnClickListener(v -> {
            Intent intent = new Intent(mContext, ItemDetailsActivity.class);
            intent.putExtra("MyClass", datum);
            intent.putParcelableArrayListExtra("MyList", datum.getPrice());
            mContext.startActivity(intent);
        });

        if (datum.getmDiscount() > 0) {
            holder.binding.lvlOffer.setVisibility(View.VISIBLE);
            holder.binding.txtOffer.setText(datum.getmDiscount() + "% Off");
        } else {
            holder.binding.lvlOffer.setVisibility(View.GONE);
        }

        // Spinner setup
        List<SpinnerModel> arrayList = new ArrayList<>();
        for (Price p : datum.getPrice()) {
            arrayList.add(new SpinnerModel(p, datum.getmDiscount()));
        }

        SpinnerAdapter dataAdapter = new SpinnerAdapter(mContext, arrayList);
        dataAdapter.setDropDownViewResource(R.layout.item_spinner);

        holder.binding.spinner.setAdapter(dataAdapter);
        holder.binding.spinner.setPrompt(datum.getProductName());

        holder.binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {

                holder.binding.txtSpinner.setText(datum.getPrice().get(pos).getProductType());

                Price selectedPrice = datum.getPrice().get(pos);

                if (datum.getmDiscount() > 0) {
                    double res = (Double.parseDouble(selectedPrice.getProductPrice()) / 100.0f) * datum.getmDiscount();
                    res = Double.parseDouble(selectedPrice.getProductPrice()) - res;

                    holder.binding.txtItemOffer.setVisibility(View.VISIBLE);
                    holder.binding.txtItemOffer.setText(sessionManager.getStringData(SessionManager.currncy)
                            + selectedPrice.getProductPrice());
                    holder.binding.txtItemOffer.setPaintFlags(Paint.STRIKE_THRU_TEXT_FLAG);

                    holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy)
                            + new DecimalFormat("##.##").format(res));

                } else {
                    holder.binding.txtItemOffer.setVisibility(View.GONE);
                    holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy)
                            + selectedPrice.getProductPrice());
                }

                setJoinPlayerList(holder.binding.lvlSubitem, datum, selectedPrice);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        ItemCustomeBinding binding;

        public ViewHolder(ItemCustomeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (mClickListener != null)
                mClickListener.onItemClick(v, getAdapterPosition());
        }
    }

    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    private void setJoinPlayerList(ViewGroup lnrView, ProductItem datum, Price price) {

        lnrView.removeAllViews();
        final int[] count = {0};
        DatabaseHelper helper = new DatabaseHelper(mContext);

        CustomePrizeBinding bind = CustomePrizeBinding.inflate(mInflater);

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
            bind.txtcount.setText("" + count[0]);
            bind.lvlAddremove.setVisibility(View.VISIBLE);
            bind.lvlAddcart.setVisibility(View.GONE);
        } else {
            bind.lvlAddremove.setVisibility(View.GONE);
            bind.lvlAddcart.setVisibility(View.VISIBLE);
        }

        bind.imgMins.setOnClickListener(v -> {
            count[0] = Integer.parseInt(bind.txtcount.getText().toString());
            count[0]--;

            if (count[0] <= 0) {
                bind.lvlAddremove.setVisibility(View.GONE);
                bind.lvlAddcart.setVisibility(View.VISIBLE);
                helper.deleteRData(myCart.getPid(), myCart.getCost());
            } else {
                bind.txtcount.setText("" + count[0]);
                myCart.setQty("" + count[0]);
                helper.insertData(myCart);
            }

            ItemListFragment.itemListFragment.updateItem();
        });

        bind.imgPlus.setOnClickListener(v -> {
            if (Integer.parseInt(bind.txtcount.getText().toString()) < datum.getMqty()) {
                count[0]++;
                bind.txtcount.setText("" + count[0]);
                myCart.setQty("" + count[0]);
                helper.insertData(myCart);
                ItemListFragment.itemListFragment.updateItem();

            } else {
                Toast.makeText(mContext, "Exceeded the limit", Toast.LENGTH_SHORT).show();
            }
        });

        bind.lvlAddcart.setOnClickListener(v -> {
            bind.lvlAddcart.setVisibility(View.GONE);
            bind.lvlAddremove.setVisibility(View.VISIBLE);

            count[0]++;
            bind.txtcount.setText("" + count[0]);
            myCart.setQty("" + count[0]);
            helper.insertData(myCart);
            ItemListFragment.itemListFragment.updateItem();
        });

        lnrView.addView(bind.getRoot());
    }
}
