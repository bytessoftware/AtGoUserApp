package in.atgo.atgouser.adepter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.model.NoticeL;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.MyViewHolder> {
    private Context mContext;
    private List<NoticeL> categoryList;




    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;public TextView title2;


        public MyViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.txt_apply1);
            title2 = (TextView) view.findViewById(R.id.txt_apply2);
        }
    }

    public NoticeAdapter(Context mContext, List<NoticeL> categoryList) {
        this.mContext = mContext;
        this.categoryList = categoryList;

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notice, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {

        NoticeL category = categoryList.get(position);
        holder.title.setText(category.getName());
        holder.title2.setText(category.getDetails());

    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }
}