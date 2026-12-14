package uk.glackin.gameswidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.RemoteViews;

/** One-row widget with three buttons that open daily games in Vivaldi. */
public class GamesWidgetProvider extends AppWidgetProvider {

    /** Vivaldi stable first, then the snapshot build. */
    private static final String[] VIVALDI_PACKAGES = {
            "com.vivaldi.browser",
            "com.vivaldi.browser.snapshot",
    };

    static final String URL_BOREEN = "https://boreen.co.uk/";
    static final String URL_WORDLE = "https://www.nytimes.com/games/wordle/index.html";
    static final String URL_CROSSWORD = "https://www.theguardian.com/crosswords/series/quick";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        String browser = findVivaldi(context);
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.games_widget);
            views.setOnClickPendingIntent(R.id.btn_boreen, open(context, URL_BOREEN, browser, 1));
            views.setOnClickPendingIntent(R.id.btn_wordle, open(context, URL_WORDLE, browser, 2));
            views.setOnClickPendingIntent(R.id.btn_crossword, open(context, URL_CROSSWORD, browser, 3));
            manager.updateAppWidget(id, views);
        }
    }

    private static PendingIntent open(Context context, String url, String browser, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        // If Vivaldi is missing, fall back to the default browser.
        if (browser != null) intent.setPackage(browser);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static String findVivaldi(Context context) {
        PackageManager pm = context.getPackageManager();
        for (String pkg : VIVALDI_PACKAGES) {
            if (pm.getLaunchIntentForPackage(pkg) != null) return pkg;
        }
        return null;
    }
}
