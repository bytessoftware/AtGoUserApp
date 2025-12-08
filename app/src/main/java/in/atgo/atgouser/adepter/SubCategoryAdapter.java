package in.atgo.atgouser.adepter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.fragment.ItemListFragment;
import in.atgo.atgouser.model.SubcatItem;
import in.atgo.atgouser.retrofit.APIClient;

public class SubCategoryAdapter extends RecyclerView.Adapter<SubCategoryAdapter.MyViewHolder> {
    private Context mContext;
    private List<SubcatItem> categoryList;
    public int selectedItem=0;

    public SubCategoryAdapter(Context mContext, List<SubcatItem> categoryList) {
        this.mContext = mContext;
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public SubCategoryAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.subcat_layout, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SubCategoryAdapter.MyViewHolder holder, int position) {
      SubcatItem category = categoryList.get(position);
      holder.subCatTitle.setText(category.getName() + "(" + category.getCount() + ")");
      Glide.with(mContext).load(APIClient.baseUrl + "/" + category.getImg()).thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize)).into(holder.img);
      holder.line.setVisibility(View.GONE);
        if (selectedItem == position) {
            holder.line.setVisibility(View.VISIBLE);
        }
      holder.itemView.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View view) {
              Intent intent = new Intent("custom-message");
              //            intent.putExtra("quantity",Integer.parseInt(quantity.getText().toString()));
              intent.putExtra("CategoryId",categoryList.get(position).getCatId());
              intent.putExtra("SubCategoryId",categoryList.get(position).getId());
              LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
              holder.line.setVisibility(View.VISIBLE);

              int previousItem = selectedItem;
              selectedItem = position;
              notifyItemChanged(previousItem);
              notifyItemChanged(position);
              //CategoryId
          }
      });

    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView subCatTitle;
        public ImageView img;
        public View line;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            subCatTitle = (TextView) itemView.findViewById(R.id.title);
            img = itemView.findViewById(R.id.Scimg);
            line = itemView.findViewById(R.id.lineView);
        }
    }


}
