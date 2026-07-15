/*
 * SPDX-FileCopyrightText: 2015 The CyanogenMod Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.internal.util;

import android.content.Context;

import com.android.internal.widget.LockPatternUtils;

import lineageos.providers.LineageSettings;

public class LineageLockPatternUtils extends LockPatternUtils {
    private final Context mContext;

    public LineageLockPatternUtils(Context context) {
        super(context);
        mContext = context;
    }

    // Custom Options forward-port (A17): LockPatternUtils#getBoolean/setBoolean(String,boolean,int)
    // became private, so read/write the LineageSettings.Secure key directly.
    public boolean shouldPassToSecurityView(int userId) {
        return LineageSettings.Secure.getIntForUser(mContext.getContentResolver(),
                LineageSettings.Secure.LOCK_PASS_TO_SECURITY_VIEW, 0, userId) == 1;
    }

    public void setPassToSecurityView(boolean enabled, int userId) {
        LineageSettings.Secure.putIntForUser(mContext.getContentResolver(),
                LineageSettings.Secure.LOCK_PASS_TO_SECURITY_VIEW, enabled ? 1 : 0, userId);
    }
}
