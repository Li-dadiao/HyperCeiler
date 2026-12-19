package com.sevtinge.hyperceiler.common.utils.shell;

import com.sevtinge.hyperceiler.common.log.AndroidLog;

public class ShellInit {
    private final static String TAG = "ShellInit";
    private static ShellExec mShell = null;
    private static boolean lastReady = false;
    private static IResult mResult = null;

    public static synchronized void init() {
        init(null);
    }

    public static synchronized void init(IResult result) {
        try {
            if (mShell != null && !mShell.isDestroy() && mShell.isRoot()) {
                return;
            }
            if (mShell != null && !mShell.isDestroy()) {
                mShell.close();
            }
            mResult = result;
            mShell = new ShellExec(true, true, result);
            lastReady = mShell.ready() && mShell.isRoot();
        } catch (RuntimeException e) {
            AndroidLog.e(TAG, "init failed", e);
        }
    }

    public static synchronized void destroy() {
        if (mShell != null && !mShell.isDestroy()) {
            mShell.close();
        }
        mShell = null;
        mResult = null;
    }

    public static synchronized ShellExec getShell() {
        if (mShell == null || mShell.isDestroy() || !mShell.isRoot()) {
            if (mShell != null) {
                AndroidLog.w(TAG, "The current shell is unavailable, recreating root shell...");
                if (!mShell.isDestroy()) {
                    mShell.close();
                }
            } else if (lastReady) {
                AndroidLog.w(TAG, "ShellExec is null!! Attempt to rewrite creation...");
            }
            mShell = new ShellExec(true, true, mResult);
            lastReady = mShell.ready() && mShell.isRoot();
        }
        return mShell;
    }

    public static synchronized boolean ready() {
        if (mShell != null && !mShell.isDestroy() && mShell.isRoot()) {
            return mShell.ready();
        }
        if (lastReady) {
            init(mResult);
            return mShell != null && mShell.ready() && mShell.isRoot();
        }
        return false;
    }
}
