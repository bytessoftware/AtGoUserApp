package in.atgo.atgouser.adepter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.AdapterView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.ItemDetailsActivity;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.fragment.ItemListFragment;
import in.atgo.atgouser.model.Price;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.model.SpinnerModel;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

public class ItemAdp1 extends RecyclerView.Adapter<ItemAdp1.ViewHolder> {

    private final List<ProductItem> mData;
    private final LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    private final Context mContext;
    private final SessionManager sessionManager;
    private final ItemListFragment itemListFragment = ItemListFragment.getInstance();

    public ItemAdp1(Context context, List<ProductItem> data) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.mContext = context;
        this.mContext.getSystemService(Context.WINDOW_SERVICE); // Keep display info if needed
        this.sessionManager = new SessionManager(mContext);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.releteditem_custome1, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ProductItem item = mData.get(position);

        holder.lvlOutofstock.setVisibility(item.getStock() == 0 ? View.VISIBLE : View.GONE);

        Glide.with(mContext)
                .load(APIClient.baseUrl + "/" + item.getProductImage())
                .thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize))
                .into(holder.imgIcon);

        holder.txtTitle.setText(item.getProductName());

        holder.imgIcon.setOnClickListener(v ->
                mContext.startActivity(
                        new Intent(mContext, ItemDetailsActivity.class)
                                .putExtra("MyClass", item)
                                .putParcelableArrayListExtra("MyList", item.getPrice())
                )
        );

        holder.lvlOffer.setVisibility(item.getmDiscount() > 0 ? View.VISIBLE : View.GONE);
        if (item.getmDiscount() > 0) {
            holder.txtOffer.setText(item.getmDiscount() + "% Off");
        }

        // Spinner setup
        List<SpinnerModel> spinnerList = new ArrayList<>();
        for (Price price : item.getPrice()) {
            spinnerList.add(new SpinnerModel(price, item.getmDiscount()));
        }

        SpinnerAdapter spinnerAdapter = new SpinnerAdapter(mContext, spinnerList);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner);
        holder.spinner.setAdapter(spinnerAdapter);
        holder.spinner.setPrompt(item.getProductName());

        holder.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                holder.txtSpinner.setText(item.getPrice().get(pos).getProductType());

                Price selectedPrice = item.getPrice().get(pos);
                if (item.getmDiscount() > 0) {
                    double discounted = Double.parseDouble(selectedPrice.getProductPrice()) * (100 - item.getmDiscount()) / 100;
                    holder.txtItemOffer.setVisibility(View.VISIBLE);
                    holder.txtItemOffer.setText(sessionManager.getStringData(SessionManager.currncy) + selectedPrice.getProductPrice());
                    holder.txtItemOffer.setPaintFlags(holder.txtItemOffer.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    holder.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(discounted));
                } else {
                    holder.txtItemOffer.setVisibility(View.GONE);
                    holder.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + selectedPrice.getProductPrice());
                }

                setCartControls(holder.lvlSubitem, item, selectedPrice);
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

        TextView txtTitle, txtOffer, txtItemOffer, txtPrice, txtSpinner;
        LinearLayout lvlSubitem, lvlOffer, lvlOutofstock;
        Spinner spinner;
        ImageView imgIcon;

        ViewHolder(View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtOffer = itemView.findViewById(R.id.txt_offer);
            txtItemOffer = itemView.findViewById(R.id.txt_item_offer);
            txtPrice = itemView.findViewById(R.id.txt_price);
            txtSpinner = itemView.findViewById(R.id.txtSpinner);
            lvlSubitem = itemView.findViewById(R.id.lvl_subitem);
            lvlOffer = itemView.findViewById(R.id.lvl_offer);
            lvlOutofstock = itemView.findViewById(R.id.lvl_outofstock);
            spinner = itemView.findViewById(R.id.spinner);
            imgIcon = itemView.findViewById(R.id.img_icon);

            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null) mClickListener.onItemClick(view, getAdapterPosition());
        }
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }

    private void setCartControls(LinearLayout container, ProductItem item, Price price) {
        container.removeAllViews();
        final int[] count = {0};
        DatabaseHelper helper = new DatabaseHelper(mContext);

        LayoutInflater inflater = LayoutInflater.from(mContext);
        View view = inflater.inflate(R.layout.custome_prize, null);

        TextView txtCount = view.findViewById(R.id.txtcount);
        LinearLayout lvlAddRemove = view.findViewById(R.id.lvl_addremove);
        LinearLayout lvlAddCart = view.findViewById(R.id.lvl_addcart);
        LinearLayout btnMinus = view.findViewById(R.id.img_mins);
        LinearLayout btnPlus = view.findViewById(R.id.img_plus);

        MyCart cart = new MyCart();
        cart.setPid(item.getId());
        cart.setImage(item.getProductImage());
        cart.setTitle(item.getProductName());
        cart.setWeight(price.getProductType());
        cart.setCost(price.getProductPrice());
        cart.setDiscount(item.getmDiscount());
        cart.setMqty(item.getMqty());

        int qty = helper.getCard(cart.getPid(), cart.getCost());
        if (qty != -1) {
            count[0] = qty;
            txtCount.setText(String.valueOf(count[0]));
            lvlAddRemove.setVisibility(View.VISIBLE);
            lvlAddCart.setVisibility(View.GONE);
        } else {
            lvlAddRemove.setVisibility(View.GONE);
            lvlAddCart.setVisibility(View.VISIBLE);
        }

        btnMinus.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtCount.getText().toString()) - 1;
            if (count[0] <= 0) {
                txtCount.setText("0");
                lvlAddRemove.setVisibility(View.GONE);
                lvlAddCart.setVisibility(View.VISIBLE);
                helper.deleteRData(cart.getPid(), cart.getCost());
            } else {
                txtCount.setText(String.valueOf(count[0]));
                cart.setQty(String.valueOf(count[0]));
                helper.insertData(cart);
            }
            itemListFragment.updateItem();
        });

        btnPlus.setOnClickListener(v -> {
            int current = Integer.parseInt(txtCount.getText().toString());
            if (current < item.getMqty()) {
                count[0] = current + 1;
                txtCount.setText(String.valueOf(count[0]));
                cart.setQty(String.valueOf(count[0]));
                helper.insertData(cart);
                itemListFragment.updateItem();
            } else {
                Toast.makeText(mContext, "Exceeded the limit", Toast.LENGTH_SHORT).show();
            }
        });

        lvlAddCart.setOnClickListener(v -> {
            lvlAddCart.setVisibility(View.GONE);
            lvlAddRemove.setVisibility(View.VISIBLE);
            count[0] = Integer.parseInt(txtCount.getText().toString()) + 1;
            txtCount.setText(String.valueOf(count[0]));
            cart.setQty(String.valueOf(count[0]));
            helper.insertData(cart);
            itemListFragment.updateItem();
        });

        container.addView(view);
    }
}
