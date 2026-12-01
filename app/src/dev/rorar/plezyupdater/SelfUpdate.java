package dev.rorar.plezyupdater;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import java.io.File;

/**
 * The updater updating itself.
 *
 * <p>Everything else can ship over the air, but not the app doing the shipping — until now. This
 * reuses the Plezy pipeline ({@link ApkInstaller}) pointed at the updater's own GitHub release,
 * with three differences:
 *
 * <ul>
 *   <li><b>The source is this repo's release.</b> The newest tag comes from the unmetered
 *       {@code releases/latest} redirect ({@link PlezyRepo#latestTagFor}), so the check costs no
 *       API quota either. The APK is the plain {@code plezy-updater.apk} asset — no tarball.</li>
 *   <li><b>The comparison is against itself.</b> {@link #check} compares the release tag with the
 *       running {@code versionName}; {@link ApkInstaller#verifySelfUpdate} then re-checks the
 *       downloaded build's {@code versionCode} before anything is installed.</li>
 *   <li><b>The same key.</b> A new build only replaces the running one if it is signed with the
 *       same certificate, so the download's signer is compared with the running app's up front.</li>
 * </ul>
 *
 * <p>The first self-updating build still has to arrive by {@code adb install -r} once — that is the
 * only step adb is needed for now.
 */
public final class SelfUpdate {

    /** This project's GitHub repo, where the updater's own releases live. */
    public static final String REPO = "rorar/plezy-firetv-updater";

    /** The asset name on every release. */
    public static final String ASSET = "plezy-updater.apk";

    // Results of checkAndNotify / announceForTest, reported by the SELF_CHECK diagnostics seam.
    /** A notice for the tag was posted now. */
    public static final String ANNOUNCED = "announced";
    /** The tag was already announced, so the dedupe posted nothing. */
    public static final String ALREADY_NOTIFIED = "already_notified";
    /** A setting or the system kept the notice from being shown; the tag is not recorded. */
    public static final String SUPPRESSED = "suppressed";
    /** releases/latest is not newer than the running build. */
    public static final String UP_TO_DATE = "up_to_date";
    /** The check failed (network, unexpected response); details are in logcat. */
    public static final String ERROR = "error";
    /** The test seam removed the notice and the notice state. */
    public static final String CLEARED = "cleared";

    /** The downloaded APK's name in the cache (deliberately distinct from Plezy's artefacts). */
    static final String APK_NAME = "plezy-updater-update.apk";

    private static final String WEB_DOWNLOAD =
            "https://github.com/" + REPO + "/releases/download/";

    /** One line of progress for the screen driving the update. */
    public interface Progress {
        void onText(String text);
    }

    /** A newer build of the updater, ready to download. */
    public static final class Available {
        public final String tag;
        public final String assetUrl;

        Available(String tag, String assetUrl) {
            this.tag = tag;
            this.assetUrl = assetUrl;
        }
    }

    private SelfUpdate() {
    }

    /** The installed updater's version name, e.g. {@code "0.3.0"}. */
    public static String installedVersionName(Context c) {
        return info(c).versionName;
    }

    /** The installed updater's version code, e.g. {@code 3}. */
    public static int installedVersionCode(Context c) {
        return info(c).versionCode;
    }

    private static PackageInfo info(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            // The app is running, so its own package always exists; treat this as a hard error.
            throw new IllegalStateException("own package not found", e);
        }
    }

    /** The download URL for a release tag, built without the API. */
    public static String assetUrlForTag(String tag) {
        return WEB_DOWNLOAD + tag + "/" + ASSET;
    }

    /**
     * The newest release of this repo, or {@code null} when the running build is already current.
     * Costs no API quota: the tag comes from the unmetered {@code releases/latest} redirect.
     */
    public static Available check(Context c) throws Exception {
        String tag = PlezyRepo.latestTagFor(c, REPO);
        if (PlezyRepo.compareVersions(tag, installedVersionName(c)) <= 0) {
            return null;
        }
        return new Available(tag, assetUrlForTag(tag));
    }

    /**
     * Background variant for the periodic check: announce a newer updater once, without
     * downloading or installing anything. Silent on failure and when up to date.
     *
     * <p>Dedupe is by tag, persisted in {@link Prefs}, so a flaky connection (or a job that runs
     * again before the TV is touched) cannot produce a second nag. The state is only written when
     * a notice was really posted, so turning the switch off leaves nothing to "catch up" on later.
     * An up-to-date result leaves {@code self_latest} untouched: a routine check must not wipe the
     * tag a script injected through {@link #announceForTest}, and "up to date" already has its own
     * evidence in the quota/checked_ms report. Blocking network call — run it off the main thread.
     *
     * <p>Returns what happened, for the {@code SELF_CHECK} diagnostics seam: {@link #UP_TO_DATE},
     * {@link #ERROR}, or one of the {@link #announce} results. The periodic job ignores it.
     */
    public static String checkAndNotify(Context c) {
        try {
            Available available = check(c);
            if (available == null) {
                return UP_TO_DATE;
            }
            Prefs.setSelfLatestTag(c, available.tag);
            return announce(c, available.tag);
        } catch (Throwable t) {
            // A background availability check is best-effort: never break the Plezy check beside it.
            Log.w("PlezyUpdater", "updater availability check failed", t);
            return ERROR;
        }
    }

    /**
     * Test seam: feed the same announce/dedupe/notification path a supplied tag, so a script can
     * prove the notice works without publishing a newer release. Called only from the DUMP-guarded
     * {@link DiagnosticsReceiver}. Blocking off the main thread, like the real check.
     */
    public static String announceForTest(Context c, String tag) {
        Prefs.setSelfLatestTag(c, tag);
        return announce(c, tag);
    }

    /**
     * Test seam: cancel the updater notice and forget the notice state ({@code self_latest},
     * {@code self_notified}), so a {@code self-notify} run leaves no synthetic tag behind. This also
     * forgets a real tag; the next background check then announces a real newer build once more.
     */
    public static String clearForTest(Context c) {
        Notifier.cancelSelfNotification(c);
        Prefs.clearSelfNotice(c);
        return CLEARED;
    }

    /**
     * Posts the notice for {@code tag} unless it was already shown. Returns {@link #ANNOUNCED} when
     * a notice was posted, {@link #ALREADY_NOTIFIED} when the dedupe skipped it, and
     * {@link #SUPPRESSED} when a setting or the system kept it from being shown.
     */
    private static String announce(Context c, String tag) {
        if (tag == null) {
            return SUPPRESSED;
        }
        if (tag.equals(Prefs.selfNotifiedTag(c))) {
            Log.i("PlezyUpdater", "updater notice already shown for " + tag);
            return ALREADY_NOTIFIED;
        }
        Context ctx = LocaleHelper.wrap(c);
        boolean posted = Notifier.selfUpdateNotification(c,
                ctx.getString(R.string.self_notice_title, tag),
                ctx.getString(R.string.self_notice_text));
        if (!posted) {
            return SUPPRESSED;
        }
        Prefs.setSelfNotified(c, tag, System.currentTimeMillis());
        return ANNOUNCED;
    }

    /**
     * Download, verify and hand the new build to the system installer. Blocking — call it off the
     * main thread. Nothing is installed silently: the last step is the system confirmation dialog.
     * The verified APK is left in the cache on purpose, so the session's own copy never races a
     * delete; {@link #cleanup} removes it once the result is known.
     */
    public static void downloadAndInstall(Context c, Available available, final Progress progress)
            throws Exception {
        final File apk = new File(c.getCacheDir(), APK_NAME);
        deleteQuietly(apk);

        progress.onText(c.getString(R.string.progress_downloading));
        ApkInstaller.download(c, available.assetUrl, apk, new ApkInstaller.Progress() {
            @Override
            public void onPercent(int percent) {
                progress.onText(c.getString(R.string.progress_downloading_pct, percent));
            }
        });

        ApkInstaller.Verified verified = ApkInstaller.verifySelfUpdate(c, apk);
        progress.onText(c.getString(R.string.progress_opening, verified.versionName));
        ApkInstaller.install(c, apk, false, true);
        progress.onText(c.getString(R.string.progress_confirm));
    }

    /** Removes the downloaded updater APK; safe to call at any time. */
    public static void cleanup(Context c) {
        deleteQuietly(new File(c.getCacheDir(), APK_NAME));
    }

    private static void deleteQuietly(File f) {
        if (f.exists() && !f.delete()) {
            android.util.Log.w("PlezyUpdater", "could not delete " + f);
        }
    }
}
