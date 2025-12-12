package in.atgo.atgouser.adepter;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Point;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import in.atgo.atgouser.R;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.database.MyCart;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

import java.text.DecimalFormat;
import java.util.List;

public class ReletedItemAdp extends RecyclerView.Adapter<ReletedItemAdp.ViewHolder> {

    private final List<ProductItem> mData;
    private final LayoutInflater mInflater;
    private final ItemClickListener mClickListener;
    Context mContext;
    DatabaseHelper helper;
    SessionManager sessionManager;

    public ReletedItemAdp(Context context, List<ProductItem> data, ItemClickListener itemClickListener) {
        this.mInflater = LayoutInflater.from(context);
        this.mData = data;
        this.mContext = context;
        this.mClickListener = itemClickListener;
        sessionManager = new SessionManager(mContext);
        helper = new DatabaseHelper(context);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.releteditem_custome, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        ProductItem datum = mData.get(position);

        holder.priceoofer.setPaintFlags(holder.priceoofer.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        if (datum.getStock() == 0) holder.lvlOutofstock.setVisibility(View.VISIBLE);
        else holder.lvlOutofstock.setVisibility(View.GONE);

        Glide.with(mContext)
                .load(APIClient.baseUrl + "/" + datum.getProductImage())
                .thumbnail(Glide.with(mContext).load(R.drawable.lodingimage))
                .into(holder.imgIcon);

        holder.txtTitle.setText(datum.getProductName());

        if (datum.getmDiscount() > 0) {

            double res = (Double.parseDouble(datum.getPrice().get(0).getProductPrice()) / 100.0f) * datum.getmDiscount();
            res = Double.parseDouble(datum.getPrice().get(0).getProductPrice()) - res;

            holder.priceoofer.setText(sessionManager.getStringData(SessionManager.currncy) + datum.getPrice().get(0).getProductPrice());
            holder.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(res));

            holder.lvlOffer.setVisibility(View.VISIBLE);
            holder.txtOffer.setText(datum.getmDiscount() + "% Off");

        } else {
            holder.lvlOffer.setVisibility(View.GONE);
            holder.priceoofer.setVisibility(View.GONE);
            holder.txtPrice.setText(sessionManager.getStringData(SessionManager.currncy) + datum.getPrice().get(0).getProductPrice());
        }

        int qrt = helper.getCard(datum.getId(), datum.getPrice().get(0).getProductPrice());

        if (qrt >= 1) {
            holder.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_red_shape));
            holder.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_minus_rounded));
        } else {
            holder.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_green_plus));
            holder.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_plus_rounded));
        }

        holder.lvlCardbg.setOnClickListener(v -> {
            int qty = helper.getCard(datum.getId(), datum.getPrice().get(0).getProductPrice());

            if (qty >= 1) {
                helper.deleteRData(datum.getId(), datum.getPrice().get(0).getProductPrice());
                holder.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_green_plus));
                holder.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_plus_rounded));
            } else {

                MyCart myCart = new MyCart();
                myCart.setPid(datum.getId());
                myCart.setImage(datum.getProductImage());
                myCart.setTitle(datum.getProductName());
                myCart.setWeight(datum.getPrice().get(0).getProductType());
                myCart.setCost(datum.getPrice().get(0).getProductPrice());
                myCart.setQty("1");
                myCart.setDiscount(datum.getmDiscount());

                helper.insertData(myCart);

                holder.lvlCardbg.setBackground(mContext.getDrawable(R.drawable.bg_red_shape));
                holder.imgCard.setImageDrawable(mContext.getDrawable(R.drawable.ic_minus_rounded));
            }

            mClickListener.onItemClick();
        });

    }

    @Override
    public int getItemCount() {
        return mData.size();
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        TextView txtTitle, txtOffer, txtPrice, priceoofer;
        LinearLayout lvlOffer, lvlCardbg, lvlClick, lvlOutofstock;
        ImageView imgIcon, imgCard;

        ViewHolder(View itemView) {
            super(itemView);

            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtOffer = itemView.findViewById(R.id.txt_offer);
            txtPrice = itemView.findViewById(R.id.price);
            priceoofer = itemView.findViewById(R.id.priceoofer);

            lvlOffer = itemView.findViewById(R.id.lvl_offer);
            lvlCardbg = itemView.findViewById(R.id.lvl_cardbg);
            imgIcon = itemView.findViewById(R.id.img_icon);
            imgCard = itemView.findViewById(R.id.img_card);
            lvlClick = itemView.findViewById(R.id.lvl_click);
            lvlOutofstock = itemView.findViewById(R.id.lvl_outofstock);

            lvlClick.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null)
                mClickListener.onItemClick(mData.get(getAdapterPosition()), getAdapterPosition());
        }
    }


    public interface ItemClickListener {
        void onItemClick(ProductItem productItem, int position);

        void onItemClick();
    }

}
