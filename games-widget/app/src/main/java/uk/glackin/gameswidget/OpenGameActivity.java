package uk.glackin.gameswidget;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Invisible activity the widget buttons start. It works out the address at the
 * moment of the tap (so the crossword is always today's), opens it in Vivaldi
 * and closes itself.
 */
public class OpenGameActivity extends Activity {

    static final String EXTRA_URL = "url";
    static final String CROSSWORD = "guardian-quick-today";

    /** Guardian quick crossword No 17,656 was published on Monday 7 December 2026. */
    private static final LocalDate QUICK_REF_DATE = LocalDate.of(2026, 12, 7);
    private static final int QUICK_REF_NO = 17656;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String url = getIntent().getStringExtra(EXTRA_URL);
        if (CROSSWORD.equals(url)) url = todaysQuickCrosswordUrl();
        if (url != null) {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            String browser = GamesWidgetProvider.findVivaldi(this);
            if (browser != null) view.setPackage(browser);
            try {
                startActivity(view);
            } catch (ActivityNotFoundException e) {
                startActivity(view.setPackage(null));
            }
        }
        finish();
    }

    /** The quick crossword runs Monday to Saturday; none on Sundays or Christmas Day. */
    private static boolean noQuick(LocalDate d) {
        return d.getDayOfWeek() == DayOfWeek.SUNDAY
                || (d.getMonthValue() == 12 && d.getDayOfMonth() == 25);
    }

    static int quickNumber(LocalDate today) {
        LocalDate day = today;
        while (noQuick(day)) day = day.minusDays(1); // Sunday: Saturday's is the latest
        int n = QUICK_REF_NO;
        for (LocalDate d = QUICK_REF_DATE.plusDays(1); !d.isAfter(day); d = d.plusDays(1)) {
            if (!noQuick(d)) n++;
        }
        for (LocalDate d = QUICK_REF_DATE; d.isAfter(day); d = d.minusDays(1)) {
            if (!noQuick(d)) n--;
        }
        return n;
    }

    static String todaysQuickCrosswordUrl() {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/London"));
        return "https://www.theguardian.com/crosswords/quick/" + quickNumber(today);
    }
}
