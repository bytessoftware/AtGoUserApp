package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.contactUs;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityAboutsBinding;
import in.atgo.atgouser.databinding.ActivityContectusBinding;
import in.atgo.atgouser.utils.SessionManager;


public class ContectusActivity extends BaseActivity {
    SessionManager sessionManager;
    ActivityContectusBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContectusBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtContac.setText(Html.fromHtml(sessionManager.getStringData(contactUs), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtContac.setText(Html.fromHtml(sessionManager.getStringData(contactUs)));
        }
    }
}
