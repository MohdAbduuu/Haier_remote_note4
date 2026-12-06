package com.haier.pearl.remote;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * EVA-01 themed native Activity for controlling a Haier Pearl Inverter 1.5 Ton AC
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
    private TextView tvTemp;
    private TextView tvTempUnit;
    private EvaTempBarView evaTempBar;
    private EvaIconView ivHeroModeIcon;
    private TextView tvHeroMode;

    private Button btnTempDown;
    private View btnPower;
    private EvaIconView ivPowerIcon;
    private TextView tvPowerLabel;
    private TextView tvPowerBadge;
    private Button btnTempUp;
    private Button btnProtocol;

    private View btnMode;
    private TextView tvModeVal;
    private EvaIconView ivModeIcon;

    private View btnFan;
    private TextView tvFanVal;
    private EvaIconView ivFanIcon;

    private View btnBoost;
    private TextView tvBoostVal;
    private EvaIconView ivBoostIcon;

    private View btnSwingV;
    private TextView tvSwingVVal;
    private EvaIconView ivSwingVIcon;

    private View btnSwingH;
    private TextView tvSwingHVal;
    private EvaIconView ivSwingHIcon;

    private View btnSleep;
    private TextView tvSleepVal;
    private EvaIconView ivSleepIcon;

    private View btnClean;
    private TextView tvCleanVal;
    private EvaIconView ivCleanIcon;

    private View btnTimer;
    private TextView tvTimerVal;
    private EvaIconView ivTimerIcon;

    private View btnDisplay;
    private TextView tvLedVal;
    private EvaIconView ivLedIcon;

    private View viewIrDot;
    private TextView tvIrStatus;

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
            int amber = getResources().getColor(R.color.eva_amber);
            tvIrStatus.setTextColor(amber);
            viewIrDot.setBackgroundColor(amber);
            uiHandler.postDelayed(resetIrStatusRunnable, IR_FLASH_DURATION_MS);
        }

        @Override
        public void onTransmitFailure() {
            uiHandler.removeCallbacks(resetIrStatusRunnable);
            if (!transmitter.hasIrEmitter()) {
                int err = getResources().getColor(R.color.status_error);
                tvIrStatus.setText(R.string.ir_missing);
                tvIrStatus.setTextColor(err);
                viewIrDot.setBackgroundColor(err);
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
        tvTemp = (TextView) findViewById(R.id.tvTemp);
        tvTempUnit = (TextView) findViewById(R.id.tvTempUnit);
        evaTempBar = (EvaTempBarView) findViewById(R.id.evaTempBar);
        ivHeroModeIcon = (EvaIconView) findViewById(R.id.ivHeroModeIcon);
        tvHeroMode = (TextView) findViewById(R.id.tvHeroMode);

        btnTempDown = (Button) findViewById(R.id.btnTempDown);
        btnPower = findViewById(R.id.btnPower);
        ivPowerIcon = (EvaIconView) findViewById(R.id.ivPowerIcon);
        tvPowerLabel = (TextView) findViewById(R.id.tvPowerLabel);
        tvPowerBadge = (TextView) findViewById(R.id.tvPowerBadge);
        btnTempUp = (Button) findViewById(R.id.btnTempUp);
        btnProtocol = (Button) findViewById(R.id.btnProtocol);

        btnMode = findViewById(R.id.btnMode);
        tvModeVal = (TextView) findViewById(R.id.tvModeVal);
        ivModeIcon = (EvaIconView) findViewById(R.id.ivModeIcon);

        btnFan = findViewById(R.id.btnFan);
        tvFanVal = (TextView) findViewById(R.id.tvFanVal);
        ivFanIcon = (EvaIconView) findViewById(R.id.ivFanIcon);

        btnBoost = findViewById(R.id.btnBoost);
        tvBoostVal = (TextView) findViewById(R.id.tvBoostVal);
        ivBoostIcon = (EvaIconView) findViewById(R.id.ivBoostIcon);

        btnSwingV = findViewById(R.id.btnSwingV);
        tvSwingVVal = (TextView) findViewById(R.id.tvSwingVVal);
        ivSwingVIcon = (EvaIconView) findViewById(R.id.ivSwingVIcon);

        btnSwingH = findViewById(R.id.btnSwingH);
        tvSwingHVal = (TextView) findViewById(R.id.tvSwingHVal);
        ivSwingHIcon = (EvaIconView) findViewById(R.id.ivSwingHIcon);

        btnSleep = findViewById(R.id.btnSleep);
        tvSleepVal = (TextView) findViewById(R.id.tvSleepVal);
        ivSleepIcon = (EvaIconView) findViewById(R.id.ivSleepIcon);

        btnClean = findViewById(R.id.btnClean);
        tvCleanVal = (TextView) findViewById(R.id.tvCleanVal);
        ivCleanIcon = (EvaIconView) findViewById(R.id.ivCleanIcon);

        btnTimer = findViewById(R.id.btnTimer);
        tvTimerVal = (TextView) findViewById(R.id.tvTimerVal);
        ivTimerIcon = (EvaIconView) findViewById(R.id.ivTimerIcon);

        btnDisplay = findViewById(R.id.btnDisplay);
        tvLedVal = (TextView) findViewById(R.id.tvLedVal);
        ivLedIcon = (EvaIconView) findViewById(R.id.ivLedIcon);

        viewIrDot = findViewById(R.id.viewIrDot);
        tvIrStatus = (TextView) findViewById(R.id.tvIrStatus);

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
            int green = getResources().getColor(R.color.eva_green);
            tvIrStatus.setText(R.string.ir_ready);
            tvIrStatus.setTextColor(green);
            viewIrDot.setBackgroundColor(green);
        } else {
            int err = getResources().getColor(R.color.status_error);
            tvIrStatus.setText(R.string.ir_missing);
            tvIrStatus.setTextColor(err);
            viewIrDot.setBackgroundColor(err);
        }
    }

    private void renderUi() {
        int evaGreen = getResources().getColor(R.color.eva_green);
        int evaAmber = getResources().getColor(R.color.eva_amber);
        int evaBg = getResources().getColor(R.color.eva_bg);
        int textWhite = getResources().getColor(R.color.text_white);
        int textMuted = getResources().getColor(R.color.text_muted);
        int iconMuted = getResources().getColor(R.color.icon_muted);

        // Protocol selector
        btnProtocol.setText(state.getProtocolName() + "  \u25BE");

        // Hero Temperature & 15-Segment Bar
        if (state.power) {
            tvTemp.setText(String.valueOf(state.tempC));
            tvTemp.setTextColor(evaAmber);
            tvTempUnit.setTextColor(evaAmber);
        } else {
            tvTemp.setText("--");
            tvTemp.setTextColor(textMuted);
            tvTempUnit.setTextColor(textMuted);
        }
        evaTempBar.setTemp(state.tempC, state.power);

        // Hero Current Mode
        int modeIcon = getModeIcon(state.mode);
        tvHeroMode.setText(state.power ? state.getModeLabel() : "STANDBY");
        tvHeroMode.setTextColor(state.power ? evaGreen : textMuted);
        ivHeroModeIcon.setIcon(modeIcon, state.power ? evaGreen : textMuted);

        // Primary Power Button
        if (state.power) {
            btnPower.setBackgroundResource(R.drawable.bg_btn_power_on);
            ivPowerIcon.setIcon(EvaIconView.ICON_POWER, evaBg);
            tvPowerLabel.setTextColor(evaBg);
            tvPowerBadge.setText(R.string.badge_on);
            tvPowerBadge.setBackgroundColor(getResources().getColor(R.color.eva_green_dark));
            tvPowerBadge.setTextColor(evaGreen);
        } else {
            btnPower.setBackgroundResource(R.drawable.bg_btn_power_off);
            ivPowerIcon.setIcon(EvaIconView.ICON_POWER, evaGreen);
            tvPowerLabel.setTextColor(evaGreen);
            tvPowerBadge.setText(R.string.badge_off);
            tvPowerBadge.setBackgroundColor(evaBg);
            tvPowerBadge.setTextColor(getResources().getColor(R.color.text_label));
        }

        // Control Bank 3x3 Tiles
        styleTile(btnMode, tvModeVal, ivModeIcon, state.getModeLabel(), modeIcon, state.power, evaGreen, textWhite, iconMuted);
        styleTile(btnFan, tvFanVal, ivFanIcon, state.getFanLabel(), EvaIconView.ICON_FAN, state.power && state.fan != HaierState.FAN_AUTO, evaGreen, textWhite, iconMuted);
        styleTile(btnBoost, tvBoostVal, ivBoostIcon, state.getBoostLabel(), EvaIconView.ICON_BOLT, state.boost != HaierState.BOOST_NORMAL, evaGreen, textWhite, iconMuted);
        styleTile(btnSwingV, tvSwingVVal, ivSwingVIcon, state.getSwingVLabel(), EvaIconView.ICON_SWING_V, state.swingV != HaierState.SWING_V_OFF, evaGreen, textWhite, iconMuted);
        styleTile(btnSwingH, tvSwingHVal, ivSwingHIcon, state.getSwingHLabel(), EvaIconView.ICON_SWING_H, state.swingH != HaierState.SWING_H_OFF, evaGreen, textWhite, iconMuted);
        styleTile(btnSleep, tvSleepVal, ivSleepIcon, state.sleep ? "ON" : "OFF", EvaIconView.ICON_MOON, state.sleep, evaGreen, textWhite, iconMuted);
        styleTile(btnClean, tvCleanVal, ivCleanIcon, state.healthClean ? "ON" : "OFF", EvaIconView.ICON_SPARKLES, state.healthClean, evaGreen, textWhite, iconMuted);

        String timerVal = (state.offTimerHours > 0) ? (state.offTimerHours + "H") : "OFF";
        styleTile(btnTimer, tvTimerVal, ivTimerIcon, timerVal, EvaIconView.ICON_TIMER, state.offTimerHours > 0, evaGreen, textWhite, iconMuted);

        // LED tile: matches reference where LED ON has dark panel with bright green ON + green bulb
        boolean ledOn = !state.ledOff;
        btnDisplay.setBackgroundResource(R.drawable.bg_btn_dark);
        tvLedVal.setText(ledOn ? "ON" : "OFF");
        tvLedVal.setTextColor(ledOn ? evaGreen : textWhite);
        ivLedIcon.setIcon(EvaIconView.ICON_BULB, ledOn ? evaGreen : iconMuted);
    }

    private void styleTile(View tile, TextView valueTv, EvaIconView iconView,
                           String valueText, int iconType, boolean active,
                           int activeColor, int defaultTextColor, int defaultIconColor) {
        tile.setBackgroundResource(active ? R.drawable.bg_btn_active : R.drawable.bg_btn_dark);
        valueTv.setText(valueText);
        valueTv.setTextColor(active ? activeColor : defaultTextColor);
        iconView.setIcon(iconType, active ? activeColor : defaultIconColor);
    }

    private int getModeIcon(int mode) {
        switch (mode) {
            case HaierState.MODE_HEAT:
                return EvaIconView.ICON_FLAME;
            case HaierState.MODE_DRY:
                return EvaIconView.ICON_DROP;
            case HaierState.MODE_FAN:
                return EvaIconView.ICON_FAN;
            case HaierState.MODE_AUTO:
                return EvaIconView.ICON_AUTO;
            case HaierState.MODE_COOL:
            default:
                return EvaIconView.ICON_SNOWFLAKE;
        }
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        state.protocol = clamp(prefs.getInt(KEY_PROTOCOL, HaierState.PROTOCOL_AC176), 0, 2);
        state.power = prefs.getBoolean(KEY_POWER, true);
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
