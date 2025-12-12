package in.atgo.atgouser.activity;

import static in.atgo.atgouser.utils.SessionManager.privacy;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;

import in.atgo.atgouser.R;
import in.atgo.atgouser.databinding.ActivityPopratesBinding;
import in.atgo.atgouser.databinding.ActivityPrivecypolicyBinding;
import in.atgo.atgouser.utils.SessionManager;


public class PrivecyPolicyActivity extends BaseActivity {

    SessionManager sessionManager;

    ActivityPrivecypolicyBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPrivecypolicyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtPrivacy.setText(Html.fromHtml(sessionManager.getStringData(privacy), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtPrivacy.setText(Html.fromHtml(sessionManager.getStringData(privacy)));
        }
    }
}
