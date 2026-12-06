package com.haier.pearl.remote;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

/**
 * Asynchronous IR transmitter backed by a single HandlerThread so rapid button
 * presses never block or lag the UI thread on Samsung Galaxy Note 4.
 */
public final class IrTransmitter {

    public interface TransmitCallback {
        void onTransmitSuccess();
        void onTransmitFailure();
    }

    private final ConsumerIrManager irManager;
    private final boolean hasEmitter;
    private final HandlerThread workerThread;
    private final Handler workerHandler;
    private final Handler mainHandler;
    private volatile boolean released = false;

    public IrTransmitter(Context context) {
        this.mainHandler = new Handler(Looper.getMainLooper());
        ConsumerIrManager mgr = null;
        boolean emitter = false;
        try {
            mgr = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
            if (mgr != null) {
                emitter = mgr.hasIrEmitter();
            }
        } catch (Throwable ignored) {
            mgr = null;
            emitter = false;
        }
        this.irManager = mgr;
        this.hasEmitter = emitter;

        this.workerThread = new HandlerThread("HaierIrTxThread");
        this.workerThread.start();
        this.workerHandler = new Handler(workerThread.getLooper());
    }

    public boolean hasIrEmitter() {
        return hasEmitter;
    }

    public void transmit(final HaierState stateSnapshot, final int buttonId, final TransmitCallback callback) {
        if (released || !hasEmitter || irManager == null) {
            if (callback != null) {
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onTransmitFailure();
                    }
                });
            }
            return;
        }

        workerHandler.post(new Runnable() {
            @Override
            public void run() {
                if (released) {
                    return;
                }
                try {
                    int[] pattern = HaierIrEncoder.buildPattern(stateSnapshot, buttonId);
                    irManager.transmit(HaierIrEncoder.CARRIER_FREQ_HZ, pattern);
                    if (callback != null) {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                callback.onTransmitSuccess();
                            }
                        });
                    }
                } catch (Throwable t) {
                    if (callback != null) {
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                callback.onTransmitFailure();
                            }
                        });
                    }
                }
            }
        });
    }

    public void release() {
        released = true;
        workerHandler.removeCallbacksAndMessages(null);
        workerThread.quitSafely();
    }
}
