package com.jarvis.dost;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        final SharedPreferences p = getSharedPreferences("jarvis", MODE_PRIVATE);

        final EditText name = (EditText) findViewById(R.id.name);
        final EditText base = (EditText) findViewById(R.id.base);
        final EditText model = (EditText) findViewById(R.id.model);
        final EditText key = (EditText) findViewById(R.id.key);
        final CheckBox flirt = (CheckBox) findViewById(R.id.flirt);
        final CheckBox voice = (CheckBox) findViewById(R.id.voice);

        name.setText(p.getString("name", ""));
        base.setText(p.getString("base", ""));
        model.setText(p.getString("model", ""));
        key.setText(p.getString("key", ""));
        flirt.setChecked(p.getBoolean("flirt", true));
        voice.setChecked(p.getBoolean("voice", true));

        Button save = (Button) findViewById(R.id.save);
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                p.edit()
                        .putString("name", name.getText().toString().trim())
                        .putString("base", base.getText().toString().trim())
                        .putString("model", model.getText().toString().trim())
                        .putString("key", key.getText().toString().trim())
                        .putBoolean("flirt", flirt.isChecked())
                        .putBoolean("voice", voice.isChecked())
                        .apply();
                Toast.makeText(SettingsActivity.this, "Save ho gaya", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
