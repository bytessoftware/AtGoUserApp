package in.atgo.atgouser.adepter;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.databinding.ReleteditemAllCustomeBinding;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

public class ReletedItemAllAdp extends RecyclerView.Adapter<ReletedItemAllAdp.ViewHolder> {

    private final List<ProductItem> mData;
    private final LayoutInflater mInflater;
    private final ItemClickListener mClickListener;
    private final Context mContext;
    private final DatabaseHelper helper;
    private final SessionManager sessionManager;

    public ReletedItemAllAdp(Context context, List<ProductItem> data, ItemClickListener itemClickListener) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.mContext = context;
        this.mClickListener = itemClickListener;
        this.sessionManager = new SessionManager(mContext);
        this.helper = new DatabaseHelper(context);

        // Just to keep old logic of getting display size (not used but kept for safety)
        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null) {
            Display display = wm.getDefaultDisplay();
            Point size = new Point();
            display.getSize(size);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ReleteditemAllCustomeBinding binding =
                ReleteditemAllCustomeBinding.inflate(mInflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        ProductItem item = mData.get(position);

        holder.binding.priceoofer.setPaintFlags(holder.binding.priceoofer.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        // Stock check
        holder.binding.lvlOutofstock.setVisibility(item.getStock() == 0 ? View.VISIBLE : View.GONE);

        // Image load
        Glide.with(mContext)
                .load(APIClient.baseUrl + "/" + item.getProductImage())
                .thumbnail(Glide.with(mContext).load(R.drawable.lodingimage))
                .into(holder.binding.imgIcon);

        holder.binding.txtTitle.setText(item.getProductName());

        // Price & Discount
        String currency = sessionManager.getStringData(SessionManager.currncy);
        String originalPrice = item.getPrice().get(0).getProductPrice();

        if (item.getmDiscount() > 0) {
            double discountValue = (Double.parseDouble(originalPrice) / 100.0f) * item.getmDiscount();
            double finalPrice = Double.parseDouble(originalPrice) - discountValue;

            holder.binding.priceoofer.setText(currency + originalPrice);
            holder.binding.price.setText(currency + new DecimalFormat("##.##").format(finalPrice));
            holder.binding.lvlOffer.setVisibility(View.VISIBLE);
            holder.binding.txtOffer.setText(item.getmDiscount() + "% Off");

        } else {
            holder.binding.lvlOffer.setVisibility(View.GONE);
            holder.binding.priceoofer.setVisibility(View.GONE);
            holder.binding.price.setText(currency + originalPrice);
        }

        // Cart Button UI update
        int qty = helper.getCard(item.getId(), originalPrice);

        updateCartButtonUI(holder, qty);

        // Cart Add/Remove Click
        holder.binding.lvlCardbg.setOnClickListener(v -> {
            int quantity = helper.getCard(item.getId(), originalPrice);

            if (quantity >= 1) {
                helper.deleteRData(item.getId(), originalPrice);
                updateCartButtonUI(holder, 0);

            } else {
                MyCart cart = new MyCart();
                cart.setPid(item.getId());
                cart.setImage(item.getProductImage());
                cart.setTitle(item.getProductName());
                cart.setWeight(item.getPrice().get(0).getProductType());
                cart.setCost(originalPrice);
                cart.setQty("1");
                cart.setDiscount(item.getmDiscount());

                Log.e("Insert", "--> " + helper.insertData(cart));
                updateCartButtonUI(holder, 1);
            }
        });
    }

    private void updateCartButtonUI(ViewHolder holder, int qty) {
        if (qty >= 1) {
            holder.binding.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_red_shape));
            holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_minus_rounded));
        } else {
            holder.binding.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_green_plus));
            holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_plus_rounded));
        }
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        ReleteditemAllCustomeBinding binding;

        public ViewHolder(@NonNull ReleteditemAllCustomeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public interface ItemClickListener {
        void onItemClick(ProductItem productItem, int position);
    }
}
