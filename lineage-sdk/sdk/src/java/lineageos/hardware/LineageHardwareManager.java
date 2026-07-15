/*
 * SPDX-FileCopyrightText: 2015-2016 The CyanogenMod Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package lineageos.hardware;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import android.util.Range;

import com.android.internal.annotations.VisibleForTesting;

import lineageos.app.LineageContextConstants;

import java.util.Collections;
import java.util.List;

/**
 * Manages access to LineageOS hardware extensions.
 *
 * <p>Custom Options forward-port: the direct livedisplay/touch/health HAL bindings
 * (vendor.lineage.*) were stripped because they target hardware HALs that do not exist on
 * Cuttlefish / GSI targets. The public API is preserved so consumers (e.g. crDroidSettings)
 * still compile and link; all hardware features simply report as unsupported.
 */
public final class LineageHardwareManager {
    private static final String TAG = "LineageHardwareManager";

    // Feature flags (preserved for API compatibility with consumers).
    @VisibleForTesting
    public static final int FEATURE_ADAPTIVE_BACKLIGHT = 0x1;
    @VisibleForTesting
    public static final int FEATURE_COLOR_ENHANCEMENT = 0x2;
    @VisibleForTesting
    public static final int FEATURE_DISPLAY_COLOR_CALIBRATION = 0x4;
    @VisibleForTesting
    public static final int FEATURE_HIGH_TOUCH_POLLING_RATE = 0x8;
    @VisibleForTesting
    public static final int FEATURE_HIGH_TOUCH_SENSITIVITY = 0x10;
    @VisibleForTesting
    public static final int FEATURE_KEY_DISABLE = 0x20;
    @VisibleForTesting
    public static final int FEATURE_KEY_SWAP = 0x40;
    @VisibleForTesting
    public static final int FEATURE_SUNLIGHT_ENHANCEMENT = 0x100;
    @VisibleForTesting
    public static final int FEATURE_VIBRATOR = 0x400;
    @VisibleForTesting
    public static final int FEATURE_TOUCH_HOVERING = 0x800;
    @VisibleForTesting
    public static final int FEATURE_AUTO_CONTRAST = 0x1000;
    @VisibleForTesting
    public static final int FEATURE_DISPLAY_MODES = 0x2000;
    @VisibleForTesting
    public static final int FEATURE_READING_ENHANCEMENT = 0x4000;
    @VisibleForTesting
    public static final int FEATURE_COLOR_BALANCE = 0x20000;
    @VisibleForTesting
    public static final int FEATURE_PICTURE_ADJUSTMENT = 0x40000;
    @VisibleForTesting
    public static final int FEATURE_TOUCHSCREEN_GESTURES = 0x80000;
    @VisibleForTesting
    public static final int FEATURE_ANTI_FLICKER = 0x200000;

    public static final int COLOR_CALIBRATION_RED_INDEX = 0;
    public static final int COLOR_CALIBRATION_GREEN_INDEX = 1;
    public static final int COLOR_CALIBRATION_BLUE_INDEX = 2;
    public static final int COLOR_CALIBRATION_MIN_INDEX = 3;
    public static final int COLOR_CALIBRATION_MAX_INDEX = 4;

    private static LineageHardwareManager sLineageHardwareManagerInstance;

    private final ILineageHardwareService mService;

    private LineageHardwareManager(Context context) {
        Context appContext = context.getApplicationContext();
        mService = getService();
        if (appContext.checkSelfPermission(
                lineageos.platform.Manifest.permission.HARDWARE_ABSTRACTION_ACCESS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Caller lacks HARDWARE_ABSTRACTION_ACCESS permission.");
        }
    }

    /** Get or create an instance of the {@link lineageos.hardware.LineageHardwareManager}. */
    public static LineageHardwareManager getInstance(Context context) {
        if (sLineageHardwareManagerInstance == null) {
            sLineageHardwareManagerInstance = new LineageHardwareManager(context);
        }
        return sLineageHardwareManagerInstance;
    }

    /** @hide */
    public static ILineageHardwareService getService() {
        IBinder b = ServiceManager.getService(LineageContextConstants.LINEAGE_HARDWARE_SERVICE);
        if (b != null) {
            return ILineageHardwareService.Stub.asInterface(b);
        }
        return null;
    }

    public boolean isSupported(int feature) {
        return false;
    }

    public boolean isSupported(String feature) {
        return false;
    }

    public boolean get(int feature) {
        return false;
    }

    public boolean set(int feature, boolean enable) {
        return false;
    }

    public int[] getDisplayColorCalibration() {
        return null;
    }

    public int getDisplayColorCalibrationMin() {
        return 0;
    }

    public int getDisplayColorCalibrationMax() {
        return 0;
    }

    public boolean setDisplayColorCalibration(int[] rgb) {
        return false;
    }

    public DisplayMode[] getDisplayModes() {
        return null;
    }

    public DisplayMode getCurrentDisplayMode() {
        return null;
    }

    public DisplayMode getDefaultDisplayMode() {
        return null;
    }

    public boolean setDisplayMode(DisplayMode mode, boolean makeDefault) {
        return false;
    }

    public Range<Integer> getColorBalanceRange() {
        return new Range<>(0, 0);
    }

    public int getColorBalance() {
        return 0;
    }

    public boolean setColorBalance(int value) {
        return false;
    }

    public HSIC getPictureAdjustment() {
        return null;
    }

    public HSIC getDefaultPictureAdjustment() {
        return null;
    }

    public boolean setPictureAdjustment(final HSIC hsic) {
        return false;
    }

    public List<Range<Float>> getPictureAdjustmentRanges() {
        return Collections.emptyList();
    }

    public TouchscreenGesture[] getTouchscreenGestures() {
        return null;
    }

    public boolean setTouchscreenGestureEnabled(TouchscreenGesture gesture, boolean state) {
        return false;
    }
}
