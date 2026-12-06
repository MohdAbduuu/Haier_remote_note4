package com.haier.pearl.remote;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * Zero-bloat native Activity for controlling a Haier Pearl Inverter 1.5 Ton AC
 * using the Samsung Galaxy Note 4 built-in IR blaster.
 */
public class MainActivity extends Activity implements View.OnClickListener {

    private static final String PREFS_NAME = "haier_pearl_remote_prefs";
    private static final String KEY_PROTOCOL = "protocol";
    private static final String KEY_POWER = "power";
    private static final String KEY_TEMP = "tempC";
    private static final String KEY_MODE = "mode";
    private static final String KEY_FAN = "fan";
    private static final String KEY_BOOST = "boost";
    private static final String KEY_SWING_V = "swingV";
    private static final String KEY_SWING_H = "swingH";
    private static final String KEY_SLEEP = "sleep";
    private static final String KEY_CLEAN = "healthClean";
    private static final String KEY_TIMER = "offTimerHours";
    private static final String KEY_LED_OFF = "ledOff";

    private static final long IR_FLASH_DURATION_MS = 650L;

    private final HaierState state = new HaierState();
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private IrTransmitter transmitter;

    private View rootContainer;
    private Button btnProtocol;
    private TextView tvPowerStatus;
    private TextView tvIrStatus;
    private TextView tvTemp;
    private TextView tvModeStatus;
    private TextView tvFanStatus;
    private TextView tvSwingStatus;
    private TextView tvExtrasStatus;

    private Button btnTempDown;
    private Button btnPower;
    private Button btnTempUp;

    private Button btnMode;
    private Button btnFan;
    private Button btnBoost;
    private Button btnSwingV;
    private Button btnSwingH;
    private Button btnSleep;
    private Button btnClean;
    private Button btnTimer;
    private Button btnDisplay;

    private final Runnable resetIrStatusRunnable = new Runnable() {
        @Override
        public void run() {
            updateIrIdleStatus();
        }
    };

    private final IrTransmitter.TransmitCallback transmitCallback = new IrTransmitter.TransmitCallback() {
        @Override
        public void onTransmitSuccess() {
            uiHandler.removeCallbacks(resetIrStatusRunnable);
            tvIrStatus.setText(R.string.ir_sent);
            tvIrStatus.setTextColor(getResources().getColor(R.color.status_sent));
            uiHandler.postDelayed(resetIrStatusRunnable, IR_FLASH_DURATION_MS);
        }

        @Override
        public void onTransmitFailure() {
            uiHandler.removeCallbacks(resetIrStatusRunnable);
            if (!transmitter.hasIrEmitter()) {
                tvIrStatus.setText(R.string.ir_missing);
                tvIrStatus.setTextColor(getResources().getColor(R.color.status_error));
            } else {
                updateIrIdleStatus();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        transmitter = new IrTransmitter(this);
        loadState();
        bindViews();
        updateIrIdleStatus();
        renderUi();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(resetIrStatusRunnable);
        if (transmitter != null) {
            transmitter.release();
        }
        super.onDestroy();
    }

    private void bindViews() {
        rootContainer = findViewById(R.id.rootContainer);
        btnProtocol = (Button) findViewById(R.id.btnProtocol);
        tvPowerStatus = (TextView) findViewById(R.id.tvPowerStatus);
        tvIrStatus = (TextView) findViewById(R.id.tvIrStatus);
        tvTemp = (TextView) findViewById(R.id.tvTemp);
        tvModeStatus = (TextView) findViewById(R.id.tvModeStatus);
        tvFanStatus = (TextView) findViewById(R.id.tvFanStatus);
        tvSwingStatus = (TextView) findViewById(R.id.tvSwingStatus);
        tvExtrasStatus = (TextView) findViewById(R.id.tvExtrasStatus);

        btnTempDown = (Button) findViewById(R.id.btnTempDown);
        btnPower = (Button) findViewById(R.id.btnPower);
        btnTempUp = (Button) findViewById(R.id.btnTempUp);

        btnMode = (Button) findViewById(R.id.btnMode);
        btnFan = (Button) findViewById(R.id.btnFan);
        btnBoost = (Button) findViewById(R.id.btnBoost);
        btnSwingV = (Button) findViewById(R.id.btnSwingV);
        btnSwingH = (Button) findViewById(R.id.btnSwingH);
        btnSleep = (Button) findViewById(R.id.btnSleep);
        btnClean = (Button) findViewById(R.id.btnClean);
        btnTimer = (Button) findViewById(R.id.btnTimer);
        btnDisplay = (Button) findViewById(R.id.btnDisplay);

        btnProtocol.setOnClickListener(this);
        btnTempDown.setOnClickListener(this);
        btnPower.setOnClickListener(this);
        btnTempUp.setOnClickListener(this);
        btnMode.setOnClickListener(this);
        btnFan.setOnClickListener(this);
        btnBoost.setOnClickListener(this);
        btnSwingV.setOnClickListener(this);
        btnSwingH.setOnClickListener(this);
        btnSleep.setOnClickListener(this);
        btnClean.setOnClickListener(this);
        btnTimer.setOnClickListener(this);
        btnDisplay.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        triggerHaptic(v);
        int id = v.getId();

        if (id == R.id.btnProtocol) {
            state.cycleProtocol();
            saveState();
            renderUi();
            return;
        }

        int buttonId;
        if (id == R.id.btnPower) {
            state.power = !state.power;
            buttonId = HaierState.BTN_POWER;
        } else if (id == R.id.btnTempUp) {
            state.incrementTemp();
            buttonId = HaierState.BTN_TEMP_UP;
        } else if (id == R.id.btnTempDown) {
            state.decrementTemp();
            buttonId = HaierState.BTN_TEMP_DOWN;
        } else if (id == R.id.btnMode) {
            state.cycleMode();
            buttonId = HaierState.BTN_MODE;
        } else if (id == R.id.btnFan) {
            state.cycleFan();
            buttonId = HaierState.BTN_FAN;
        } else if (id == R.id.btnBoost) {
            state.cycleBoost();
            buttonId = HaierState.BTN_TURBO;
        } else if (id == R.id.btnSwingV) {
            state.cycleSwingV();
            buttonId = HaierState.BTN_SWING_V;
        } else if (id == R.id.btnSwingH) {
            state.cycleSwingH();
            buttonId = HaierState.BTN_SWING_H;
        } else if (id == R.id.btnSleep) {
            state.sleep = !state.sleep;
            buttonId = HaierState.BTN_SLEEP;
        } else if (id == R.id.btnClean) {
            state.healthClean = !state.healthClean;
            buttonId = HaierState.BTN_HEALTH_CLEAN;
        } else if (id == R.id.btnTimer) {
            state.cycleOffTimer();
            buttonId = HaierState.BTN_TIMER;
        } else if (id == R.id.btnDisplay) {
            state.ledOff = !state.ledOff;
            buttonId = HaierState.BTN_LIGHT;
        } else {
            return;
        }

        saveState();
        renderUi();
        transmitter.transmit(state.copy(), buttonId, transmitCallback);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            triggerHaptic(rootContainer);
            state.incrementTemp();
            saveState();
            renderUi();
            transmitter.transmit(state.copy(), HaierState.BTN_TEMP_UP, transmitCallback);
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            triggerHaptic(rootContainer);
            state.decrementTemp();
            saveState();
            renderUi();
            transmitter.transmit(state.copy(), HaierState.BTN_TEMP_DOWN, transmitCallback);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void triggerHaptic(View v) {
        if (v != null) {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }
    }

    private void updateIrIdleStatus() {
        if (transmitter.hasIrEmitter()) {
            tvIrStatus.setText(R.string.ir_ready);
            tvIrStatus.setTextColor(getResources().getColor(R.color.status_ready));
        } else {
            tvIrStatus.setText(R.string.ir_missing);
            tvIrStatus.setTextColor(getResources().getColor(R.color.status_error));
        }
    }

    private void renderUi() {
        // Protocol pill
        btnProtocol.setText(state.getProtocolName() + " \u25BE");

        // Power status & temperature display
        if (state.power) {
            tvPowerStatus.setText(R.string.status_running);
            tvPowerStatus.setTextColor(getResources().getColor(R.color.status_running));
            tvTemp.setText(state.tempC + "\u00B0C");
            tvTemp.setTextColor(getModeColor(state.mode));
            btnPower.setText(R.string.power_turn_off);
            btnPower.setBackgroundResource(R.drawable.bg_btn_power_on);
        } else {
            tvPowerStatus.setText(R.string.status_standby);
            tvPowerStatus.setTextColor(getResources().getColor(R.color.status_standby));
            tvTemp.setText(R.string.temp_standby);
            tvTemp.setTextColor(getResources().getColor(R.color.text_muted));
            btnPower.setText(R.string.power_turn_on);
            btnPower.setBackgroundResource(R.drawable.bg_btn_power_off);
        }

        // LCD summary rows
        tvModeStatus.setText("MODE: " + state.getModeLabel());
        tvFanStatus.setText("FAN: " + state.getFanLabel());
        tvSwingStatus.setText("V:" + state.getSwingVLabel() + " H:" + state.getSwingHLabel());
        tvExtrasStatus.setText(buildExtrasSummary());

        // 3x3 Function Grid tiles
        styleGridButton(btnMode, "MODE", state.getModeLabel(), state.power);
        styleGridButton(btnFan, "FAN", state.getFanLabel(), state.power && state.fan != HaierState.FAN_AUTO);
        styleGridButton(btnBoost, "BOOST", state.getBoostLabel(), state.boost != HaierState.BOOST_NORMAL);
        styleGridButton(btnSwingV, "V-SWING", state.getSwingVLabel(), state.swingV != HaierState.SWING_V_OFF);
        styleGridButton(btnSwingH, "H-SWING", state.getSwingHLabel(), state.swingH != HaierState.SWING_H_OFF);
        styleGridButton(btnSleep, "SLEEP", state.sleep ? "ON" : "OFF", state.sleep);
        styleGridButton(btnClean, "CLEAN", state.healthClean ? "ON" : "OFF", state.healthClean);
        String timerVal = (state.offTimerHours > 0) ? (state.offTimerHours + "h") : "OFF";
        styleGridButton(btnTimer, "OFF TIMER", timerVal, state.offTimerHours > 0);
        styleGridButton(btnDisplay, "DISPLAY", state.ledOff ? "LED OFF" : "LED ON", state.ledOff);
    }

    private String buildExtrasSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(state.getBoostLabel());
        if (state.sleep) {
            sb.append(" \u2022 SLEEP");
        }
        if (state.healthClean) {
            sb.append(" \u2022 CLEAN");
        }
        if (state.offTimerHours > 0) {
            sb.append(" \u2022 OFF ").append(state.offTimerHours).append("h");
        }
        sb.append(state.ledOff ? " \u2022 LED OFF" : " \u2022 LED ON");
        return sb.toString();
    }

    private void styleGridButton(Button button, String title, String value, boolean active) {
        button.setBackgroundResource(active ? R.drawable.bg_btn_active : R.drawable.bg_btn_dark);

        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(title);
        int titleEnd = ssb.length();
        ssb.append("\n");
        int valueStart = ssb.length();
        ssb.append(value);
        int valueEnd = ssb.length();

        int titleColor = getResources().getColor(R.color.text_secondary);
        int valueColor = getResources().getColor(active ? R.color.mode_cool : R.color.text_primary);

        ssb.setSpan(new ForegroundColorSpan(titleColor), 0, titleEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new RelativeSizeSpan(0.82f), 0, titleEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ssb.setSpan(new ForegroundColorSpan(valueColor), valueStart, valueEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new StyleSpan(Typeface.BOLD), valueStart, valueEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new RelativeSizeSpan(1.08f), valueStart, valueEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        button.setText(ssb);
    }

    private int getModeColor(int mode) {
        switch (mode) {
            case HaierState.MODE_COOL:
                return getResources().getColor(R.color.mode_cool);
            case HaierState.MODE_HEAT:
                return getResources().getColor(R.color.mode_heat);
            case HaierState.MODE_DRY:
                return getResources().getColor(R.color.mode_dry);
            case HaierState.MODE_FAN:
                return getResources().getColor(R.color.mode_fan);
            case HaierState.MODE_AUTO:
            default:
                return getResources().getColor(R.color.mode_auto);
        }
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        state.protocol = clamp(prefs.getInt(KEY_PROTOCOL, HaierState.PROTOCOL_AC176), 0, 2);
        state.power = prefs.getBoolean(KEY_POWER, false);
        state.tempC = clamp(prefs.getInt(KEY_TEMP, 24), HaierState.MIN_TEMP_C, HaierState.MAX_TEMP_C);
        state.mode = clamp(prefs.getInt(KEY_MODE, HaierState.MODE_COOL), 0, 4);
        state.fan = clamp(prefs.getInt(KEY_FAN, HaierState.FAN_AUTO), 0, 3);
        state.boost = clamp(prefs.getInt(KEY_BOOST, HaierState.BOOST_NORMAL), 0, 2);
        state.swingV = clamp(prefs.getInt(KEY_SWING_V, HaierState.SWING_V_OFF), 0, 4);
        state.swingH = clamp(prefs.getInt(KEY_SWING_H, HaierState.SWING_H_OFF), 0, 4);
        state.sleep = prefs.getBoolean(KEY_SLEEP, false);
        state.healthClean = prefs.getBoolean(KEY_CLEAN, false);
        state.offTimerHours = clamp(prefs.getInt(KEY_TIMER, 0), 0, 8);
        state.ledOff = prefs.getBoolean(KEY_LED_OFF, false);
    }

    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putInt(KEY_PROTOCOL, state.protocol)
                .putBoolean(KEY_POWER, state.power)
                .putInt(KEY_TEMP, state.tempC)
                .putInt(KEY_MODE, state.mode)
                .putInt(KEY_FAN, state.fan)
                .putInt(KEY_BOOST, state.boost)
                .putInt(KEY_SWING_V, state.swingV)
                .putInt(KEY_SWING_H, state.swingH)
                .putBoolean(KEY_SLEEP, state.sleep)
                .putBoolean(KEY_CLEAN, state.healthClean)
                .putInt(KEY_TIMER, state.offTimerHours)
                .putBoolean(KEY_LED_OFF, state.ledOff)
                .apply();
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}
