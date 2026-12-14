package uk.glackin.gameswidget;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

/** Shown if the app is opened from the launcher: explains how to add the widget. */
public class InfoActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView text = new TextView(this);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad * 2, pad, pad);
        text.setTextSize(18);
        String browser = GamesWidgetProvider.findVivaldi(this);
        text.setText(getString(R.string.info_text) + "\n\n"
                + (browser != null ? getString(R.string.info_vivaldi_found)
                                   : getString(R.string.info_vivaldi_missing)));
        setContentView(text);
    }
}
