package dev.rorar.plezyupdater;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Remote trigger for the diagnostics, so a test script can ask the TV for the current GitHub quota
 * and read the answer back without a screen.
 *
 * <pre>
 *   adb shell am broadcast --include-stopped-packages \
 *       -a dev.rorar.plezyupdater.action.DIAGNOSTICS
 *   # Broadcast completed: result=-1, data="status=ok;remaining=57;limit=60;reset_ms=…;checked_ms=…;device=fire_tv;tv=1;touch=0;notif=allowed"
 * </pre>
 *
 * <p>The answer travels in the ordered-broadcast <em>result data</em> (not extras): a shell
 * broadcast prints it as {@code data="…"}, which is the one channel a script can read without
 * {@code run-as}. The same report is written to {@code quota.txt} in the app's external cache dir
 * as a second, permission-free way in.
 *
 * <p>The report carries a {@link Device#report} suffix ({@code device=…;tv=…;touch=…}) as well as
 * the quota: the device classification is the other thing a script cannot see from the outside,
 * and it rides along on the check that was already happening. Both the result and the file carry
 * it, so the two channels stay identical.
 *
 * <p>The check is a network call, so it runs off the main thread through {@link #goAsync()}; the
 * receiver stays alive until it finishes. {@code finish()} always runs, even on failure, or the
 * broadcast would hang until the system times it out.
 */
public class DiagnosticsReceiver extends BroadcastReceiver {

    /** Explicit action; the receiver is exported so a shell broadcast can reach it. */
    public static final String ACTION = "dev.rorar.plezyupdater.action.DIAGNOSTICS";

    /**
     * Test-only trigger for the self-update notice. With no extra it runs the real
     * {@link SelfUpdate#checkAndNotify} path; with {@code --es tag <tag>} it feeds that same
     * announce/dedupe path a synthetic tag, so a script can exercise "a newer updater exists"
     * without publishing a release. Guarded by the receiver's DUMP permission — a shell tool only.
     *
     * <p>The result data is {@code self_check=<status>;tag=<tag or ->}. The status is one of
     * {@code announced}, {@code already_notified}, {@code suppressed}, {@code up_to_date} (no tag
     * only) or {@code error} (no tag only; then the result code is 0 instead of -1).
     *
     * <p>{@code --ez clear true} cancels the notice and clears the notice state instead, and answers
     * {@code self_check=cleared}. The flow uses it to leave no synthetic tag behind.
     */
    public static final String ACTION_SELF_CHECK =
            "dev.rorar.plezyupdater.action.SELF_CHECK";
    public static final String EXTRA_TAG = "tag";
    public static final String EXTRA_CLEAR = "clear";

    @Override
    public void onReceive(Context c, Intent i) {
        final Context app = c.getApplicationContext();
        if (ACTION_SELF_CHECK.equals(i.getAction())) {
            final String tag = i.getStringExtra(EXTRA_TAG);
            final boolean clear = i.getBooleanExtra(EXTRA_CLEAR, false);
            final PendingResult pending = goAsync();
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String status = clear ? SelfUpdate.clearForTest(app)
                                : tag == null ? SelfUpdate.checkAndNotify(app)
                                : SelfUpdate.announceForTest(app, tag);
                        // result=-1 means "the seam ran"; a failed real check reports result=0
                        // so a script can tell it apart from "up to date".
                        pending.setResultCode(SelfUpdate.ERROR.equals(status) ? 0 : -1);
                        pending.setResultData("self_check=" + status + ";tag="
                                + (tag == null ? "-" : tag));
                    } catch (Throwable t) {
                        pending.setResultCode(0);
                        pending.setResultData("self_check=error");
                    } finally {
                        pending.finish();
                    }
                }
            }, "self-check").start();
            return;
        }
        // Read the device classification and the notification state on the main thread (cheap) so
        // both the success and the failure branch can report them.
        final String device = Device.report(app);
        final String notif = Notifier.state(app);
        final PendingResult pending = goAsync();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Diagnostics.QuotaResult r = Diagnostics.checkQuota(app);
                    String report = Diagnostics.report(app, r);
                    Diagnostics.writeReport(app, report);
                    // setResultData carries a plain string out of the broadcast; setResultCode(-1)
                    // is the success code a shell broadcast prints as "result=-1".
                    pending.setResultCode(-1);
                    pending.setResultData(report);
                } catch (Throwable t) {
                    // checkQuota already swallows everything; this is belt and braces so a stray
                    // error still leaves a result rather than a hung broadcast.
                    pending.setResultCode(0);
                    pending.setResultData("status=error;code=receiver;" + device + ";notif=" + notif);
                } finally {
                    pending.finish();
                }
            }
        }, "quota-check").start();
    }
}
