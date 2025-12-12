package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.currncy;
import static in.atgo.atgouser.utils.SessionManager.login;
import static in.atgo.atgouser.utils.Utiles.isSelect;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import in.atgo.atgouser.R;
import in.atgo.atgouser.database.DatabaseHelper;
import in.atgo.atgouser.databinding.ActivityForgotBinding;
import in.atgo.atgouser.databinding.ActivityHomeBinding;
import in.atgo.atgouser.fragment.AddressFragment;
import in.atgo.atgouser.fragment.CardFragment;
import in.atgo.atgouser.fragment.HomeFragment;
import in.atgo.atgouser.fragment.ItemListFragment;
import in.atgo.atgouser.fragment.MyOrderFragment;
import in.atgo.atgouser.fragment.OrderSumrryFragment;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.utils.CustPrograssbar;
import in.atgo.atgouser.utils.SessionManager;
import com.google.android.material.appbar.AppBarLayout;


public class HomeActivity extends AppCompatActivity {

  /*  @BindView(R.id.ed_search)
    EditText edSearch;
    @BindView(R.id.img_search)
    ImageView imgSearch;
    @BindView(R.id.img_cart)
    ImageView imgCart;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.drawer_layout)
    DrawerLayout drawerLayout;
    @BindView(R.id.lvl_actionsearch)
    LinearLayout lvlActionsearch;
    @BindView(R.id.lvl_home)
    LinearLayout lvlHome;
    @BindView(R.id.lvl_mainhome)
    LinearLayout lvlMainhome;
    @BindView(R.id.txt_actiontitle)
    TextView txtActiontitle;
    @BindView(R.id.txt_logintitel)
    TextView txtLogintitel;
    @BindView(R.id.fragment_frame)
    FrameLayout fragmentFrame;
    @BindView(R.id.appBarLayout)
    AppBarLayout appBarLayout;
    @BindView(R.id.lvl_hidecart)
    LinearLayout lvlHidecart;
    @BindView(R.id.txt_mob)
    TextView txtMob;
    @BindView(R.id.txt_name)
    TextView txtName;
    @BindView(R.id.txtfirstl)
    TextView txtfirstl;

    @BindView(R.id.txt_wallet)
    TextView txtWallet;
    @BindView(R.id.txt_email)
    TextView txtEmail;
    @BindView(R.id.img_close)
    ImageView imgClose;
    @BindView(R.id.myprofile)
    LinearLayout myprofile;
    @BindView(R.id.myoder)
    LinearLayout myoder;
    @BindView(R.id.address)
    LinearLayout address;
    @BindView(R.id.feedback)
    LinearLayout feedback;
    @BindView(R.id.contect)
    LinearLayout contect;
    @BindView(R.id.logout)
    LinearLayout logout;
    @BindView(R.id.about)
    LinearLayout about;
    @BindView(R.id.tramscondition)
    LinearLayout tramscondition;
    @BindView(R.id.privecy)
    LinearLayout privecy;
    @BindView(R.id.termcondition)
    LinearLayout termcondition;
    @BindView(R.id.drawer)
    LinearLayout drawer;
    @BindView(R.id.rlt_cart)
    RelativeLayout rltCart;
    @BindView(R.id.rlt_noti)
    RelativeLayout rltNoti;
    @BindView(R.id.rlt_call)
    RelativeLayout rltCall;
    @BindView(R.id.rlt_wht)
    RelativeLayout rltWht;
    @BindView(R.id.txt_countcard)
    TextView txtCountcard;
    @BindView(R.id.img_noti)
    ImageView imgNoti;*/
    User user;
    public static TextView txtCountcard1;
    public static HomeActivity homeActivity = null;
    public static TextView txtNoti;
    public static CustPrograssbar custPrograssbar;
    Fragment fragment1 = null;
    DatabaseHelper databaseHelper;
    SessionManager sessionManager;

    ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        txtNoti = findViewById(R.id.txt_noti);
        custPrograssbar = new CustPrograssbar();
        databaseHelper = new DatabaseHelper(HomeActivity.this);
        sessionManager = new SessionManager(HomeActivity.this);
        user = sessionManager.getUserDetails();
        homeActivity = this;
        setDrawer();
        binding.appBarHome.rltWht.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                whatsappsendmsg();

            }
        });
        binding.appBarHome.rltCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                String phone_number = "+918004329325";
                String phone_number = "+917065360993";

                // Getting instance of Intent with action as ACTION_CALL
                Intent phone_intent = new Intent(Intent.ACTION_DIAL);

                // Set data of Intent through Uri by parsing phone number
                phone_intent.setData(Uri.parse("tel:" + phone_number));

                // start Intent
                startActivity(phone_intent);
            }
        });

        setupClicks();

    }

    private void setupClicks() {

        binding.mycupon.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, CoupunActivity.class)
                    .putExtra("home","home"));
        });

        binding.imgClose.setOnClickListener(v -> {
            // close button
        });

        binding.mywallet.setOnClickListener(v -> {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, WalletActivity.class)
                        .putExtra("wallat", binding.navHeader.txtWallet.getText().toString()));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.refer.setOnClickListener(v -> {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, ReferlActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.lvlHome.setOnClickListener(v -> {
            binding.appBarHome.lvlActionsearch.setVisibility(View.VISIBLE);
            titleChange();
            binding.appBarHome.edSearch.setText("");
            Fragment fragment = new HomeFragment();
            callFragment(fragment);
        });

        binding.myprofile.setOnClickListener(v -> {
            titleChange();
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.myoder.setOnClickListener(v -> {
            titleChange();
            if (sessionManager.getBooleanData(login)) {
                binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
                Fragment fragment = new MyOrderFragment();
                callFragment(fragment);
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.address.setOnClickListener(v -> {
            titleChange();
            if (sessionManager.getBooleanData(login)) {
                binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
                isSelect = false;
                Fragment fragment = new AddressFragment();
                callFragment(fragment);
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.feedback.setOnClickListener(v -> {
            titleChange();
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, FeedBackActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        });

        binding.contect.setOnClickListener(v -> {
            titleChange();
            startActivity(new Intent(HomeActivity.this, ContectusActivity.class));
        });

        binding.logout.setOnClickListener(v -> {
            if (sessionManager.getBooleanData(login)) {
                sessionManager.logoutUser();
                databaseHelper.deleteCard();
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                finish();
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                finish();
            }
        });

        binding.appBarHome.imgSearch.setOnClickListener(v -> {
            if (!binding.appBarHome.edSearch.getText().toString().trim().isEmpty()) {
                Bundle args = new Bundle();
                args.putInt("id", 0);
                args.putString("search",
                        binding.appBarHome.edSearch.getText().toString().trim());
                Fragment fragment = new ItemListFragment();
                fragment.setArguments(args);
                callFragment(fragment);
            }
        });

        binding.appBarHome.imgCart.setOnClickListener(v -> {
            binding.appBarHome.txtActiontitle.setVisibility(View.VISIBLE);
            binding.appBarHome.rltNoti.setVisibility(View.GONE);
            binding.appBarHome.rltCall.setVisibility(View.VISIBLE);
            binding.appBarHome.rltCart.setVisibility(View.VISIBLE);
            binding.appBarHome.txtActiontitle.setText("MyCart");
            Fragment fragment = new CardFragment();
            callFragment(fragment);
        });

        binding.appBarHome.imgNoti.setOnClickListener(v -> {
            titleChange();
            startActivity(new Intent(HomeActivity.this, NotificationActivity.class));
        });

        binding.share.setOnClickListener(v -> shareApp());

        binding.about.setOnClickListener(v -> {
            titleChange();
            startActivity(new Intent(HomeActivity.this, AboutsActivity.class));
        });

        binding.privecy.setOnClickListener(v -> {
            titleChange();
            startActivity(new Intent(HomeActivity.this, PrivecyPolicyActivity.class));
        });

        binding.termcondition.setOnClickListener(v -> {
            titleChange();
            startActivity(new Intent(HomeActivity.this, TramsAndConditionActivity.class));
        });

    }
    void whatsappsendmsg(){
//        String contact = "+91 8004329325"; // use country code with your phone number
        String contact = "+91 7065360993"; // use country code with your phone number
        String url = "https://api.whatsapp.com/send?phone=" + contact;
        try {
            PackageManager pm = getPackageManager();
            pm.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES);

            Intent i = new Intent(Intent.ACTION_VIEW);
            String message="Hello AtGo I Need Help....";
            // i.putExtra(Intent.EXTRA_TEXT, "Hello, I would like to get qoutation of this item"+"\n"+name+"\n"+Description+"\n"+code+"\n"+imgurl);
            //  i.putExtra(Intent.EXTRA_STREAM, Uri.parse(imgurl));

            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            i.setData(Uri.parse(url+"&text="+message));
            startActivity(i);
        } catch (PackageManager.NameNotFoundException e) {
            Toast.makeText(this, "Whatsapp app not installed in your phone", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

    }

    public static HomeActivity getInstance() {
        return homeActivity;
    }

    public void showMenu() {
        binding.appBarHome.rltNoti.setVisibility(View.GONE);
        binding.appBarHome.rltCall.setVisibility(View.VISIBLE);
        binding.appBarHome.rltCart.setVisibility(View.VISIBLE);
    }

    public void setFrameMargin(int top) {
        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) binding.appBarHome.lvlMainhome.getLayoutParams();
        params.setMargins(0, top, 0, 0);
        binding.appBarHome.lvlMainhome.setLayoutParams(params);
    }

    public void setTxtWallet(String wallet) {
        if (sessionManager.getBooleanData(login)) {
            binding.navHeader.txtWallet.setVisibility(View.VISIBLE);
        } else {
            binding.navHeader.txtWallet.setVisibility(View.GONE);
        }
        binding.navHeader.txtWallet.setText(sessionManager.getStringData(currncy) + wallet);
    }

    @SuppressLint("SetTextI18n")
    private void setDrawer() {
        setSupportActionBar(binding.appBarHome.toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, binding.appBarHome.toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu_icon);
        char first = user.getName().charAt(0);
        Log.e("first", "-->" + first);
        binding.navHeader.txtfirstl.setText("" + first);

        binding.navHeader.txtMob.setText("" + user.getMobile());
        binding.navHeader.txtName.setText("" + user.getName());
        binding.navHeader.txtEmail.setText("" );

        titleChange();
        txtCountcard1 = findViewById(R.id.txt_countcard);
        Cursor res = databaseHelper.getAllData();
        if (res.getCount() == 0) {
            txtCountcard1.setText("0");
        } else {
            txtCountcard1.setText("" + res.getCount());
        }
        Fragment fragment = new HomeFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.fragment_frame, fragment).addToBackStack("HomePage").commit();
        addTextWatcher();
        if (sessionManager.getBooleanData(login)) {
            binding.txtLogintitel.setText("Logout");
        } else {
            binding.txtLogintitel.setText("Login");

        }
    }

    public EditText passThisEditText() {
        return binding.appBarHome.edSearch;
    }

    private void addTextWatcher() {
        binding.appBarHome.edSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (binding.appBarHome.edSearch.getText().toString().trim().length() == 0) {

                    Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.fragment_frame);
                    if (fragment instanceof HomeFragment && fragment.isVisible()) {
                        Log.e("no", "jsd");
                    } else {
                        getSupportFragmentManager().popBackStackImmediate();

                    }
                }
            }
        });
        binding.appBarHome.edSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    if (binding.appBarHome.edSearch.getText().toString().trim().length() != 0) {
                        Bundle args;
                        Fragment fragment;
                        args = new Bundle();
                        args.putInt("id", 0);
                        args.putString("search", binding.appBarHome.edSearch.getText().toString().trim());
                        fragment = new ItemListFragment();
                        fragment.setArguments(args);
                        callFragment(fragment);
                    } else {
                        fragment1 = null;
                    }
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.fragment_frame);
            if (fragment instanceof HomeFragment && fragment.isVisible()) {
                finish();
            } else if (fragment instanceof OrderSumrryFragment && fragment.isVisible() && OrderSumrryFragment.isorder) {
                OrderSumrryFragment.isorder = false;
                Intent i = new Intent(this, HomeActivity.class);
                startActivity(i);
                finish();
                overridePendingTransition(0, 0);
            } else if (fragment instanceof MyOrderFragment && fragment.isVisible()) {
                Intent i = new Intent(this, HomeActivity.class);
                startActivity(i);
                finish();
                overridePendingTransition(0, 0);
            }

            if (fragment instanceof OrderSumrryFragment && fragment.isVisible()) {
                binding.appBarHome.edSearch.setText("");
                binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
            } else if (fragment instanceof AddressFragment && fragment.isVisible()) {
                binding.appBarHome.edSearch.setText("");
            } else {
                binding.appBarHome.edSearch.setText("");
            }
            if (ItemListFragment.itemListFragment == null) {
                binding.appBarHome.rltNoti.setVisibility(View.VISIBLE);
                binding.appBarHome.rltCall.setVisibility(View.VISIBLE);
                binding.appBarHome.rltCart.setVisibility(View.VISIBLE);
            }
        }
    }

    public void setdata() {
        binding.appBarHome.rltNoti.setVisibility(View.VISIBLE);
        binding.appBarHome.rltCall.setVisibility(View.VISIBLE);
        binding.appBarHome.rltCart.setVisibility(View.VISIBLE);
    }

    public void hideActionbar() {
        binding.appBarHome.appBarLayout.setVisibility(View.GONE);
        binding.appBarHome.lvlHidecart.setVisibility(View.GONE);
        binding.drawer.setVisibility(View.GONE);
    }

    public void serchviewHide() {
        binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
    }

    public void serchviewShow() {
        binding.appBarHome.lvlActionsearch.setVisibility(View.VISIBLE);
    }

    public void titleChange(String s) {
        binding.appBarHome.txtActiontitle.setText(s);
    }

    public void titleChange() {
        binding.appBarHome.txtActiontitle.setText("Welcome TO AtGO ");
    }


    public void callFragment(Fragment fragmentClass) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.fragment_frame, fragmentClass).addToBackStack("adds").commit();
        binding.drawerLayout.closeDrawer(GravityCompat.START);
    }

    private void shareApp() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.app_name));
            String shareMessage = "\nLet me recommend you this application\n\n";
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + getApplicationContext().getPackageName() + "\n\n";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "choose one"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

/*    @SuppressLint("SetTextI18n")
    @OnClick({R.id.mycupon,R.id.img_close, R.id.myprofile, R.id.myoder, R.id.address, R.id.feedback, R.id.contect, R.id.logout, R.id.about, R.id.privecy, R.id.img_search, R.id.img_cart, R.id.img_noti, R.id.lvl_home, R.id.share, R.id.termcondition, R.id.mywallet, R.id.refer})
    public void onViewClicked(View view) {
        Fragment fragment;
        Bundle args;
        switch (view.getId()) {
            case R.id.mycupon:
                startActivity(new Intent(HomeActivity.this, CoupunActivity.class).putExtra("home","home"));
                break;
            case R.id.img_close:
                break;
            case R.id.mywallet:
                if (sessionManager.getBooleanData(login)) {
                    startActivity(new Intent(HomeActivity.this, WalletActivity.class).putExtra("wallat",txtWallet.getText().toString()));
                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.refer:
                if (sessionManager.getBooleanData(login)) {
                    startActivity(new Intent(HomeActivity.this, ReferlActivity.class));
                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.lvl_home:
                binding.appBarHome.lvlActionsearch.setVisibility(View.VISIBLE);
                titleChange();
                binding.appBarHome.edSearch.setText("");
                fragment = new HomeFragment();
                callFragment(fragment);
                break;
            case R.id.myprofile:
                titleChange();
                if (sessionManager.getBooleanData(login)) {
                    startActivity(new Intent(HomeActivity.this, ProfileActivity.class));

                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.myoder:
                titleChange();

                if (sessionManager.getBooleanData(login)) {
                    binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
                    fragment = new MyOrderFragment();
                    callFragment(fragment);
                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.address:
                titleChange();

                if (sessionManager.getBooleanData(login)) {
                    binding.appBarHome.lvlActionsearch.setVisibility(View.GONE);
                    isSelect = false;
                    fragment = new AddressFragment();
                    callFragment(fragment);
                } else {
                 *//*   lvlActionsearch.setVisibility(View.GONE);
                    isSelect = false;
                    fragment = new AddressFragment();
                    callFragment(fragment);*//*
                   startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.feedback:
                titleChange();
                if (sessionManager.getBooleanData(login)) {
                    startActivity(new Intent(HomeActivity.this, FeedBackActivity.class));

                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
                break;
            case R.id.contect:
                titleChange();

                startActivity(new Intent(HomeActivity.this, ContectusActivity.class));
                break;
            case R.id.logout:
                if (sessionManager.getBooleanData(login)) {
                    sessionManager.logoutUser();
                    databaseHelper.deleteCard();
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                    finish();
                }
                break;
            case R.id.img_search:
                if (binding.appBarHome.edSearch.getText().toString().trim().length() != 0) {
                    args = new Bundle();
                    args.putInt("id", 0);
                    args.putString("search", binding.appBarHome.edSearch.getText().toString().trim());
                    fragment = new ItemListFragment();
                    fragment.setArguments(args);
                    callFragment(fragment);
                } else {
                    fragment1 = null;
                }
                break;
            case R.id.img_cart:
                binding.appBarHome.txtActiontitle.setVisibility(View.VISIBLE);
                binding.appBarHome.rltNoti.setVisibility(View.GONE);
                binding.appBarHome.rltCall.setVisibility(View.VISIBLE);
                binding.appBarHome.rltCart.setVisibility(View.VISIBLE);
                binding.appBarHome.txtActiontitle.setText("MyCart");
                fragment = new CardFragment();
                callFragment(fragment);
                break;
            case R.id.img_noti:
                titleChange();

                startActivity(new Intent(HomeActivity.this, NotificationActivity.class));
                break;
            case R.id.share:
                shareApp();
                break;
            case R.id.about:
                titleChange();

                startActivity(new Intent(HomeActivity.this, AboutsActivity.class));
                break;
            case R.id.privecy:
                titleChange();

                startActivity(new Intent(HomeActivity.this, PrivecyPolicyActivity.class));
                break;
            case R.id.termcondition:
                titleChange();

                startActivity(new Intent(HomeActivity.this, TramsAndConditionActivity.class));
                break;
            default:
                break;
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);
    }*/

    public static void notificationCount(int i) {
        if (i <= 0) {
            txtNoti.setVisibility(View.GONE);
        } else {
            txtNoti.setVisibility(View.VISIBLE);
            txtNoti.setText("" + i);
        }
    }

}
