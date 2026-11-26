package de.eric_scheibler.tactileclock.ui.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;

import android.net.Uri;

import android.os.Bundle;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import de.eric_scheibler.tactileclock.BuildConfig;
import de.eric_scheibler.tactileclock.R;
import de.eric_scheibler.tactileclock.ui.activity.AbstractActivity;


public class InfoActivity extends AbstractActivity {

    @Override public int getLayoutResourceId() {
        return R.layout.activity_info;
    }

	@Override public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

        // toolbar
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(
                getResources().getString(R.string.infoActivityTitle));

        TextView labelApplicationVersion = (TextView) findViewById(R.id.labelApplicationVersion);
        labelApplicationVersion.setText(
                String.format(
                    "%1$s: %2$s",
                    getResources().getString(R.string.labelApplicationVersion),
                    settingsManagerInstance.getApplicationVersion())
                );

        TextView labelEmailAddress = (TextView) findViewById(R.id.labelEmailAddress);
        labelEmailAddress.setText(
                String.format(
                    "%1$s: %2$s",
                    getResources().getString(R.string.labelEmailAddress),
                    BuildConfig.CONTACT_EMAIL_ADDRESS)
                );

        configureIntentButton(
                (Button) findViewById(R.id.buttonSourceCode),
                new Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PROJECT_WEBSITE)));
    }

    private void configureIntentButton(Button button, final Intent intent) {
        button.setOnClickListener(view -> {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(InfoActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

}
