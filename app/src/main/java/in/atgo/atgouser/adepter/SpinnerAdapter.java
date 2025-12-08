package in.atgo.atgouser.adepter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import in.atgo.atgouser.R;
import in.atgo.atgouser.model.Price;
import in.atgo.atgouser.model.SpinnerModel;
import in.atgo.atgouser.utils.SessionManager;

public class SpinnerAdapter  extends ArrayAdapter<SpinnerModel> {
    private Context mContext;
    private List<Price> categoryList=new ArrayList<>();
    SessionManager sessionManager;
    public SpinnerAdapter(@NonNull Context context, List<SpinnerModel> categoryList) {
        super(context,0,categoryList);
       /* this.mContext = mContext;
        this.categoryList = categoryList;*/
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public TextView title1;
        public TextView title2;



        public MyViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.txt_apply);
            title1 = (TextView) view.findViewById(R.id.txt_apply1);
            title2 = (TextView) view.findViewById(R.id.txt_apply2);
        }
    }
    @NonNull
    @Override
    public View getView(int position, @Nullable
            View convertView, @NonNull ViewGroup parent)
    {
        return initView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, @Nullable
            View convertView, @NonNull ViewGroup parent)
    {
        return initView(position, convertView, parent);
    }

    private View initView(int position, View convertView,
                          ViewGroup parent)
    {
        // It is used to set our custom view.
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_spinner, parent, false);
        }
        sessionManager = new SessionManager(getContext());
        TextView title = (TextView) convertView.findViewById(R.id.txt_apply1);
        TextView title1 = (TextView) convertView.findViewById(R.id.txt_apply2);
        TextView title2 = (TextView) convertView.findViewById(R.id.txt_apply3);

      //  Price category = categoryList.get(position);
        SpinnerModel category= getItem(position);
        title.setText(category.getPrice().getProductType());

        // It is used the name to the TextView when the
        // current item is not null.
        if (category != null) {
            if (category.getDiscount() > 0) {
                double res = (Double.parseDouble(category.getPrice().getProductPrice()) / 100.0f) * category.getDiscount();
                res = Double.parseDouble(category.getPrice().getProductPrice()) - res;
                title1.setText(sessionManager.getStringData(SessionManager.currncy) + category.getPrice().getProductPrice());
                title1.setPaintFlags(title1.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                title2.setText(sessionManager.getStringData(SessionManager.currncy) + new DecimalFormat("##.##").format(res));
                title1.setText(sessionManager.getStringData(SessionManager.currncy) + category.getPrice().getProductPrice());
            } else {
                title1.setVisibility(View.GONE);
                title2.setText(sessionManager.getStringData(SessionManager.currncy) + category.getPrice().getProductPrice());
            }

        }
        return convertView;
    }
}

