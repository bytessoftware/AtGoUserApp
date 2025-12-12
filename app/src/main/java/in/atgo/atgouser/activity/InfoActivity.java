package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.isopen;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityInfoBinding;
import in.atgo.atgouser.fragment.Info1Fragment;
import in.atgo.atgouser.fragment.Info2Fragment;
import in.atgo.atgouser.fragment.Info3Fragment;
import in.atgo.atgouser.model.User;
import in.atgo.atgouser.utils.SessionManager;
import me.relex.circleindicator.CircleIndicator3;

public class InfoActivity extends AppCompatActivity {

    public static ViewPager2 vpPager;
    MyPagerAdapter adapterViewPager;
    public static TextView btnNext;
    int selectPage = 0;
    SessionManager sessionManager;

    ActivityInfoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        btnNext = findViewById(R.id.btn_next);
        vpPager = findViewById(R.id.vpPager);

        sessionManager = new SessionManager(InfoActivity.this);

        adapterViewPager = new MyPagerAdapter(this);
        vpPager.setAdapter(adapterViewPager);

        // --- Circle Indicator 3 for ViewPager2 ---
        CircleIndicator3 indicator = findViewById(R.id.flexibleIndicator);
        indicator.setViewPager(vpPager);

        // --- Page Change Logic ---
        vpPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                selectPage = position;

                if (position == 0 || position == 1) {
                    binding.btnSkip.setVisibility(View.VISIBLE);
                    btnNext.setText("Next");
                } else if (position == 2) {
                    binding.btnSkip.setVisibility(View.GONE);
                    btnNext.setText("Finish");
                }
            }
        });

        // --- Next Button Logic ---
        btnNext.setOnClickListener(v -> {
            if (selectPage == 0) {
                vpPager.setCurrentItem(1);
            } else if (selectPage == 1) {
                vpPager.setCurrentItem(2);
            } else if (selectPage == 2) {
                sessionManager.setBooleanData(isopen, true);
                startActivity(new Intent(InfoActivity.this, LoginActivity.class));
                finish();
            }
        });

        // --- Skip Button Logic ---
        binding.btnSkip.setOnClickListener(v -> {
            sessionManager.setBooleanData(isopen, true);
            startActivity(new Intent(InfoActivity.this, LoginActivity.class));
            finish();
        });
    }

    // ---------------- Adapter For ViewPager2 ----------------
    public class MyPagerAdapter extends androidx.viewpager2.adapter.FragmentStateAdapter {

        public MyPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return Info1Fragment.newInstance();
                case 1:
                    return Info2Fragment.newInstance();
                case 2:
                    return Info3Fragment.newInstance();
            }
            return Info1Fragment.newInstance();
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}
