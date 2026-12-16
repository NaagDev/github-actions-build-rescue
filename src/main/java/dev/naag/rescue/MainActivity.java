package dev.naag.rescue;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView message = new TextView(this);
        message.setGravity(Gravity.CENTER);
        message.setTextSize(22);
        message.setTextColor(0xff075e54);
        message.setText("NaagDev\nBuild Rescue\n\nTechnical demo");
        setContentView(message);
    }
}
