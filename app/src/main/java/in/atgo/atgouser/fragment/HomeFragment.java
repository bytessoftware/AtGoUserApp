package in.atgo.atgouser.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import in.atgo.atgouser.R;
import in.atgo.atgouser.activity.HomeActivity;
import in.atgo.atgouser.activity.ItemDetailsActivity;
import in.atgo.atgouser.adepter.CategoryAdp;
import in.atgo.atgouser.adepter.ItemAdp1;
import in.atgo.atgouser.adepter.ItemAdp2;
import in.atgo.atgouser.adepter.NoticeAdapter;
import in.atgo.atgouser.adepter.ReletedItemAdp;
import in.atgo.atgouser.adepter.ReletedItemDaynamicAdp;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.model.BannerItem;
import in.atgo.atgouser.model.BannerItemC;
import in.atgo.atgouser.model.CatItem;
import in.atgo.atgouser.model.DynamicData;
import in.atgo.atgouser.model.Flashsalelist;
import in.atgo.atgouser.model.Home;
import in.atgo.atgouser.model.HomeC;
import in.atgo.atgouser.model.Notice;
import in.atgo.atgouser.model.NoticeL;
import in.atgo.atgouser.model.ProductItem;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.retrofit.APIClient;
import in.atgo.atgouser.retrofit.GetResult;
import in.atgo.atgouser.utils.AutoScrollViewPager;
import in.atgo.atgouser.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import in.atgo.atgouser.utils.Utiles;
import retrofit2.Call;

public class HomeFragment extends Fragment implements CategoryAdp.RecyclerTouchListener, ReletedItemAdp.ItemClickListener, GetResult.MyListener, ReletedItemDaynamicAdp.ItemClickListener {
    @BindView(R.id.viewPager)
    AutoScrollViewPager viewPager;

    @BindView(R.id.tabview)
    TabLayout tabview;

    @BindView(R.id.viewPagerC)
    RecyclerView viewPagerC;
/*
 @BindView(R.id.viewPagerC)
    AutoScrollViewPager viewPagerC;
*/

    @BindView(R.id.tabviewC)
    TabLayout tabviewC;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;
    @BindView(R.id.recycler_releted)
    RecyclerView recyclerReleted;
    @BindView(R.id.recycler_viewN)
    RecyclerView recycler_viewN;
    @BindView(R.id.lvl_selected)
    LinearLayout lvlSelected;
    @BindView(R.id.lvl_flassel)
    LinearLayout lvlFlassel;
    Unbinder unbinder;
    @BindView(R.id.scl_main)
    ScrollView sclMain;
    @BindView(R.id.lvl_mantanasmode)
    LinearLayout lvlMantanasmode;
    private Context mContext;
    CategoryAdp adapter;
    ReletedItemAdp adapterReletedi;
    ItemAdp1 itemAdp1;
    ItemAdp2 itemAdp2;
    List<CatItem> categoryList;
    List<NoticeL> noticeLList;
    List<BannerItem> bannerDatumList;
    List<BannerItemC> offerDatumList;
    public HomeFragment homeListFragment;
    SessionManager sessionManager;
    User user;
    List<DynamicData> dynamicDataList = new ArrayList<>();
    ReletedItemAdp reletedItemAdp;
    DatabaseHelper databaseHelper;
    Handler mHandler;
     Runnable SCROLLING_RUNNABLE;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        unbinder = ButterKnife.bind(this, view);
        bannerDatumList = new ArrayList<>();
        sessionManager = new SessionManager(mContext);
        databaseHelper = new DatabaseHelper(getActivity());

        homeListFragment = this;
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        LinearLayoutManager mLayoutManager1 = new LinearLayoutManager(mContext);
      //  GridLayoutManager mLayoutManager1 = new GridLayoutManager(mContext,2);
        mLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerReleted.setLayoutManager(mLayoutManager1);
     /*   LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(mContext);
      //  GridLayoutManager mLayoutManager2 = new GridLayoutManager(mContext,2);
        mLayoutManager2.setOrientation(LinearLayoutManager.HORIZONTAL);
        recycler_viewN.setLayoutManager(mLayoutManager2);*/
        LinearLayoutManager mLayoutManager3 = new LinearLayoutManager(mContext);
        mLayoutManager3.setOrientation(LinearLayoutManager.HORIZONTAL);
        viewPagerC.setLayoutManager(mLayoutManager3);
        categoryList = new ArrayList<>();
        adapter = new CategoryAdp(mContext, categoryList, this);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(adapter);
       // adapterReletedi = new ReletedItemAdp(mContext, Utiles.productItems, this);
        itemAdp2 = new ItemAdp2(mContext, Utiles.productItems);
        recyclerReleted.setItemAnimator(new DefaultItemAnimator());
        recyclerReleted.setAdapter(itemAdp2);
        user = sessionManager.getUserDetails();
        viewPagerC.setNestedScrollingEnabled(false);
        viewPagerC.setItemAnimator(new DefaultItemAnimator());


        mHandler= new Handler(Looper.getMainLooper());
        SCROLLING_RUNNABLE = new Runnable() {

            @Override
            public void run() {
                try {
                    recycler_viewN.smoothScrollToPosition(adapter.getItemCount());
                    mHandler.postDelayed(this, 10);
                }catch (Exception e){

                }

            }
        };

        getHome();
        getOfferSlider();
        getNotices();
        return view;
    }

    private void setJoinPlayrList(LinearLayout lnrView, List<DynamicData> dataList) {
        lnrView.removeAllViews();
        for (int i = 0; i < dataList.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(getActivity());
            View view = inflater.inflate(R.layout.list_home_item, null);
            TextView itemTitle = view.findViewById(R.id.itemTitle);
            RecyclerView recyclerViewList = view.findViewById(R.id.recycler_view_list);
            itemTitle.setText(dataList.get(i).getTitle());
            ItemAdp2 itemAdp = new ItemAdp2(mContext, dataList.get(i).getDynamicItems());
            recyclerViewList.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
            recyclerViewList.setAdapter(itemAdp);
          /*  ReletedItemDaynamicAdp itemAdp = new ReletedItemDaynamicAdp(mContext, dataList.get(i).getDynamicItems(), this);
            recyclerViewList.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
            recyclerViewList.setAdapter(itemAdp);*/
            lnrView.addView(view);
        }
    }

    public void setFlaseList(LinearLayout lnrView, List<Flashsalelist> dataList) {

        lnrView.removeAllViews();
        for (int i = 0; i < dataList.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(getActivity());
            View view = inflater.inflate(R.layout.list_home_flasitem, null);
            TextView itemTitle = view.findViewById(R.id.itemTitle);
            TextView day = view.findViewById(R.id.txt_day);
            TextView hours = view.findViewById(R.id.txt_hours);
            TextView mits = view.findViewById(R.id.txt_mits);
            TextView secound = view.findViewById(R.id.txt_secound);

            TextView txtViewllproduct = view.findViewById(R.id.txt_viewllproduct);
            RecyclerView recycler_view_list = view.findViewById(R.id.recycler_view_list);
            if (dataList.size() != 0) {
                countDownStart(day, hours, mits, secound, dataList.get(i).getEnddatetime());
                itemTitle.setText(dataList.get(i).getName());
                ItemAdp2 itemAdp = new ItemAdp2(mContext, dataList.get(i).getProductData());
                recycler_view_list.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                recycler_view_list.setAdapter(itemAdp);

              /*  ReletedItemDaynamicAdp itemAdp = new ReletedItemDaynamicAdp(mContext, dataList.get(i).getProductData(),  this);
                recycler_view_list.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                recycler_view_list.setAdapter(itemAdp);*/
                lnrView.addView(view);
            }

        }
    }
    private Runnable runnable;
    private Handler handler = new Handler();

    private String dateFormat = "yyyy-MM-dd HH:mm:ss";
    private void countDownStart(TextView d, TextView h, TextView m, TextView s, String EVENT_DATE_TIME) {
        runnable = new Runnable() {
            @Override
            public void run() {
                try {
                    handler.postDelayed(this, 1000);
                    SimpleDateFormat dateFormat = new SimpleDateFormat(HomeFragment.this.dateFormat);
                    Date event_date = dateFormat.parse(EVENT_DATE_TIME);
                    Date current_date = new Date();
                    if (!current_date.after(event_date)) {
                        long diff = event_date.getTime() - current_date.getTime();
                        long Days = diff / (24 * 60 * 60 * 1000);
                        long Hours = diff / (60 * 60 * 1000) % 24;
                        long Minutes = diff / (60 * 1000) % 60;
                        long Seconds = diff / 1000 % 60;
                        //

                        d.setText(String.format("%02d", Days));
                        h.setText(String.format("%02d", Hours));
                        m.setText(String.format("%02d", Minutes));
                        s.setText(String.format("%02d", Seconds));

                    } else {

                        handler.removeCallbacks(runnable);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        handler.postDelayed(runnable, 0);
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }
	 @Override
    public void onItemClick() {
    }
    @Override
    public void onClickItem(String titel, int position) {
        HomeActivity.homeActivity.showMenu();
        Bundle args = new Bundle();
        args.putInt("id", position);
        args.putString("titel", titel);
        Fragment fragment = new SubCategoryFragment();
        fragment.setArguments(args);
        HomeActivity.getInstance().callFragment(fragment);
    }
    @Override
    public void onLongClickItem(View v, int position) {
        Log.e("posiotn", "" + position);
    }

    @Override
    public void onItemClick(ProductItem productItem, int position) {

        mContext.startActivity(new Intent(mContext, ItemDetailsActivity.class).putExtra("MyClass", productItem).putParcelableArrayListExtra("MyList", productItem.getPrice()));
    }

    @OnClick({R.id.txt_viewll, R.id.txt_viewllproduct})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.txt_viewll:
                CategoryFragment fragment = new CategoryFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable("arraylist", (Serializable) categoryList);
                fragment.setArguments(bundle);
                HomeActivity.getInstance().callFragment(fragment);
                break;
            case R.id.txt_viewllproduct:
                PopularFragment fragmentp = new PopularFragment();
                HomeActivity.getInstance().callFragment(fragmentp);
                break;
            default:

                break;
        }
    }


    public class MyCustomPagerAdapter extends PagerAdapter {
        Context context;
        List<BannerItem> bannerDatumList;
        LayoutInflater layoutInflater;

        public MyCustomPagerAdapter(Context context, List<BannerItem> bannerDatumList) {
            this.context = context;
            this.bannerDatumList = bannerDatumList;
            layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        }

        @Override
        public int getCount() {
            return bannerDatumList.size();
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == ((LinearLayout) object);
        }

        @Override
        public Object instantiateItem(ViewGroup container, final int position) {
            View itemView = layoutInflater.inflate(R.layout.item_banner, container, false);
            ImageView imageView = (ImageView) itemView.findViewById(R.id.imageView);
            Glide.with(mContext).load(APIClient.baseUrl + "/" + bannerDatumList.get(position).getBimg()).placeholder(R.drawable.empty).into(imageView);
            container.addView(itemView);
            imageView.setOnClickListener(v -> {
                if (!bannerDatumList.get(position).getCid().equalsIgnoreCase("0")) {
                    HomeActivity.homeActivity.showMenu();
                    Bundle args = new Bundle();
                    args.putInt("id", Integer.parseInt(bannerDatumList.get(position).getCid()));
                    Fragment fragment = new SubCategoryFragment();
                    fragment.setArguments(args);
                    HomeActivity.getInstance().callFragment(fragment);
                }
            });
            return itemView;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((LinearLayout) object);
        }
    }
    public class CouponAd extends RecyclerView.Adapter<CouponAd.MyViewHolder> {
        Context context;
        List<BannerItemC> bannerDatumList;


        public class MyViewHolder extends RecyclerView.ViewHolder {

            ImageView imageView;

            public MyViewHolder(View view) {
                super(view);
                imageView = view.findViewById(R.id.imageView);

            }
        }

        public CouponAd(Context context, List<BannerItemC> bannerDatumList) {
            this.context = context;
            this.bannerDatumList = bannerDatumList;

        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_banner, parent, false);
            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, int position) {

            Glide.with(mContext).load(APIClient.baseUrl + "/" + bannerDatumList.get(position).getBimg()).placeholder(R.drawable.empty).into(holder.imageView);

            holder.imageView.setOnClickListener(v -> {
                if (!bannerDatumList.get(position).getCid().equalsIgnoreCase("0")) {
                    HomeActivity.homeActivity.showMenu();
                    Bundle args = new Bundle();
                    args.putInt("id", Integer.parseInt(bannerDatumList.get(position).getCid()));
                    Fragment fragment = new SubCategoryFragment();
                    fragment.setArguments(args);
                    HomeActivity.getInstance().callFragment(fragment);
                }
            });


        }

        @Override
        public int getItemCount() {
            return bannerDatumList.size();
        }
    }


    public class MyCustomPagerAdapterC extends PagerAdapter {
        Context context;
        List<BannerItemC> bannerDatumList;
        LayoutInflater layoutInflater;

        public MyCustomPagerAdapterC(Context context, List<BannerItemC> bannerDatumList) {
            this.context = context;
            this.bannerDatumList = bannerDatumList;
            layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        }

        @Override
        public int getCount() {
            return bannerDatumList.size();
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == ((LinearLayout) object);
        }

        @Override
        public Object instantiateItem(ViewGroup container, final int position) {
            View itemView = layoutInflater.inflate(R.layout.item_banner, container, false);
            ImageView imageView = (ImageView) itemView.findViewById(R.id.imageView);
            Glide.with(mContext).load(APIClient.baseUrl + "/" + bannerDatumList.get(position).getBimg()).placeholder(R.drawable.empty).into(imageView);
            container.addView(itemView);
            imageView.setOnClickListener(v -> {
                if (!bannerDatumList.get(position).getCid().equalsIgnoreCase("0")) {
                    HomeActivity.homeActivity.showMenu();
                    Bundle args = new Bundle();
                    args.putInt("id", Integer.parseInt(bannerDatumList.get(position).getCid()));
                    Fragment fragment = new SubCategoryFragment();
                    fragment.setArguments(args);
                    HomeActivity.getInstance().callFragment(fragment);
                }
            });
            return itemView;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((LinearLayout) object);
        }
    }

    private void getHome() {
        HomeActivity.custPrograssbar.prograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getHome((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "homepage");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void getOfferSlider() {
        HomeActivity.custPrograssbar.prograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().offerSlider((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void getNotices() {
        HomeActivity.custPrograssbar.prograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().notices((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "3");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        HomeActivity.getInstance().setdata();
        HomeActivity.getInstance().setFrameMargin(60);
        HomeActivity.getInstance().serchviewShow();
        if (user != null)
            HomeActivity.getInstance().titleChange("Welcome To AtGo");

        if (dynamicDataList != null) {
            setJoinPlayrList(lvlSelected, dynamicDataList);
        }
       /* if (reletedItemAdp != null) {
            reletedItemAdp.notifyDataSetChanged();
        }*/
        if (itemAdp1 != null) {
            itemAdp1.notifyDataSetChanged();
        } if (itemAdp2 != null) {
            itemAdp2.notifyDataSetChanged();
        }
        if (SessionManager.iscart) {
            SessionManager.iscart = false;
            CardFragment fragment = new CardFragment();
            HomeActivity.getInstance().callFragment(fragment);
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            if (callNo.equalsIgnoreCase("homepage")) {
                HomeActivity.custPrograssbar.closePrograssBar();
                bannerDatumList = new ArrayList<>();
                categoryList = new ArrayList<>();
                Gson gson = new Gson();
                Home home = gson.fromJson(result.toString(), Home.class);
                if (home.getResultHome().getMainData().getMaintaince() == 1) {
                    sclMain.setVisibility(View.GONE);
                    lvlMantanasmode.setVisibility(View.VISIBLE);
                    databaseHelper.deleteCard();
                    HomeActivity.getInstance().hideActionbar();
                    return;
                }
                setFlaseList(lvlFlassel,home.getResultHome().getFlashsalelist());
                categoryList.addAll(home.getResultHome().getCatItems());
                adapter = new CategoryAdp(mContext, categoryList, this);
                recyclerView.setAdapter(adapter);

                bannerDatumList.addAll(home.getResultHome().getBannerItems());
                MyCustomPagerAdapter myCustomPagerAdapter = new MyCustomPagerAdapter(mContext, bannerDatumList);
                viewPager.setAdapter(myCustomPagerAdapter);
                viewPager.startAutoScroll();
                viewPager.setInterval(6000);
                viewPager.setCycle(true);
                viewPager.setStopScrollWhenTouch(true);
                tabview.setupWithViewPager(viewPager, true);

            /*    viewPagerC.setAdapter(myCustomPagerAdapter);
                viewPagerC.startAutoScroll();
                viewPagerC.setInterval(6000);
                viewPagerC.setCycle(true);
               // viewPagerC.setStopScrollWhenTouch(true);

                tabviewC.setupWithViewPager(viewPagerC, true);*/

               /* reletedItemAdp = new ReletedItemAdp(mContext, home.getResultHome().getProductItems(), this);
                recyclerReleted.setAdapter(reletedItemAdp);  */
                itemAdp2 = new ItemAdp2(mContext, home.getResultHome().getProductItems());
                recyclerReleted.setAdapter(itemAdp2);
                if (home.getResultHome().getRemainNotification() <= 0) {
                    HomeActivity.txtNoti.setVisibility(View.GONE);
                } else {
                    HomeActivity.txtNoti.setVisibility(View.VISIBLE);
                    HomeActivity.txtNoti.setText("" + home.getResultHome().getRemainNotification());
                }
                sessionManager.setStringData(SessionManager.currncy, home.getResultHome().getMainData().getCurrency());
                sessionManager.setStringData(SessionManager.privacy, home.getResultHome().getMainData().getPrivacyPolicy());
                sessionManager.setStringData(SessionManager.aboutUs, home.getResultHome().getMainData().getAboutUs());
                sessionManager.setStringData(SessionManager.contactUs, home.getResultHome().getMainData().getContactUs());
                sessionManager.setStringData(SessionManager.tremcodition, home.getResultHome().getMainData().getTerms());
                sessionManager.setIntData(SessionManager.oMin, home.getResultHome().getMainData().getoMin());
                sessionManager.setStringData(SessionManager.razKey, home.getResultHome().getMainData().getRazKey());
                sessionManager.setStringData(SessionManager.tax, home.getResultHome().getMainData().getTax());
                HomeActivity.getInstance().setTxtWallet(home.getResultHome().getWallet()+"");
                Utiles.productItems = home.getResultHome().getProductItems();
                dynamicDataList = home.getResultHome().getDynamicData();
                setJoinPlayrList(lvlSelected, dynamicDataList);
            }
            if (callNo.equalsIgnoreCase("2")) {
                HomeActivity.custPrograssbar.closePrograssBar();
                offerDatumList = new ArrayList<>();
                Gson gson = new Gson();
                HomeC home = gson.fromJson(result.toString(), HomeC.class);
                offerDatumList.addAll(home.getResultData());
               // MyCustomPagerAdapterC myCustomPagerAdapter = new MyCustomPagerAdapterC(mContext, offerDatumList);
                CouponAd myCustomPagerAdapter = new CouponAd(mContext, offerDatumList);
                LinearLayoutManager mLayoutManager3 = new LinearLayoutManager(mContext);
                mLayoutManager3.setOrientation(LinearLayoutManager.HORIZONTAL);
                viewPagerC.setLayoutManager(mLayoutManager3);
                viewPagerC.setAdapter(myCustomPagerAdapter);
                Timer timer=new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        if(viewPagerC!=null){
                            try {

                                if(mLayoutManager3.findFirstCompletelyVisibleItemPosition()<(myCustomPagerAdapter.getItemCount()-1)){
                                    mLayoutManager3.smoothScrollToPosition(viewPagerC,new RecyclerView.State(),mLayoutManager3.findFirstVisibleItemPosition()+1);
                                }
                                else  if(mLayoutManager3.findFirstCompletelyVisibleItemPosition()>(myCustomPagerAdapter.getItemCount()-1)){
                                    mLayoutManager3.smoothScrollToPosition(viewPagerC,new RecyclerView.State(),0);
                                }
                                else {
                                    mLayoutManager3.smoothScrollToPosition(viewPagerC,new RecyclerView.State(),0);

                                }

                            }catch (Exception e){
                                e.printStackTrace();
                            }

                        }
                    }
                },0,3000);

                //tabviewC.setu(viewPagerC, true);


            }
            if(callNo.equalsIgnoreCase("3")) {
                noticeLList = new ArrayList<>();
                Gson gson = new Gson();
                Notice home = gson.fromJson(result.toString(), Notice.class);
                noticeLList.addAll(home.getData());
                NoticeAdapter adapter = new NoticeAdapter(mContext, noticeLList);
                LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(mContext);
                //  GridLayoutManager mLayoutManager2 = new GridLayoutManager(mContext,2);
                mLayoutManager2.setOrientation(LinearLayoutManager.HORIZONTAL);
                recycler_viewN.setLayoutManager(mLayoutManager2);
                recycler_viewN.setItemAnimator(new DefaultItemAnimator());

                recycler_viewN.setAdapter(adapter);

              /*  recycler_viewN.post(new Runnable() {
                    @Override
                    public void run() {
                        // Call smooth scroll
                        recycler_viewN.smoothScrollToPosition(adapter.getItemCount());
                    }
                });*/


                recycler_viewN.addOnScrollListener(new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                        super.onScrolled(recyclerView, dx, dy);
                        int lastItem = mLayoutManager2.findLastCompletelyVisibleItemPosition();
                        if(lastItem == mLayoutManager2.getItemCount()-1){
                            mHandler.removeCallbacks(SCROLLING_RUNNABLE);
                            Handler postHandler = new Handler();
                            postHandler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerView.setAdapter(null);
                                    recyclerView.setAdapter(adapter);
                                    mHandler.postDelayed(SCROLLING_RUNNABLE, 2000);
                                }
                            }, 2000);
                        }
                    }
                });
                mHandler.postDelayed(SCROLLING_RUNNABLE, 2000);


                   /* Timer timer1 = new Timer();
                    timer1.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            if (recycler_viewN != null) {
                                try {
                                    if (mLayoutManager2.findFirstCompletelyVisibleItemPosition() < (adapter.getItemCount() - 1)) {
                                        mLayoutManager2.smoothScrollToPosition(recycler_viewN, new RecyclerView.State(), mLayoutManager2.findFirstVisibleItemPosition() + 1);
                                    } else if (mLayoutManager2.findFirstCompletelyVisibleItemPosition() > (adapter.getItemCount() - 1)) {
                                        mLayoutManager2.smoothScrollToPosition(recycler_viewN, new RecyclerView.State(), 0);
                                    }
                                    else {
                                        mLayoutManager2.smoothScrollToPosition(recycler_viewN, new RecyclerView.State(), 0);

                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                            }
                        }
                    }, 0, 2000);*/
                //Handler mHandler=new Handler();



            }



        } catch (Exception e) {
            e.printStackTrace();
            //recycler_viewN.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mContext = context;
    }
}
