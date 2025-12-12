package in.atgo.atgouser.adepter;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ItemCouponBinding;
import in.atgo.atgouser.model.Couponlist;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.utils.SessionManager;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class CouponAdp extends RecyclerView.Adapter<CouponAdp.MyViewHolder> {


    private Context mContext;
    private List<Couponlist> couponlists;
    private RecyclerTouchListener listener;
    private int amount;
    SessionManager sessionManager;
    public interface RecyclerTouchListener {
        public void onClickItem(View v, Couponlist coupon);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ItemCouponBinding binding;
        public MyViewHolder(ItemCouponBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public CouponAdp(Context mContext, List<Couponlist> categoryList, final RecyclerTouchListener listener, int amount) {
        this.mContext = mContext;
        this.couponlists = categoryList;
        this.listener = listener;
        this.amount = amount;
        sessionManager=new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemCouponBinding binding = ItemCouponBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {

        Couponlist coupon = couponlists.get(position);
        Glide.with(mContext).load(APIClient.baseUrl + "/" + coupon.getCImg()).thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize)).into(holder.binding.imgCode);

        if (amount < coupon.getMinAmt()) {
            holder.binding.txtApply.setTextColor(mContext.getResources().getColor(R.color.colorGrey1));
            holder.binding.txtApply.setEnabled(false);
        } else {
            holder.binding.txtApply.setEnabled(true);
            holder.binding.txtApply.setTextColor(mContext.getResources().getColor(R.color.colorWhite));

        }
        holder.binding.txtApply.setText(sessionManager.getStringData(SessionManager.curruncy)+" "+coupon.getCValue());
        holder.binding.txtCoupon.setText("" + coupon.getCouponCode());
        holder.binding.txtTitel.setText("" + coupon.getCouponTitle());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            holder.binding.txtDesc.setText(Html.fromHtml(coupon.getCDesc(), Html.FROM_HTML_MODE_COMPACT));
        } else {
            holder.binding.txtDesc.setText(Html.fromHtml(coupon.getCDesc()));
        }
        makeTextViewResizable(holder.binding.txtDesc, 3, "See More", true);
        holder.binding.txtApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClickItem(v, coupon);
            }
        });
    }

    @Override
    public int getItemCount() {
        return couponlists.size();
    }


    public static void makeTextViewResizable(final TextView tv, final int maxLine, final String expandText, final boolean viewMore) {

        if (tv.getTag() == null) {
            tv.setTag(tv.getText());
        }
        ViewTreeObserver vto = tv.getViewTreeObserver();
        vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {

            @SuppressWarnings("deprecation")
            @Override
            public void onGlobalLayout() {

                ViewTreeObserver obs = tv.getViewTreeObserver();
                obs.removeGlobalOnLayoutListener(this);
                if (maxLine == 0) {
                    int lineEndIndex = tv.getLayout().getLineEnd(0);
                    String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                    tv.setText(text);
                    tv.setMovementMethod(LinkMovementMethod.getInstance());
                    tv.setText(
                            addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                    viewMore), TextView.BufferType.SPANNABLE);
                } else if (maxLine > 0 && tv.getLineCount() >= maxLine) {
                    int lineEndIndex = tv.getLayout().getLineEnd(maxLine - 1);
                    String text = tv.getText().subSequence(0, lineEndIndex - expandText.length() + 1) + " " + expandText;
                    tv.setText(text);
                    tv.setMovementMethod(LinkMovementMethod.getInstance());
                    tv.setText(
                            addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, maxLine, expandText,
                                    viewMore), TextView.BufferType.SPANNABLE);
                } else {
                    int lineEndIndex = tv.getLayout().getLineEnd(tv.getLayout().getLineCount() - 1);
                    String text = tv.getText().subSequence(0, lineEndIndex) + " " + expandText;
                    tv.setText(text);
                    tv.setMovementMethod(LinkMovementMethod.getInstance());
                    tv.setText(
                            addClickablePartTextViewResizable(Html.fromHtml(tv.getText().toString()), tv, lineEndIndex, expandText,
                                    viewMore), TextView.BufferType.SPANNABLE);
                }
            }
        });

    }

    private static SpannableStringBuilder addClickablePartTextViewResizable(final Spanned strSpanned, final TextView tv,
                                                                            final int maxLine, final String spanableText, final boolean viewMore) {
        String str = strSpanned.toString();
        SpannableStringBuilder ssb = new SpannableStringBuilder(strSpanned);

        if (str.contains(spanableText)) {


            ssb.setSpan(new MySpannable(false){
                @Override
                public void onClick(View widget) {
                    if (viewMore) {
                        tv.setLayoutParams(tv.getLayoutParams());
                        tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                        tv.invalidate();
                        makeTextViewResizable(tv, -1, "See Less", false);
                    } else {
                        tv.setLayoutParams(tv.getLayoutParams());
                        tv.setText(tv.getTag().toString(), TextView.BufferType.SPANNABLE);
                        tv.invalidate();
                        makeTextViewResizable(tv, 3, ".. See More", true);
                    }
                }
            }, str.indexOf(spanableText), str.indexOf(spanableText) + spanableText.length(), 0);

        }
        return ssb;

    }
    public static class MySpannable extends ClickableSpan {

        private boolean isUnderline = true;

        /**
         * Constructor
         */
        public MySpannable(boolean isUnderline) {
            this.isUnderline = isUnderline;
        }

        @Override
        public void updateDrawState(TextPaint ds) {
            ds.setUnderlineText(isUnderline);
            ds.setColor(Color.parseColor("#ffce33"));
        }

        @Override
        public void onClick(View widget) {


        }
    }
}