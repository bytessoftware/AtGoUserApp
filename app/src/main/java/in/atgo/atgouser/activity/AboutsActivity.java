package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.aboutUs;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;


import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityAboutsBinding;
import in.atgo.atgouser.utils.SessionManager;


public class AboutsActivity extends BaseActivity {

    private ActivityAboutsBinding binding;
 /*   @BindView(R.id.txt_about)
    TextView txtAbout;*/
    SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*setContentView(R.layout.activity_abouts);
        ButterKnife.bind(this);*/
        binding = ActivityAboutsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager=new SessionManager(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtAbout.setText(Html.fromHtml(sessionManager.getStringData(aboutUs), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtAbout.setText(Html.fromHtml(sessionManager.getStringData(aboutUs)));
        }
    }
}
