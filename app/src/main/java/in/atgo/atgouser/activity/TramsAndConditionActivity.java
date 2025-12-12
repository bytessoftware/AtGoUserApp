package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.tremcodition;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivitySignBinding;
import in.atgo.atgouser.databinding.ActivityTramsAndConditionBinding;
import in.atgo.atgouser.utils.SessionManager;


public class TramsAndConditionActivity extends BaseActivity {
    SessionManager sessionManager;
    ActivityTramsAndConditionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTramsAndConditionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtPrivacy.setText(Html.fromHtml(sessionManager.getStringData(tremcodition), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtPrivacy.setText(Html.fromHtml(sessionManager.getStringData(tremcodition)));
        }
    }
}
