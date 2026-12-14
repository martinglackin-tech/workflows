package uk.glackin.gameswidget;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.SparseArray;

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
        if (url != null) openInBrowser(Uri.parse(url));
        finish();
    }

    private static final String CUSTOM_TABS_SERVICE = "android.support.customtabs.action.CustomTabsService";

    /**
     * Opens the page as a Custom Tab in Vivaldi: the game fills the screen under a thin
     * bar, without Vivaldi's address bar, tabs or toolbar. Falls back to a normal
     * Vivaldi tab, then to the default browser.
     */
    private void openInBrowser(Uri uri) {
        String browser = GamesWidgetProvider.findVivaldi(this);
        Intent view = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
        if (browser != null) {
            view.setPackage(browser);
            if (supportsCustomTabs(browser)) {
                Bundle session = new Bundle();
                session.putBinder("android.support.customtabs.extra.SESSION", null);
                view.putExtras(session);
                int bar = toolbarColorFor(uri);
                view.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", bar);
                // The same colour for light and dark mode, so it always matches the page.
                Bundle scheme = new Bundle();
                scheme.putInt("android.support.customtabs.extra.TOOLBAR_COLOR", bar);
                scheme.putInt("androidx.browser.customtabs.extra.NAVIGATION_BAR_COLOR", bar);
                SparseArray<Bundle> schemes = new SparseArray<>();
                schemes.put(1, scheme);   // light
                schemes.put(2, scheme);   // dark
                Bundle params = new Bundle();
                params.putSparseParcelableArray("androidx.browser.customtabs.extra.COLOR_SCHEME_PARAMS", schemes);
                view.putExtras(params);
                view.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 0);   // URL only, no page title
                view.putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true); // bar slides away as you scroll
                view.putExtra("androidx.browser.customtabs.extra.SHARE_STATE", 2);         // no share button
                try {
                    startActivity(view);   // no NEW_TASK: a Custom Tab opens in this task
                    return;
                } catch (ActivityNotFoundException ignored) {
                    // fall through to a normal tab
                }
            }
        }
        view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(view);
        } catch (ActivityNotFoundException e) {
            startActivity(view.setPackage(null));
        }
    }

    /** The top bar takes the colour of the top of each game's page. */
    private static int toolbarColorFor(Uri uri) {
        String host = uri.getHost() == null ? "" : uri.getHost();
        if (host.endsWith("boreen.co.uk")) return 0xFF0A1618;      // Boreen's dark page
        if (host.endsWith("theguardian.com")) return 0xFF041F4A;   // Guardian "My account" band at the top of the page
        return 0xFFE3E3E1;                                          // Wordle's grey start screen
    }

    private boolean supportsCustomTabs(String pkg) {
        Intent service = new Intent(CUSTOM_TABS_SERVICE).setPackage(pkg);
        return !getPackageManager().queryIntentServices(service, 0).isEmpty();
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
