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
import in.atgo.atgouser.R;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.databinding.ReleteditemDaynemicCustomeBinding;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

import java.text.DecimalFormat;
import java.util.List;

public class ReletedItemDaynamicAdp extends RecyclerView.Adapter<ReletedItemDaynamicAdp.ViewHolder> {
    private List<ProductItem>  mData;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    Context mContext;
    DatabaseHelper helper;
    SessionManager sessionManager;
    public ReletedItemDaynamicAdp(Context context, List<ProductItem> data, ItemClickListener itemClickListener) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.mContext = context;
        this.mClickListener = itemClickListener;
        sessionManager=new SessionManager(mContext);
        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        helper = new DatabaseHelper(context);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ReleteditemDaynemicCustomeBinding binding =
                ReleteditemDaynemicCustomeBinding.inflate(mInflater, parent, false);
        return new ViewHolder(binding);
    }
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.binding.priceoofer.setPaintFlags(holder.binding.priceoofer.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        ProductItem datum = mData.get(position);
        if (datum.getStock() == 0) {
            holder.binding.lvlOutofstock.setVisibility(View.VISIBLE);
        } else {
            holder.binding.lvlOutofstock.setVisibility(View.GONE);
        }
        Glide.with(mContext).load(APIClient.baseUrl + "/" + datum.getProductImage()).thumbnail(Glide.with(mContext).load(R.drawable.lodingimage)).into(holder.binding.imgIcon);
        holder.binding.txtTitle.setText("" + datum.getProductName());
        if (datum.getmDiscount() > 0) {
            double  res = (Double.parseDouble(datum.getPrice().get(0).getProductPrice()) / 100.0f)* datum.getmDiscount();
            res = Integer.parseInt(datum.getPrice().get(0).getProductPrice()) - res;
            holder.binding.priceoofer.setText(sessionManager.getStringData(SessionManager.currncy)  + datum.getPrice().get(0).getProductPrice());
            holder.binding.price.setText(sessionManager.getStringData(SessionManager.currncy)  + new DecimalFormat("##.##").format(res));
            holder.binding.lvlOffer.setVisibility(View.VISIBLE);
            holder.binding.txtOffer.setText(datum.getmDiscount() + "% Off");
        } else {
            holder.binding.lvlOffer.setVisibility(View.GONE);
            holder.binding.priceoofer.setVisibility(View.GONE);
            holder.binding.price.setText(sessionManager.getStringData(SessionManager.currncy)  + datum.getPrice().get(0).getProductPrice());
        }
        int qrt = helper.getCard(datum.getId(), datum.getPrice().get(0).getProductPrice());
        if (qrt >= 1) {
            holder.binding.lvlCardbg.setBackground(mContext.getResources().getDrawable(R.drawable.bg_red_shape));
            holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_minus_rounded));
        } else {
            holder.binding.lvlCardbg.setBackground(mContext.getResources().getDrawable(R.drawable.bg_green_plus));
            holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_plus_rounded));
        }
        holder.binding.lvlCardbg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int qrt = helper.getCard(datum.getId(), datum.getPrice().get(0).getProductPrice());
                if (qrt >= 1) {
                    helper.deleteRData(datum.getId(),datum.getPrice().get(0).getProductPrice());
                    holder.binding.lvlCardbg.setBackground(mContext.getResources().getDrawable(R.drawable.bg_green_plus));
                    holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_plus_rounded));
                } else {

                    MyCart myCart = new MyCart();
                    myCart.setPid(datum.getId());
                    myCart.setImage(datum.getProductImage());
                    myCart.setTitle(datum.getProductName());
                    myCart.setWeight(datum.getPrice().get(0).getProductType());
                    myCart.setCost(datum.getPrice().get(0).getProductPrice());
                    myCart.setQty("1");
                    myCart.setDiscount(datum.getmDiscount());
                    Log.e("INsert", "--> " + helper.insertData(myCart));
                    holder.binding.lvlCardbg.setBackground(mContext.getResources().getDrawable(R.drawable.bg_red_shape));
                    holder.binding.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_minus_rounded));
                }

            }
        });
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        final ReleteditemDaynemicCustomeBinding binding;

        public ViewHolder(@NonNull ReleteditemDaynemicCustomeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public interface ItemClickListener {
        void onItemClick(ProductItem productItem, int position);
    }
}