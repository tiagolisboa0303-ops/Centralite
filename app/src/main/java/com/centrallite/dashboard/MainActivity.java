package com.centrallite.dashboard;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.ColorMatrixColorFilter;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.p2p.WifiP2pManager;
import android.net.wifi.p2p.WifiP2pGroup;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.view.KeyEvent;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.CheckBox;
import android.text.TextUtils;
import android.widget.Toast;
import android.text.InputType;
import android.speech.tts.TextToSpeech;
import android.speech.RecognizerIntent;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import java.util.Locale;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.text.Normalizer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONObject;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;


public class MainActivity extends Activity implements LocationListener {
    private static final String WAZE_PACKAGE = "com.waze";
    private static final String SPOTIFY_LEGACY_SHA256 =
            "f78474debe566d14b3c1e1ddf5f5b3e3af05af967209f9fd42afab1ebeb95093";
    private static final String WAZE_COMPAT_PAGE = "https://www.apkmirror.com/apk/waze/waze-gps-maps-traffic-alerts-live-navigation/waze-gps-maps-traffic-alerts-live-navigation-4-89-0-1-release/waze-navigation-live-traffic-4-89-0-1-android-apk-download/";
    private static final String SLATE_MODE_PATH = "/sys/class/power_supply/battery/batt_slate_mode";
    private static final String MAGISK_BATTERY_POLICY =
            "magiskpolicy --live \"allow magisk sysfs_battery_supply file { open read write getattr }\"";

    private FrameLayout root;
    private DashboardView dashboard;
    private CarMotionView carMotion;
    private FordSplashView fordSplash;
    private FrameLayout musicCard;
    private FrameLayout mapCard;
    private BrightnessSeekBar brightnessSlider;
    private boolean brightnessDragging;
    private boolean brightnessGestureChanged;
    private static final String PREF_SCREEN_BRIGHTNESS = "screen_brightness_percent";
    private static final int MIN_BRIGHTNESS = 5;
    private static final int MAX_BRIGHTNESS = 100;
    private int brightnessPercent = 50;
    private boolean brightnessChosen;
    private MapView miniMap;
    private Marker mapMarker;
    private TextView mapStatus;
    private Boolean mapOnlineAllowed;
    private boolean mapCentered;
    private long lastGpsFixAt;
    private boolean mapResumed;
    private AmbientWaveView ambientWave;
    private Typeface fusionRegular = Typeface.DEFAULT;
    private Typeface fusionBold = Typeface.DEFAULT_BOLD;
    private TextView musicTitleView;
    private TextView musicSourceView;
    private ImageView musicArtwork;
    private ProgressBar musicProgress;
    private TextView musicTime;
    private TextView musicDuration;
    private TextView musicEyebrow;
    private TextView playerMenu;
    private TransportButton[] playerControls;
    private String lastArtworkKey = "";
    private int playerState = PlaybackState.STATE_NONE;
    private static final int PLAYER_BLUE = 0xff77c7ff;
    private static final int PLAYER_TEXT = 0xfff2f5f8;
    private static final int PLAYER_MUTED = 0xffa3afbd;
    private TextView musicAccess;
    private boolean musicPanelVisible = true;
    private Bitmap lastArtwork;
    private boolean dashboardForeground;
    // Only a user-requested screen mirror suppresses the startup return timer.
    private boolean manualMirrorForeground;
    private static final String PREF_RETURN_DASHBOARD = "airplay_return_dashboard";
    private static final String[] LOCAL_MUSIC_PACKAGES = {
            "com.sec.android.app.music", "com.samsung.music", "com.android.music"
    };
    private final Runnable panelRefresh = new Runnable() {
        @Override public void run() {
            if (!dashboardForeground || parkingMode) return;
            refreshPanels();
            handler.postDelayed(this, 1000);
        }
    };
    private LocationManager locationManager;
    private BroadcastReceiver batteryReceiver;
    private BroadcastReceiver bluetoothReceiver;
    private BroadcastReceiver externalPowerReceiver;
    private BluetoothAdapter bluetoothAdapter;
    private WifiManager wifiManager;
    private WifiP2pManager p2pManager;
    private WifiP2pManager.Channel p2pChannel;
    private String p2pSsid = "", p2pKey = "";
    private boolean p2pStopping;
    private static final String AP_MODE = "airplay_direct_test";
    private static final String AIR_RECEIVER_PACKAGE = "com.softmedia.receiver.lite";
    private static final String FREE_RECEIVER_PACKAGE = "dev.imirror.receiver";
    private static final String PREF_AIR_RECEIVER = "airplay_receiver_package";
    private static final int MAX_DIRECT_RETRIES = 3;
    private boolean apPending, apOwned, apRetryScheduled, apRetryBlocked;
    private int apRetryCount;
    private int directGroupMisses, receiverServiceMisses;
    private int directProbeSerial, p2pRemoveTicket;
    private boolean directManualProbePending;
    private long lastDirectFailureAt, lastReceiverRestartAt;
    private static final long DIRECT_RETRY_COOLDOWN_MS = 45000L;
    private static final long RECEIVER_RETRY_COOLDOWN_MS = 30000L;
    private volatile int apGeneration;
    private String apStatus = "Desativado";
    private String receiverStatus = "Aguardando Wi-Fi Direct";
    private volatile int receiverRestartTicket;
    private String receiverLaunchedPackage;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService rootPowerExecutor = Executors.newSingleThreadExecutor();
    private final Object rootShellLock = new Object();
    private Process rootShellProcess;
    private BufferedWriter rootShellWriter;
    private BufferedReader rootShellReader;
    private int rootShellCommandId = 0;
    private volatile boolean rootPowerAvailable = false;
    private volatile int lastSlateMode = -1;
    private Boolean lastChargingState = null;
    private boolean syncLinkConnected = false;
    private boolean driveSessionActive = false;
    private static final long SYNC_OFF_DEBOUNCE_MS = 10000L;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean greetingPending = false;
    private long lastGreetingAt = 0L;
    private long lastShutdownSequenceAt = 0L;
    private MediaPlayer shutdownPlayer;
    private boolean parkingMode = false;
    private boolean parkingShouldDisableCharging = false;
    private long lastStartupSequenceAt = 0L;
    private boolean resumeChromeOnNextReturn = false;
    private boolean greetingWaitingForSync = false;
    private boolean resumeMusicWaitingForSync = false;
    private long newPipeDownloadId = -1L;
    private BroadcastReceiver newPipeDownloadReceiver;
    private BroadcastReceiver newPipePackageReceiver;
    private static final int REQ_VOICE_COMMAND = 501;
    private static final String PREFS = "central_lite_prefs";
    private static final String PREF_RESUME_MUSIC = "resume_music_on_ignition";
    private static final String PREF_LAST_MEDIA = "last_media_source";
    private static final String PREF_IPHONE_SSID = "iphone_hotspot_ssid";
    private static final String NEWPIPE_PKG = "org.schabi.newpipe";
    private static final String NEWPIPE_APK_URL = "https://github.com/TeamNewPipe/NewPipe/releases/download/v0.28.7/NewPipe_v0.28.7.apk";

    private final Runnable parkingRunnable = new Runnable() {
        @Override public void run() {
            enterParkingMode();
        }
    };

    private final Runnable syncDisconnectParkingRunnable = new Runnable() {
        @Override public void run() {
            if (!syncLinkConnected && driveSessionActive) {
                handleSyncIgnitionOff();
            }
        }
    };

    private final Runnable noSyncParkingRunnable = new Runnable() {
        @Override public void run() {
            if (!syncLinkConnected && !driveSessionActive) {
                // No SYNC on a cold start may simply mean wall charging.
                // Enter low-power standby, but keep charging enabled.
                parkingShouldDisableCharging = false;
                enterParkingMode();
            }
        }
    };

    private final Runnable syncAutoRetryRunnable = new Runnable() {
        @Override public void run() {
            if (parkingMode) return;
            if (bluetoothAdapter != null) {
                try {
                    if (!syncLinkConnected) {
                        autoConnectSync(false);
                    } else {
                        dashboard.syncStatus = "Conectado";
                        dashboard.invalidate();
                        monitorDirectNetwork();
                    }
                } catch (Exception ignored) { }
            }
            handler.postDelayed(this, 12000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // DM Sans is bundled for use without internet (Android 5.1 compatible).
        try {
            fusionRegular = Typeface.createFromAsset(getAssets(), "fonts/DMSans-Regular.ttf");
            fusionBold = Typeface.createFromAsset(getAssets(), "fonts/DMSans-Bold.ttf");
        } catch (Exception ignored) { }
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        dashboard = new DashboardView(this);
        root.addView(dashboard, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        carMotion = new CarMotionView(this);
        root.addView(carMotion, new FrameLayout.LayoutParams(1, 1));
        ambientWave = new AmbientWaveView(this);
        root.addView(ambientWave, new FrameLayout.LayoutParams(1, 1));

        fordSplash = new FordSplashView(this);
        root.addView(fordSplash, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);
        initializeAirPlayDefaults();
        setupMusicPanel();
        loadBrightnessPreference();
        setupMiniMap();
        setupBrightnessSlider();
        applyDashboardBrightness();
        positionOverlayViews();
        enterImmersiveMode();
        initVoiceAssistant();

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        setupNewPipeInstallerReceivers();
        startBluetoothMonitor();
        startBatteryMonitor();
        startExternalPowerMonitor();
        startGps();

        // Root power control: on every app start/reboot, fail safe to normal charging.
        // This also asks Magisk for Central Lite root permission the first time.
        handler.postDelayed(new Runnable() {
            @Override public void run() { primeRootPowerControl(); }
        }, 650);

        handler.postDelayed(syncAutoRetryRunnable, 2800);

        // On a normal launcher start, give Android a moment to finish booting the UI
        // and then try the already-paired Ford SYNC automatically.
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                autoConnectSync(false);
            }
        }, 1400);

        if (getIntent() != null && getIntent().getBooleanExtra("wake_from_sync", false)) {
            handler.postDelayed(new Runnable() {
                @Override public void run() { handleSyncWakeIntent(); }
            }, 120);
        } else if (getIntent() != null && getIntent().getBooleanExtra("wake_from_power", false)) {
            handler.postDelayed(new Runnable() {
                @Override public void run() { beginSyncSearch(); }
            }, 250);
        }
        handleExternalIntent(getIntent());

        handler.postDelayed(new Runnable() {
            @Override public void run() { beginSyncSearch(); }
        }, 350);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("wake_from_sync", false)) {
            handleSyncWakeIntent();
        } else if (intent != null && intent.getBooleanExtra("wake_from_power", false)) {
            beginSyncSearch();
        }
        handleExternalIntent(intent);
    }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    private void startGps() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        // GPS stays asleep until Ford SYNC confirms the car is actually on.
        if (syncLinkConnected || driveSessionActive) {
            requestLocationUpdates();
        } else {
            dashboard.gpsStatus = "Standby";
            dashboard.invalidate();
        }
    }

    @SuppressWarnings("MissingPermission")
    private void requestLocationUpdates() {
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this);
            dashboard.gpsStatus = "Procurando";
        } catch (Exception e) {
            dashboard.gpsStatus = "Indisponível";
        }
        dashboard.invalidate();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestLocationUpdates();
        } else {
            dashboard.gpsStatus = "Sem permissão";
            dashboard.invalidate();
        }
    }

    private void startBatteryMonitor() {
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean chargingNow = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL;

                dashboard.battery = scale > 0 ? Math.round(level * 100f / scale) : 0;
                dashboard.charging = chargingNow;

                // The Fusion 2014 12 V outlet may stay powered with the engine off,
                // so charging state is display-only. Ford SYNC is our ignition signal.
                lastChargingState = chargingNow;
                dashboard.invalidate();
            }
        };
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    private void startExternalPowerMonitor() {
        externalPowerReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent == null) return;
                if (Intent.ACTION_POWER_CONNECTED.equals(intent.getAction())) {
                    // A physical cable reconnect is an explicit request to charge.
                    // The Fusion outlet remaining continuously powered after ignition-off
                    // does not emit a new CONNECTED event, so the normal parked-car ECO
                    // behavior is preserved.
                    parkingShouldDisableCharging = false;
                    setSlateModeAsync(false, false, null);
                    handler.postDelayed(new Runnable() {
                        @Override public void run() {
                            setSlateModeAsync(false, false, null);
                        }
                    }, 1200);
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        registerReceiver(externalPowerReceiver, filter);
    }

    /**
     * Android 5.1 helper for old Waze builds.
     * Forces High Accuracy (GPS + network) through the rooted system setting and
     * keeps Central Lite's GPS listener alive while navigation is open.
     */
    private void ensureNavigationLocationReady() {
        if (locationManager != null) {
            try { requestLocationUpdates(); } catch (Exception ignored) { }
        }
        try {
            rootPowerExecutor.execute(new Runnable() {
                @Override public void run() {
                    runRootCommand("settings put secure location_mode 3");
                }
            });
        } catch (Exception ignored) { }
    }

    private void startBluetoothMonitor() {
        bluetoothReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && isSyncDevice(device)) {
                    if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)) {
                        syncLinkConnected = true;
                        handler.removeCallbacks(syncDisconnectParkingRunnable);
                        handler.removeCallbacks(noSyncParkingRunnable);
                        dashboard.syncStatus = "Conectado";
                        dashboard.invalidate();
                        onSyncConnectedForIgnition();
                    } else if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action)) {
                        syncLinkConnected = false;
                        dashboard.syncStatus = "SYNC desligado";
                        dashboard.invalidate();
                        handler.removeCallbacks(syncDisconnectParkingRunnable);

                        // A quick Bluetooth dropout should not put the tablet to sleep while driving.
                        // Give SYNC ten seconds to come back before treating it as ignition off.
                        if (driveSessionActive) {
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    if (!syncLinkConnected && driveSessionActive) autoConnectSync(false);
                                }
                            }, 1800);
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    if (!syncLinkConnected && driveSessionActive) autoConnectSync(false);
                                }
                            }, 5200);
                            handler.postDelayed(syncDisconnectParkingRunnable, SYNC_OFF_DEBOUNCE_MS);
                        } else {
                            handler.postDelayed(noSyncParkingRunnable, 8000);
                        }
                    }
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        registerReceiver(bluetoothReceiver, filter);
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location == null) return;
        float kmh = location.hasSpeed() ? location.getSpeed() * 3.6f : 0f;
        if (kmh < 1.5f) kmh = 0f;
        dashboard.speed = Math.round(kmh);
        dashboard.gpsStatus = "Conectado";
        lastGpsFixAt = SystemClock.elapsedRealtime();
        updateMiniMap(location);
        dashboard.invalidate();
    }

    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(String provider) { dashboard.gpsStatus = "Ligado"; dashboard.invalidate(); }
    @Override public void onProviderDisabled(String provider) { dashboard.gpsStatus = "Desligado"; dashboard.invalidate(); }

    @Override
    protected void onResume() {
        super.onResume();
        // Returning via Home ends the deliberate foreground handoff, not the AirPlay session.
        manualMirrorForeground = false;
        enterImmersiveMode();
        ensureSavedWifiConnection();
        dashboardForeground = true;
        // Re-check the actual group after returning from the receiver or settings.
        monitorDirectNetwork();
        if (!parkingMode) {
            if (!brightnessChosen) brightnessPercent = readSystemBrightnessPercent();
            applyDashboardBrightness();
            refreshBrightnessControl();
            if (ambientWave != null) ambientWave.startAnimations();
            if (carMotion != null) carMotion.startAnimations();
            resumeMiniMap();
        }
        handler.removeCallbacks(panelRefresh);
        handler.post(panelRefresh);
        // If the user came back from Bluetooth settings, refresh the SYNC state.
        handler.postDelayed(new Runnable() {
            @Override public void run() { updateSyncStatus(); }
        }, 500);

        // Chrome/YouTube on Android 5.1 often pauses when it loses the foreground.
        // If Chrome was opened from our dashboard for music, explicitly ask Android
        // to resume the active media session when Central Lite comes back.
        if (resumeChromeOnNextReturn && !parkingMode) {
            resumeChromeOnNextReturn = false;
            showMusicPanel();
            handler.postDelayed(new Runnable() {
                @Override public void run() { resumeChromeAudioIfNeeded(); }
            }, 450);
            handler.postDelayed(new Runnable() {
                @Override public void run() { resumeChromeAudioIfNeeded(); }
            }, 1200);
        }
    }

    @Override
    protected void onPause() {
        if (brightnessDragging && brightnessGestureChanged) {
            brightnessDragging = false;
            brightnessGestureChanged = false;
            commitBrightnessSelection();
        }
        dashboardForeground = false;
        handler.removeCallbacks(panelRefresh);
        if (ambientWave != null) ambientWave.stopAnimations();
        if (carMotion != null) carMotion.stopAnimations();
        pauseMiniMap();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (batteryReceiver != null) {
            try { unregisterReceiver(batteryReceiver); } catch (Exception ignored) { }
        }
        if (bluetoothReceiver != null) {
            try { unregisterReceiver(bluetoothReceiver); } catch (Exception ignored) { }
        }
        if (externalPowerReceiver != null) {
            try { unregisterReceiver(externalPowerReceiver); } catch (Exception ignored) { }
        }
        if (newPipeDownloadReceiver != null) {
            try { unregisterReceiver(newPipeDownloadReceiver); } catch (Exception ignored) { }
        }
        if (newPipePackageReceiver != null) {
            try { unregisterReceiver(newPipePackageReceiver); } catch (Exception ignored) { }
        }
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) { }
        }
        // If Android recreates the launcher while iMirror is foreground, do not
        // destroy the live network or force-stop a working receiver. A new
        // launcher instance will adopt the existing group. Normal ECO/finish
        // still tears down the group and receiver using the established path.
        if (manualMirrorForeground && driveSessionActive && syncLinkConnected &&
                !parkingMode && !isFinishing()) {
            ++apGeneration;
            ++receiverRestartTicket;
            ++directProbeSerial;
        } else {
            stopLocalAp();
        }
        handler.removeCallbacksAndMessages(null);
        if (dashboard != null) dashboard.stopAnimations();
        if (carMotion != null) carMotion.stopAnimations();
        if (ambientWave != null) ambientWave.stopAnimations();
        pauseMiniMap();
        if (miniMap != null) {
            try { miniMap.onDetach(); } catch (Exception ignored) { }
        }
        if (tts != null) {
            try { tts.stop(); tts.shutdown(); } catch (Exception ignored) { }
            tts = null;
        }
        if (shutdownPlayer != null) {
            try { shutdownPlayer.release(); } catch (Exception ignored) { }
            shutdownPlayer = null;
        }
        closeRootShell();
        try { rootPowerExecutor.shutdownNow(); } catch (Exception ignored) { }
    }

    private void handleSyncIgnitionOff() {
        long now = SystemClock.uptimeMillis();
        if (lastShutdownSequenceAt != 0L && now - lastShutdownSequenceAt < 2500L) return;
        lastShutdownSequenceAt = now;
        syncLinkConnected = false;
        driveSessionActive = false;
        rememberAndPauseMusicForParking();
        if (fordSplash != null && dashboardForeground) fordSplash.play();
        greetingWaitingForSync = false;
        resumeMusicWaitingForSync = false;
        handler.removeCallbacks(parkingRunnable);
        handler.removeCallbacks(syncAutoRetryRunnable);
        handler.removeCallbacks(syncDisconnectParkingRunnable);
        if (carMotion != null) {
            carMotion.startAnimations();
            carMotion.startHazardAnimation();
        }
        playShutdownChime();
        parkingShouldDisableCharging = true;
        scheduleParkingMode();
    }

    private void scheduleParkingMode() {
        handler.removeCallbacks(parkingRunnable);
        // Give the hazard animation and shutdown chime time to finish first.
        handler.postDelayed(parkingRunnable, 3600);
    }

    private void enterParkingMode() {
        if (parkingMode) return;
        parkingMode = true;
        refreshBrightnessControl();
        handler.removeCallbacks(panelRefresh);
        stopLocalAp();

        // Cut charging only after a confirmed end of a driving session.
        // If the app simply starts without SYNC (for example on a wall charger),
        // charging remains enabled while screen/Wi-Fi/GPS enter low-power standby.
        if (parkingShouldDisableCharging) {
            setSlateModeAsync(true, true, new RootPowerCallback() {
                @Override public void onComplete(boolean success, int state) {
                    if (dashboard != null && parkingMode) {
                        dashboard.syncStatus = success ? "Standby SYNC • ECO" : "Standby • carga ON";
                        dashboard.invalidate();
                    }
                }
            });
        } else {
            setSlateModeAsync(false, false, null);
        }

        // Stop the work that matters most for battery drain while the car is parked.
        try {
            if (locationManager != null) locationManager.removeUpdates(this);
        } catch (Exception ignored) { }
        if (carMotion != null) carMotion.stopAnimations();
        if (ambientWave != null) ambientWave.stopAnimations();
        pauseMiniMap();
        if (dashboard != null) dashboard.stopAnimations();

        // Keep Bluetooth ON at idle: it is the low-power ignition sensor that lets the
        // tablet notice Ford SYNC returning. Wi-Fi/GPS/rendering are stopped.
        handler.removeCallbacks(syncAutoRetryRunnable);
        handler.removeCallbacks(syncDisconnectParkingRunnable);
        if (bluetoothAdapter != null) {
            try { bluetoothAdapter.cancelDiscovery(); } catch (Exception ignored) { }
            if (!bluetoothAdapter.isEnabled()) {
                try { bluetoothAdapter.enable(); } catch (Exception ignored) { }
            }
        }
        if (wifiManager != null && wifiManager.isWifiEnabled()) {
            try { wifiManager.setWifiEnabled(false); } catch (Exception ignored) { }
        }
        if (dashboard != null) {
            dashboard.syncStatus = "Standby SYNC";
            dashboard.invalidate();
        }

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);

        // Android 5.1: avoid Device Administrator/lockNow because Play Protect can block
        // sideloaded apps that request sensitive device-control capabilities.
        // Clearing KEEP_SCREEN_ON lets the tablet use its normal screen timeout.
        // We dim immediately so parked battery drain is minimal while the timeout counts down.
        try {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = 0.01f;
            getWindow().setAttributes(lp);
        } catch (Exception ignored) { }
        // Keep Central Lite as the foreground/home task. Do NOT move the task to the
        // background, because that exposes Samsung's normal Android launcher while parked.
        // With root we ask Android to sleep the display directly; if that fails, the
        // already-dimmed screen will still turn off using the normal system timeout.
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (parkingMode) requestRootScreenSleep();
            }
        }, 700);
    }

    private void exitParkingMode() {
        handler.removeCallbacks(parkingRunnable);
        boolean wasParking = parkingMode;
        parkingMode = false;

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // Keep the selected driving brightness; the parking override remains independent.
        if (wasParking && brightnessChosen) applyDeviceBrightness();
        if (!brightnessChosen) brightnessPercent = readSystemBrightnessPercent();
        applyDashboardBrightness();
        refreshBrightnessControl();

        if (!wasParking) return;
        if (dashboardForeground) {
            handler.removeCallbacks(panelRefresh);
            handler.post(panelRefresh);
        }

        if (syncLinkConnected) {
            parkingShouldDisableCharging = false;
            setSlateModeAsync(false, false, null);
            ensureNavigationLocationReady();
        }

        if (dashboard != null) dashboard.startAnimations();
        if (dashboardForeground) {
            if (carMotion != null) carMotion.startAnimations();
            if (ambientWave != null) ambientWave.startAnimations();
            resumeMiniMap();
        }
        requestLocationUpdates();

        ensureSavedWifiConnection();
        if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()) {
            try { bluetoothAdapter.enable(); } catch (Exception ignored) { }
        }
        handler.removeCallbacks(syncAutoRetryRunnable);
        handler.postDelayed(syncAutoRetryRunnable, 2500);
    }

    private void beginSyncSearch() {
        greetingWaitingForSync = true;
        if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()) {
            try { bluetoothAdapter.enable(); } catch (Exception ignored) { }
        }
        if (dashboard != null) {
            dashboard.syncStatus = "Procurando SYNC";
            dashboard.invalidate();
        }
        handler.removeCallbacks(noSyncParkingRunnable);
        handler.postDelayed(new Runnable() {
            @Override public void run() { autoConnectSync(false); }
        }, 700);
        // If Central Lite was opened while the car is parked, do not leave the screen/GPS awake.
        handler.postDelayed(noSyncParkingRunnable, 22000);
    }

    private void handleSyncWakeIntent() {
        syncLinkConnected = true;
        handler.removeCallbacks(noSyncParkingRunnable);
        handler.removeCallbacks(syncDisconnectParkingRunnable);
        onSyncConnectedForIgnition();
    }

    private void startDriveSessionAfterSyncConnected() {
        if (driveSessionActive && !parkingMode) return;
        driveSessionActive = true;
        apRetryCount = 0;
        apRetryBlocked = false;
        syncLinkConnected = true;
        long now = SystemClock.uptimeMillis();
        lastStartupSequenceAt = now;

        // Wake the display directly from root first. This preserves Central Lite as the
        // foreground task and avoids flashing Samsung's launcher during ignition wake-up.
        requestRootScreenWake();

        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (Exception ignored) { }

        exitParkingMode();
        enterImmersiveMode();
        requestLocationUpdates();
        ensureSavedWifiConnection();
        greetingWaitingForSync = false;
        resumeMusicWaitingForSync = !localApMode() && getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(PREF_RESUME_MUSIC, false);

        try {
            Intent self = new Intent(this, MainActivity.class);
            self.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(self);
        } catch (Exception ignored) { }

        if (fordSplash != null) fordSplash.play();
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (carMotion != null) carMotion.startIgnitionAnimation();
                if (dashboard != null) dashboard.startIgnitionAnimation();
            }
        }, 1500);

        // Greeting only after the Ford SYNC Bluetooth link is confirmed.
        handler.postDelayed(new Runnable() {
            @Override public void run() { speakStartupGreeting(); }
        }, 2400);

        if (resumeMusicWaitingForSync) {
            resumeMusicWaitingForSync = false;
            handler.postDelayed(new Runnable() {
                @Override public void run() { resumeLastMusicAfterIgnition(); }
            }, 7800);
        }

        handler.removeCallbacks(syncAutoRetryRunnable);
        handler.postDelayed(syncAutoRetryRunnable, 12000);
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                try { getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON); }
                catch (Exception ignored) { }
            }
        }, 2600);
    }

    private interface RootPowerCallback {
        void onComplete(boolean success, int state);
    }

    private static class RootCommandResult {
        final boolean success;
        final String output;
        RootCommandResult(boolean success, String output) {
            this.success = success;
            this.output = output == null ? "" : output.trim();
        }
    }

    private void primeRootPowerControl() {
        // Safe startup default: charging ON. This reapplies the SELinux rule after every reboot.
        setSlateModeAsync(false, false, new RootPowerCallback() {
            @Override public void onComplete(boolean success, int state) {
                rootPowerAvailable = success;
                if (!success) {
                    Toast.makeText(MainActivity.this,
                            "Central Lite: conceda acesso root no Magisk para controlar a carga",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void setSlateModeAsync(final boolean enabled, final boolean notifyOnFailure,
                                   final RootPowerCallback callback) {
        final int target = enabled ? 1 : 0;
        try {
            rootPowerExecutor.execute(new Runnable() {
                @Override public void run() {
                    String command = MAGISK_BATTERY_POLICY + " >/dev/null 2>&1; " +
                            "echo " + target + " > " + SLATE_MODE_PATH + "; " +
                            "cat " + SLATE_MODE_PATH;
                    RootCommandResult result = runRootCommand(command);
                    boolean ok = result.success && outputEndsWithState(result.output, target);

                    // Fail-safe: a failed request to disable charging must never leave the
                    // tablet in an unknown no-charge state. Explicitly restore mode 0.
                    if (!ok && target == 1) {
                        RootCommandResult recovery = runRootCommand(
                                MAGISK_BATTERY_POLICY + " >/dev/null 2>&1; " +
                                        "echo 0 > " + SLATE_MODE_PATH + "; cat " + SLATE_MODE_PATH);
                        if (recovery.success && outputEndsWithState(recovery.output, 0)) {
                            lastSlateMode = 0;
                        }
                    } else if (ok) {
                        lastSlateMode = target;
                    }
                    rootPowerAvailable = ok || (target == 1 && lastSlateMode == 0);

                    final boolean finalOk = ok;
                    final int finalState = ok ? target : lastSlateMode;
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (!finalOk && notifyOnFailure) {
                                Toast.makeText(MainActivity.this,
                                        target == 1
                                                ? "Modo ECO ROOT indisponível: carregamento mantido por segurança"
                                                : "Não foi possível confirmar a retomada do carregamento",
                                        Toast.LENGTH_LONG).show();
                            }
                            if (callback != null) callback.onComplete(finalOk, finalState);
                        }
                    });
                }
            });
        } catch (Exception e) {
            if (callback != null) callback.onComplete(false, lastSlateMode);
        }
    }

    private void requestRootScreenSleep() {
        try {
            rootPowerExecutor.execute(new Runnable() {
                @Override public void run() {
                    // KEYCODE_SLEEP (223) sleeps without toggling the screen back on.
                    runRootCommand("input keyevent 223");
                }
            });
        } catch (Exception ignored) { }
    }

    private void requestRootScreenWake() {
        try {
            rootPowerExecutor.execute(new Runnable() {
                @Override public void run() {
                    // KEYCODE_WAKEUP (224) wakes without toggling an already-awake display off.
                    runRootCommand("input keyevent 224");
                }
            });
        } catch (Exception ignored) { }
    }

    private RootCommandResult runRootCommand(String command) {
        synchronized (rootShellLock) {
            try {
                if (!ensureRootShell()) {
                    return new RootCommandResult(false, "root shell indisponível");
                }

                final int commandId = ++rootShellCommandId;
                final String marker = "__CENTRAL_LITE_RC_" + commandId + "__";
                StringBuilder output = new StringBuilder();

                rootShellWriter.write(command + " 2>&1\n");
                rootShellWriter.write("echo " + marker + "$?\n");
                rootShellWriter.flush();

                String line;
                while ((line = rootShellReader.readLine()) != null) {
                    if (line.startsWith(marker)) {
                        String code = line.substring(marker.length()).trim();
                        int exit = -1;
                        try { exit = Integer.parseInt(code); } catch (Exception ignored) { }
                        return new RootCommandResult(exit == 0, output.toString());
                    }
                    if (output.length() > 0) output.append('\n');
                    output.append(line);
                }

                closeRootShellLocked();
                return new RootCommandResult(false, output.toString());
            } catch (Exception e) {
                closeRootShellLocked();
                return new RootCommandResult(false, e.getClass().getSimpleName());
            }
        }
    }

    private boolean ensureRootShell() {
        synchronized (rootShellLock) {
            if (rootShellProcess != null && rootShellWriter != null && rootShellReader != null) {
                try {
                    rootShellProcess.exitValue();
                    // If exitValue() succeeds, the old shell has ended.
                    closeRootShellLocked();
                } catch (IllegalThreadStateException stillRunning) {
                    return true;
                } catch (Exception ignored) {
                    closeRootShellLocked();
                }
            }

            try {
                ProcessBuilder builder = new ProcessBuilder("su");
                builder.redirectErrorStream(true);
                rootShellProcess = builder.start();
                rootShellWriter = new BufferedWriter(
                        new OutputStreamWriter(rootShellProcess.getOutputStream()));
                rootShellReader = new BufferedReader(
                        new InputStreamReader(rootShellProcess.getInputStream()));
                return true;
            } catch (Exception e) {
                closeRootShellLocked();
                return false;
            }
        }
    }

    private void closeRootShell() {
        synchronized (rootShellLock) {
            closeRootShellLocked();
        }
    }

    private void closeRootShellLocked() {
        try {
            if (rootShellWriter != null) {
                rootShellWriter.write("exit\n");
                rootShellWriter.flush();
            }
        } catch (Exception ignored) { }

        try { if (rootShellWriter != null) rootShellWriter.close(); } catch (Exception ignored) { }
        try { if (rootShellReader != null) rootShellReader.close(); } catch (Exception ignored) { }
        try { if (rootShellProcess != null) rootShellProcess.destroy(); } catch (Exception ignored) { }

        rootShellWriter = null;
        rootShellReader = null;
        rootShellProcess = null;
    }

    private boolean outputEndsWithState(String output, int target) {
        if (output == null) return false;
        String trimmed = output.trim();
        if (trimmed.equals(String.valueOf(target))) return true;
        int newline = trimmed.lastIndexOf('\n');
        String last = newline >= 0 ? trimmed.substring(newline + 1).trim() : trimmed;
        return last.equals(String.valueOf(target));
    }

    private void initVoiceAssistant() {
        TextToSpeech.OnInitListener listener = new TextToSpeech.OnInitListener() {
            @Override public void onInit(int status) {
                if (status != TextToSpeech.SUCCESS || tts == null) return;
                int result = tts.setLanguage(new Locale("pt", "BR"));
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED;
                if (!ttsReady) {
                    try {
                        tts.setLanguage(Locale.getDefault());
                        ttsReady = true;
                    } catch (Exception ignored) { }
                }
                try {
                    // Calmer, less synthetic cadence for an automotive-assistant feel.
                    tts.setSpeechRate(0.86f);
                    tts.setPitch(0.92f);
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        tts.setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build());
                    }
                } catch (Exception ignored) { }
                if (ttsReady && greetingPending) {
                    greetingPending = false;
                    speakStartupGreeting();
                }
            }
        };

        // Prefer Google Text-to-Speech when installed; it is considerably more natural
        // than the old Samsung/Pico engine commonly found on Android 5.1.
        try {
            getPackageManager().getApplicationInfo("com.google.android.tts", 0);
            tts = new TextToSpeech(this, listener, "com.google.android.tts");
        } catch (Exception notInstalled) {
            tts = new TextToSpeech(this, listener);
        }
    }

    private void onSyncConnectedForIgnition() {
        syncLinkConnected = true;
        parkingShouldDisableCharging = false;
        ensureNavigationLocationReady();
        handler.removeCallbacks(syncDisconnectParkingRunnable);
        handler.removeCallbacks(noSyncParkingRunnable);
        if (dashboard != null) {
            dashboard.syncStatus = "SYNC conectado";
            dashboard.invalidate();
        }

        // Charging is restored BEFORE GPS/Wi-Fi/animations/greeting. On this rooted
        // SM-T280, batt_slate_mode=0 is the tested normal-charging state.
        setSlateModeAsync(false, true, new RootPowerCallback() {
            @Override public void onComplete(boolean success, int state) {
                continueAfterSyncChargingRestore(success);
            }
        });
    }

    private void continueAfterSyncChargingRestore(boolean chargingRestored) {
        if (dashboard != null) {
            dashboard.syncStatus = chargingRestored ? "Conectado" : "Conectado • verificar carga";
            dashboard.invalidate();
        }

        // Never block the driving UI if root is unavailable. We retry charging in the
        // background, but SYNC still wakes the dashboard normally.
        if (!chargingRestored) {
            handler.postDelayed(new Runnable() {
                @Override public void run() { setSlateModeAsync(false, false, null); }
            }, 1500);
            handler.postDelayed(new Runnable() {
                @Override public void run() { setSlateModeAsync(false, false, null); }
            }, 5000);
        }

        if (!driveSessionActive || parkingMode) {
            startDriveSessionAfterSyncConnected();
            return;
        }

        // A SYNC reconnection can arrive while the dashboard is already awake.
        if (localApMode()) startLocalAp();
        // If the app was already awake waiting for SYNC, the greeting is released here.
        if (greetingWaitingForSync) {
            greetingWaitingForSync = false;
            handler.postDelayed(new Runnable() {
                @Override public void run() { speakStartupGreeting(); }
            }, 900);
        }
    }

    private void speakStartupGreeting() {
        long now = SystemClock.uptimeMillis();
        if (lastGreetingAt != 0L && now - lastGreetingAt < 30000L) return;
        if (!ttsReady || tts == null) {
            greetingPending = true;
            return;
        }

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour >= 5 && hour < 12) greeting = "Bom dia";
        else if (hour >= 12 && hour < 18) greeting = "Boa tarde";
        else greeting = "Boa noite";

        String message = greeting + ". Bem-vindo. Coloque o cinto de segurança e verifique os faróis. Boa viagem.";
        lastGreetingAt = now;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "central_lite_startup");
            } else {
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null);
            }
        } catch (Exception ignored) { }
    }

    private void playShutdownChime() {
        try {
            if (shutdownPlayer != null) {
                try { shutdownPlayer.release(); } catch (Exception ignored) { }
                shutdownPlayer = null;
            }
            shutdownPlayer = MediaPlayer.create(this, R.raw.shutdown_chime);
            if (shutdownPlayer == null) return;
            try { shutdownPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC); } catch (Exception ignored) { }
            shutdownPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override public void onCompletion(MediaPlayer mp) {
                    try { mp.release(); } catch (Exception ignored) { }
                    if (shutdownPlayer == mp) shutdownPlayer = null;
                }
            });
            shutdownPlayer.start();
        } catch (Exception ignored) { }
    }

    private boolean isSyncAudioConnected() {
        try {
            return syncLinkConnected || (bluetoothAdapter != null &&
                    bluetoothAdapter.getProfileConnectionState(BluetoothProfile.A2DP)
                            == BluetoothProfile.STATE_CONNECTED);
        } catch (Exception ignored) {
            return syncLinkConnected;
        }
    }

    private void initializeAirPlayDefaults() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        // An APK signed by a new debug certificate can require reinstalling the
        // launcher. Restore the previously validated Fusion configuration on a
        // fresh install with iMirror already present, not an explicit OFF choice.
        if (!prefs.contains(AP_MODE) && receiverLaunchIntent(FREE_RECEIVER_PACKAGE) != null) {
            android.content.SharedPreferences.Editor edit = prefs.edit().putBoolean(AP_MODE, true);
            if (!prefs.contains(PREF_AIR_RECEIVER)) edit.putString(PREF_AIR_RECEIVER, FREE_RECEIVER_PACKAGE);
            edit.apply();
        }
    }

    private boolean localApMode() {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(AP_MODE, false);
    }

    private boolean directShouldRun() {
        return localApMode() && driveSessionActive && !parkingMode;
    }

    private boolean validDirectGroup(WifiP2pGroup group) {
        return group != null && group.isGroupOwner() && !TextUtils.isEmpty(group.getNetworkName()) &&
                group.getPassphrase() != null && group.getPassphrase().length() >= 8;
    }

    // Android 5.1 can inspect running services. New Android versions restrict
    // this API, so unknown is NOT treated as a failed receiver.
    private Boolean receiverServiceRunning(String pkg) {
        if (android.os.Build.VERSION.SDK_INT >= 26) return null;
        try {
            android.app.ActivityManager manager = (android.app.ActivityManager)
                    getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return null;
            List<android.app.ActivityManager.RunningServiceInfo> services = manager.getRunningServices(256);
            if (services == null || services.isEmpty()) return null;
            for (android.app.ActivityManager.RunningServiceInfo service : services) {
                if (service.service != null && pkg.equals(service.service.getPackageName()) &&
                        (!FREE_RECEIVER_PACKAGE.equals(pkg) ||
                                "dev.imirror.receiver.service.MirrorService".equals(service.service.getClassName()))) return true;
            }
            return false;
        } catch (Exception ignored) { return null; }
    }

    private boolean receiverRestartBusy() {
        return receiverStatus.startsWith("Reiniciando") ||
                receiverStatus.equals("Aguardando inicialização do receptor");
    }

    // Wi-Fi Direct group owner uses public Android APIs available since API 14.
    // The Android framework assigns the SSID and WPA passphrase.
    private void startLocalAp() {
        if (!localApMode() || !driveSessionActive || parkingMode || wifiManager == null ||
                apPending || apOwned || p2pStopping || apRetryScheduled || apRetryBlocked) return;
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)) {
            failLocalAp("Wi-Fi Direct indisponível"); return;
        }
        apPending = true;
        directGroupMisses = 0;
        receiverServiceMisses = 0;
        apStatus = "Preparando Wi-Fi Direct";
        receiverStatus = "Aguardando Wi-Fi Direct";
        p2pSsid = ""; p2pKey = "";
        final int generation = ++apGeneration;
        try {
            p2pManager = (WifiP2pManager) getSystemService(Context.WIFI_P2P_SERVICE);
            if (p2pManager == null) { failLocalAp("Serviço Wi-Fi Direct ausente"); return; }
            if (p2pChannel == null) {
                p2pChannel = p2pManager.initialize(this, getMainLooper(), () -> {
                    p2pChannel = null;
                    p2pStopping = false;
                    ++p2pRemoveTicket;
                    if (directShouldRun()) failLocalAp("Canal Wi-Fi Direct desconectado");
                });
            }
            if (p2pChannel == null) { failLocalAp("Canal Wi-Fi Direct indisponível"); return; }
            if (!wifiManager.isWifiEnabled()) wifiManager.setWifiEnabled(true);
            waitForDirectWifi(generation, 0);
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    if (directRequested(generation)) failLocalAp("Tempo limite Wi-Fi Direct");
                }
            }, 30000);
        } catch (Exception e) { failLocalAp("Erro Wi-Fi Direct: " + e.getClass().getSimpleName()); }
    }

    private boolean directRequested(int generation) {
        return generation == apGeneration && apPending && localApMode() && driveSessionActive && !parkingMode;
    }

    private void waitForDirectWifi(final int generation, final int attempt) {
        if (!directRequested(generation)) return;
        if (!wifiManager.isWifiEnabled()) {
            if (attempt >= 20) { failLocalAp("Wi-Fi não ativou"); return; }
            handler.postDelayed(new Runnable() {
                @Override public void run() { waitForDirectWifi(generation, attempt + 1); }
            }, 500);
            return;
        }
        try {
            p2pManager.requestGroupInfo(p2pChannel, new WifiP2pManager.GroupInfoListener() {
                @Override public void onGroupInfoAvailable(WifiP2pGroup group) {
                    if (!directRequested(generation)) return;
                    if (group != null) {
                        if (group.isGroupOwner()) {
                            // A launcher restart or interrupted ECO can leave the
                            // tablet's DIRECT group alive. Adopt it instead of
                            // rejecting it forever or generating a new password.
                            apOwned = true;
                            if (validDirectGroup(group)) markDirectReady(generation, group, true);
                            else readDirectGroup(generation, 0, true);
                        } else {
                            failLocalAp("Tablet conectado como cliente Wi-Fi Direct");
                        }
                        return;
                    }
                    // Avoid the ordinary saved-network reconnect while creating the group.
                    try { wifiManager.disconnect(); } catch (Exception ignored) { }
                    createDirectGroup(generation);
                }
            });
        } catch (Exception e) { failLocalAp("Consulta Wi-Fi Direct falhou"); }
    }

    private void createDirectGroup(final int generation) {
        if (!directRequested(generation)) return;
        apStatus = "Criando grupo Wi-Fi Direct";
        try {
            p2pManager.createGroup(p2pChannel, new WifiP2pManager.ActionListener() {
                @Override public void onSuccess() {
                    if (!directRequested(generation)) {
                        // Creation may complete after parking or user cancellation.
                        if (!apPending && !apOwned) removeDirectGroup();
                        return;
                    }
                    apOwned = true;
                    readDirectGroup(generation, 0, false);
                }
                @Override public void onFailure(int reason) {
                    if (directRequested(generation)) failLocalAp("Wi-Fi Direct recusado (" + reason + ")");
                }
            });
        } catch (Exception e) { failLocalAp("Criação do grupo falhou"); }
    }

    private void readDirectGroup(final int generation, final int attempt, final boolean adopted) {
        if (!directRequested(generation)) return;
        try {
            p2pManager.requestGroupInfo(p2pChannel, new WifiP2pManager.GroupInfoListener() {
                @Override public void onGroupInfoAvailable(WifiP2pGroup group) {
                    if (!directRequested(generation)) return;
                    if (validDirectGroup(group)) {
                        markDirectReady(generation, group, adopted);
                    } else if (attempt >= 24) {
                        failLocalAp("Grupo sem nome ou senha");
                    } else {
                        handler.postDelayed(new Runnable() {
                            @Override public void run() { readDirectGroup(generation, attempt + 1, adopted); }
                        }, 500);
                    }
                }
            });
        } catch (Exception e) { failLocalAp("Não foi possível ler o grupo"); }
    }

    private void markDirectReady(int generation, WifiP2pGroup group, boolean adopted) {
        if (!directRequested(generation) || !validDirectGroup(group)) return;
        p2pSsid = group.getNetworkName();
        p2pKey = group.getPassphrase();
        rememberDirectNetworkName();
        apOwned = true;
        apPending = false;
        apStatus = "Rede Wi-Fi Direct ativa";
        apRetryCount = 0;
        apRetryBlocked = false;
        directGroupMisses = 0;
        receiverServiceMisses = 0;
        final String pkg = selectedReceiverPackage();
        // Never restart the running receiver just because the launcher adopted
        // an existing group; doing so would interrupt working AirPlay audio/video.
        if (adopted && receiverLaunchIntent(pkg) != null &&
                (!Boolean.FALSE.equals(receiverServiceRunning(pkg)) || findReceiverController() != null)) {
            receiverLaunchedPackage = pkg;
            receiverStatus = receiverName(pkg) + " • rede preservada";
            lastReceiverRestartAt = SystemClock.elapsedRealtime();
        } else {
            receiverStatus = "Aguardando inicialização do receptor";
            Toast.makeText(this, "Rede pronta. Iniciando AirPlay.", Toast.LENGTH_SHORT).show();
            scheduleReceiverRestart(generation);
        }
        if (dashboard != null) dashboard.invalidate();
    }

    private void rememberDirectNetworkName() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String previous = prefs.getString("last_direct_network_name", "");
        if (!p2pSsid.equals(previous)) {
            prefs.edit().putString("last_direct_network_name", p2pSsid).apply();
            if (!previous.isEmpty()) Toast.makeText(this,
                    "O nome da rede DIRECT mudou. Verifique Wi-Fi e Atalhos no iPhone.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void finishDirectRemoval(int ticket) {
        if (ticket != p2pRemoveTicket || !p2pStopping) return;
        p2pStopping = false;
        if (!parkingMode && !localApMode()) restoreNormalWifi();
    }

    private void removeDirectGroup() {
        if (p2pManager == null || p2pChannel == null || p2pStopping) return;
        p2pStopping = true;
        final int ticket = ++p2pRemoveTicket;
        try {
            p2pManager.removeGroup(p2pChannel, new WifiP2pManager.ActionListener() {
                @Override public void onSuccess() { finishDirectRemoval(ticket); }
                @Override public void onFailure(int reason) { finishDirectRemoval(ticket); }
            });
            // Some old firmware never delivers a callback when Wi-Fi is turned
            // off for ECO. Release the software lock and re-query on next start.
            handler.postDelayed(() -> finishDirectRemoval(ticket), 8000L);
        } catch (Exception e) { finishDirectRemoval(ticket); }
    }

    // Called from the existing SYNC retry tick and after returning to the dashboard.
    // No client-count check: an idle network waiting for the iPhone is healthy.
    private void monitorDirectNetwork() {
        if (!directShouldRun() || !syncLinkConnected || wifiManager == null) return;
        if (apPending || apRetryScheduled || p2pStopping || directManualProbePending) return;
        if (apRetryBlocked) {
            if (SystemClock.elapsedRealtime() - lastDirectFailureAt < DIRECT_RETRY_COOLDOWN_MS) return;
            apRetryBlocked = false;
            apRetryCount = 0;
        }
        if (!apOwned) { startLocalAp(); return; }
        probeDirectNetwork(false);
    }

    private void probeDirectNetwork(final boolean manual) {
        if (!receiverNetworkReady(apGeneration)) {
            if (manual) monitorDirectNetwork();
            return;
        }
        final int generation = apGeneration;
        if (wifiManager == null || !wifiManager.isWifiEnabled() || p2pManager == null || p2pChannel == null) {
            failLocalAp("Rede DIRECT interrompida");
            return;
        }
        final int serial = ++directProbeSerial;
        if (manual) directManualProbePending = true;
        try {
            p2pManager.requestGroupInfo(p2pChannel, group -> {
                if (serial != directProbeSerial) return;
                if (manual) directManualProbePending = false;
                if (!receiverNetworkReady(generation)) return;
                if (!validDirectGroup(group)) {
                    if (manual || ++directGroupMisses >= 2) {
                        failLocalAp("Rede DIRECT interrompida • recuperando");
                    }
                    return;
                }
                directGroupMisses = 0;
                apStatus = "Rede Wi-Fi Direct ativa";
                boolean changed = !p2pSsid.equals(group.getNetworkName()) ||
                        !p2pKey.equals(group.getPassphrase());
                p2pSsid = group.getNetworkName();
                p2pKey = group.getPassphrase();
                if (changed) rememberDirectNetworkName();
                if (manual || changed) {
                    // Explicit retry or a genuinely different group: refresh
                    // only AirPlay, keeping the existing real SSID/password.
                    if (!receiverRestartBusy()) scheduleReceiverRestart(generation);
                    return;
                }
                // A repeated, positive report that the receiver service ended
                // after mirroring can be repaired without touching the network.
                // A paused track, no metadata, or no iPhone never triggers it.
                if (dashboardForeground && !manualMirrorForeground &&
                        !receiverRestartBusy() && hasMediaAccess() &&
                        FREE_RECEIVER_PACKAGE.equals(selectedReceiverPackage()) &&
                        receiverLaunchIntent(selectedReceiverPackage()) != null &&
                        findReceiverController() == null &&
                        SystemClock.elapsedRealtime()-lastReceiverRestartAt >= RECEIVER_RETRY_COOLDOWN_MS) {
                    Boolean running = receiverServiceRunning(selectedReceiverPackage());
                    if (Boolean.FALSE.equals(running)) {
                        if (++receiverServiceMisses >= 2) scheduleReceiverRestart(generation);
                    } else receiverServiceMisses = 0;
                }
            });
            if (manual) handler.postDelayed(() -> {
                if (generation == apGeneration && serial == directProbeSerial && directManualProbePending) {
                    directManualProbePending = false;
                    ++directProbeSerial;
                    Toast.makeText(this, "Consulta Wi-Fi Direct demorou. Tente reconectar novamente.", Toast.LENGTH_SHORT).show();
                }
            }, 5000L);
        } catch (Exception ignored) {
            // Never destroy a healthy network simply because a query failed.
            if (manual) {
                directManualProbePending = false;
                Toast.makeText(this, "Não foi possível consultar o Wi-Fi Direct. Tente novamente.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void requestSpotifyRecovery() {
        if (!localApMode()) getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(AP_MODE, true).apply();
        apRetryBlocked = false;
        apRetryCount = 0;
        if (!driveSessionActive || parkingMode || !syncLinkConnected) {
            Toast.makeText(this, "Spotify configurado. Aguardando a conexão com o SYNC.", Toast.LENGTH_LONG).show();
            if (!parkingMode) autoConnectSync(false);
            return;
        }
        if (apPending || p2pStopping || receiverRestartBusy() || directManualProbePending) {
            Toast.makeText(this, "Aguarde a conexão iniciar.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (apOwned) {
            // A deliberate action, not a periodic stream restart.
            new AlertDialog.Builder(this).setTitle("Reconectar Spotify")
                    .setMessage("Recuperar o Spotify? Se a rede DIRECT estiver ativa, apenas o receptor será reiniciado; se caiu, a rede será recuperada. Encerre o espelhamento antes.")
                    .setPositiveButton("RECONECTAR", (d, which) -> probeDirectNetwork(true))
                    .setNegativeButton("CANCELAR", null).show();
        } else {
            apRetryScheduled = false;
            startLocalAp();
            Toast.makeText(this, "Recuperando a rede Wi-Fi Direct.", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopLocalAp() {
        manualMirrorForeground = false;
        ++apGeneration;
        ++directProbeSerial;
        directManualProbePending = false;
        directGroupMisses = 0;
        receiverServiceMisses = 0;
        apPending = false;
        apRetryScheduled = false;
        if (apOwned) removeDirectGroup();
        apOwned = false;
        p2pSsid = ""; p2pKey = "";
        apStatus = "Rede desligada";
        receiverStatus = "Aguardando Wi-Fi Direct";
        stopSessionReceiver();
    }

    private void restoreNormalWifi() {
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (!parkingMode && !localApMode() && !p2pStopping) ensureSavedWifiConnection();
            }
        }, 2000);
    }

    private void failLocalAp(String reason) {
        stopLocalAp();
        lastDirectFailureAt = SystemClock.elapsedRealtime();
        apStatus = reason;
        // Keep the driver's chosen mode saved; a transient firmware error should
        // not silently disable AirPlay for future ignition cycles.
        if (localApMode() && driveSessionActive && !parkingMode) {
            if (apRetryCount < MAX_DIRECT_RETRIES) {
                apRetryCount++;
                apRetryScheduled = true;
                final int retryGeneration = apGeneration;
                apStatus = reason + " • nova tentativa " + apRetryCount + "/" + MAX_DIRECT_RETRIES;
                handler.postDelayed(new Runnable() {
                    @Override public void run() { retryDirectWhenReady(retryGeneration, 0); }
                }, 4000);
            } else {
                apRetryBlocked = true;
                apStatus = reason + " • nova tentativa automática em breve";
                Toast.makeText(this, apStatus, Toast.LENGTH_LONG).show();
            }
        }
        if (dashboard != null) dashboard.invalidate();
    }

    private void retryDirectWhenReady(final int generation, final int waitCount) {
        if (generation != apGeneration || !apRetryScheduled || !localApMode() ||
                parkingMode || !driveSessionActive) return;
        if (p2pStopping) {
            if (waitCount >= 20) {
                apRetryScheduled = false;
                apRetryBlocked = true;
                lastDirectFailureAt = SystemClock.elapsedRealtime();
                apStatus = "Wi-Fi Direct ocupado • nova tentativa automática";
                return;
            }
            handler.postDelayed(new Runnable() {
                @Override public void run() { retryDirectWhenReady(generation, waitCount + 1); }
            }, 500);
            return;
        }
        apRetryScheduled = false;
        startLocalAp();
    }

    private boolean receiverNetworkReady(int generation) {
        return generation == apGeneration && apOwned && !apPending && localApMode() &&
                driveSessionActive && !parkingMode;
    }

    private Intent receiverLaunchIntent(String pkg) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null) launch = getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
            return launch;
        } catch (Exception ignored) { return null; }
    }

    private String selectedReceiverPackage() {
        String saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_AIR_RECEIVER, "");
        // Never silently override an explicit choice.
        if (FREE_RECEIVER_PACKAGE.equals(saved) || AIR_RECEIVER_PACKAGE.equals(saved)) return saved;
        return receiverLaunchIntent(FREE_RECEIVER_PACKAGE) != null
                ? FREE_RECEIVER_PACKAGE : AIR_RECEIVER_PACKAGE;
    }

    private String receiverName(String pkg) {
        return FREE_RECEIVER_PACKAGE.equals(pkg) ? "iMirror (livre)" : "AirReceiverLite (teste)";
    }

    private boolean restartStillWanted(int generation, int ticket) {
        return receiverNetworkReady(generation) && ticket == receiverRestartTicket;
    }

    // Restart the chosen separate receiver only after a confirmed Wi-Fi Direct group.
    private void scheduleReceiverRestart(final int generation) {
        if (!receiverNetworkReady(generation)) return;
        receiverStatus = "Aguardando inicialização do receptor";
        receiverServiceMisses = 0;
        lastReceiverRestartAt = SystemClock.elapsedRealtime();
        final int ticket = ++receiverRestartTicket;
        final String pkg = selectedReceiverPackage();
        final String other = FREE_RECEIVER_PACKAGE.equals(pkg) ? AIR_RECEIVER_PACKAGE : FREE_RECEIVER_PACKAGE;
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (!restartStillWanted(generation, ticket)) return;
                final Intent launch = receiverLaunchIntent(pkg);
                if (launch == null) {
                    receiverStatus = receiverName(pkg) + " não instalado";
                    Toast.makeText(MainActivity.this, receiverStatus, Toast.LENGTH_LONG).show();
                    return;
                }
                final boolean otherInstalled = receiverLaunchIntent(other) != null;
                receiverStatus = "Reiniciando " + receiverName(pkg);
                try {
                    rootPowerExecutor.execute(new Runnable() {
                        @Override public void run() {
                            if (generation != apGeneration || ticket != receiverRestartTicket) return;
                            // Both receivers can claim the same discovery and streaming ports.
                            final boolean otherStopped = !otherInstalled ||
                                    runRootCommand("am force-stop " + other).success;
                            // Stop only installed, known native music players. No packages are disabled.
                            if (generation != apGeneration || ticket != receiverRestartTicket) return;
                            for (String localPlayer : LOCAL_MUSIC_PACKAGES) {
                                if (generation != apGeneration || ticket != receiverRestartTicket) return;
                                try {
                                    getPackageManager().getPackageInfo(localPlayer, 0);
                                    runRootCommand("am force-stop " + localPlayer);
                                } catch (PackageManager.NameNotFoundException ignored) { }
                            }
                            if (generation != apGeneration || ticket != receiverRestartTicket) return;
                            final boolean stopped = runRootCommand("am force-stop " + pkg).success;
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    if (!restartStillWanted(generation, ticket)) return;
                                    try {
                                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(launch);
                                        receiverLaunchedPackage = pkg;
                                        // The receiver is an independent app. Let it initialize before
                                        // returning to the dashboard. The setting allows reverting to its UI.
                                        if (getSharedPreferences(PREFS, MODE_PRIVATE)
                                                .getBoolean(PREF_RETURN_DASHBOARD, true)) {
                                            handler.postDelayed(new Runnable() {
                                                @Override public void run() {
                                                    if (!restartStillWanted(generation, ticket) || manualMirrorForeground) return;
                                                    if (!getSharedPreferences(PREFS, MODE_PRIVATE)
                                                            .getBoolean(PREF_RETURN_DASHBOARD, true)) return;
                                                    try {
                                                        Intent self = new Intent(MainActivity.this, MainActivity.class);
                                                        self.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                                                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                                        startActivity(self);
                                                    } catch (Exception ignored) { }
                                                }
                                            }, 6500);
                                        }
                                        receiverStatus = stopped && otherStopped
                                                ? receiverName(pkg) + " aberto • aguardando iPhone"
                                                : receiverName(pkg) + " aberto • verifique o outro receptor";
                                        if (!otherStopped) {
                                            Toast.makeText(MainActivity.this, "Feche o outro receptor AirPlay para evitar conflitos.", Toast.LENGTH_LONG).show();
                                        }
                                    } catch (Exception e) {
                                        receiverStatus = "Abra " + receiverName(pkg) + " manualmente";
                                        Toast.makeText(MainActivity.this, receiverStatus, Toast.LENGTH_LONG).show();
                                    }
                                    if (dashboard != null) dashboard.invalidate();
                                }
                            }, 800);
                        }
                    });
                } catch (Exception e) {
                    receiverStatus = "Abra " + receiverName(pkg) + " manualmente";
                }
            }
        }, 2500);
    }

    // Stop only a receiver launched by Central Fusion when the network ends.
    private void stopSessionReceiver() {
        ++receiverRestartTicket;
        final String pkg = receiverLaunchedPackage;
        receiverLaunchedPackage = null;
        if (!FREE_RECEIVER_PACKAGE.equals(pkg) && !AIR_RECEIVER_PACKAGE.equals(pkg)) return;
        try {
            rootPowerExecutor.execute(new Runnable() {
                @Override public void run() { runRootCommand("am force-stop " + pkg); }
            });
        } catch (Exception ignored) { }
    }

    private void openSelectedReceiver() {
        String pkg = selectedReceiverPackage();
        try {
            Intent launch = receiverLaunchIntent(pkg);
            if (launch != null) {
                startActivity(launch);
                if (receiverNetworkReady(apGeneration)) receiverLaunchedPackage = pkg;
                return;
            }
        } catch (Exception ignored) { }
        Toast.makeText(this, "Instale " + receiverName(pkg) + " primeiro.", Toast.LENGTH_LONG).show();
    }

    /**
     * The iPhone must initiate AirPlay screen mirroring. Keep the already running
     * receiver in the foreground so its video Surface is available. Never restart
     * it or disconnect the current music/network just to enter this mode.
     */
    private void openMirrorReceiver() {
        if (parkingMode) return;
        if (!localApMode()) {
            Toast.makeText(this, "Ative o AirPlay para espelhar o iPhone.", Toast.LENGTH_SHORT).show();
            showSpotifyIPhoneSyncDialog();
            return;
        }
        if (!receiverNetworkReady(apGeneration)) {
            requestSpotifyRecovery();
            Toast.makeText(this, "Aguarde a rede DIRECT para espelhar.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (receiverRestartBusy()) {
            Toast.makeText(this, "Aguarde o receptor iniciar e tente novamente.", Toast.LENGTH_SHORT).show();
            return;
        }
        String pkg = selectedReceiverPackage();
        if (!FREE_RECEIVER_PACKAGE.equals(pkg)) {
            Toast.makeText(this, "Selecione o iMirror para espelhamento.", Toast.LENGTH_LONG).show();
            showReceiverChoice();
            return;
        }
        try {
            Intent launch = receiverLaunchIntent(pkg);
            if (launch == null) {
                Toast.makeText(this, "Instale o receptor iMirror validado.", Toast.LENGTH_LONG).show();
                return;
            }
            // Reapply the saved manual setting for the receiver's separate window.
            if (brightnessChosen) applyDeviceBrightness();
            manualMirrorForeground = true;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
            if (receiverNetworkReady(apGeneration)) receiverLaunchedPackage = pkg;
            Toast.makeText(this,
                    "No iPhone: Central de Controle > Espelhamento de Tela. Para voltar, use Home.",
                    Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {
            manualMirrorForeground = false;
            Toast.makeText(this, "Não foi possível abrir o iMirror.", Toast.LENGTH_LONG).show();
        }
    }

    private void showReceiverChoice() {
        final String[] packages = {FREE_RECEIVER_PACKAGE, AIR_RECEIVER_PACKAGE};
        String[] options = new String[packages.length];
        for (int i = 0; i < packages.length; i++) {
            String pkg = packages[i];
            options[i] = receiverName(pkg) + (receiverLaunchIntent(pkg) != null ? " • instalado" : " • não instalado");
        }
        final int selected = FREE_RECEIVER_PACKAGE.equals(selectedReceiverPackage()) ? 0 : 1;
        new AlertDialog.Builder(this).setTitle("Receptor AirPlay")
                .setSingleChoiceItems(options, selected, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        String pkg = packages[which];
                        if (receiverLaunchIntent(pkg) == null) {
                            Toast.makeText(MainActivity.this, "Instale o receptor antes de selecioná-lo.", Toast.LENGTH_LONG).show();
                            ((AlertDialog) d).getListView().setItemChecked(
                                    FREE_RECEIVER_PACKAGE.equals(selectedReceiverPackage()) ? 0 : 1, true);
                            return;
                        }
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_AIR_RECEIVER, pkg).apply();
                        receiverStatus = receiverName(pkg) + " selecionado";
                        d.dismiss();
                        if (receiverNetworkReady(apGeneration)) scheduleReceiverRestart(apGeneration);
                        else Toast.makeText(MainActivity.this, "O receptor iniciará com o Wi-Fi Direct.", Toast.LENGTH_SHORT).show();
                        if (dashboard != null) dashboard.invalidate();
                    }
                })
                .setPositiveButton("ABRIR ATUAL", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) { openSelectedReceiver(); }
                })
                .setNegativeButton("VOLTAR", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) { showSpotifyIPhoneSyncDialog(); }
                }).show();
    }

    // In AirPlay mode commands go only to the selected receiver session, never to a generic player.
    private LinearLayout makePlaybackControls() {
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        String[] labels = {"◀◀", "▶", "❚❚", "▶▶"};
        String[] descriptions = {"Anterior", "Reproduzir", "Pausar", "Próxima"};
        int[] keys = {KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_NEXT};
        for (int i = 0; i < keys.length; i++) {
            final int key = keys[i];
            TextView button = makeMediaControl(labels[i]);
            button.setTextSize(16);
            button.setContentDescription(descriptions[i]);
            button.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dispatchMediaKey(key); }
            });
            controls.addView(button);
        }
        return controls;
    }

    private void showSpotifyIPhoneSyncDialog() {
        final boolean enabled = localApMode();
        LinearLayout controls = makePlaybackControls();
        controls.setPadding(dp(8), dp(4), dp(8), dp(4));
        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        options.addView(controls);
        CheckBox returnPanel = new CheckBox(this);
        returnPanel.setText("Voltar ao painel após iniciar o receptor");
        returnPanel.setChecked(getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(PREF_RETURN_DASHBOARD, true));
        returnPanel.setOnCheckedChangeListener((button, checked) ->
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_RETURN_DASHBOARD, checked).apply());
        options.addView(returnPanel);
        new AlertDialog.Builder(this).setTitle("Spotify • AirPlay")
            .setMessage("Rede: " + (p2pSsid.isEmpty() ? "Aguardando grupo DIRECT-" : p2pSsid) +
                "\nSenha: " + (p2pKey.isEmpty() ? "Aguardando grupo" : p2pKey) + "\nEstado: " + apStatus + "\nAirPlay: " + receiverStatus +
                "\n\nAtive com SYNC conectado. Aguarde e abra novamente esta janela para ver o nome e a senha reais. " +
                "No iPhone, entre em Ajustes > Wi-Fi e conecte à rede indicada. Abra o receptor AirPlay no tablet. " +
                "Receptor: " + receiverName(selectedReceiverPackage()) + ". O grupo desliga no estacionamento. " +
                "Se a rede mudar, atualize o Wi-Fi na automação do iPhone.")
            .setView(options)
            .setPositiveButton(enabled ? "DESATIVAR" : "ATIVAR AIRPLAY", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int which) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(AP_MODE, !enabled).apply();
                    apRetryCount = 0;
                    apRetryBlocked = false;
                    if (enabled) { stopLocalAp(); restoreNormalWifi(); }
                    else {
                        startLocalAp();
                        if (!driveSessionActive || parkingMode) Toast.makeText(MainActivity.this, "Aguardando SYNC", Toast.LENGTH_LONG).show();
                    }
                    if (dashboard != null) dashboard.invalidate();
                }
            })
            .setNeutralButton("RECEPTOR", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int which) { showReceiverChoice(); }
            }).setNegativeButton("FECHAR", null).show();
    }

    private void launchPackage(String pkg, String fallbackUri) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null) {
            startActivity(launch);
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUri)));
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg)));
            } catch (Exception ignored) { }
        }
    }

    private GradientDrawable roundedColor(int color, float radius, int border) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        if (border != 0) bg.setStroke(Math.max(1, dp(1)), border);
        return bg;
    }

    private TextView playerText(String value, int color, String family, int maxLines) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(color);
        view.setTypeface(family.contains("medium") ? fusionBold : fusionRegular);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        view.setIncludeFontPadding(false);
        view.setMaxLines(maxLines);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private void setupMiniMap() {
        mapCard = new FrameLayout(this);
        mapCard.setBackground(roundedColor(0xff111518, dp(13), 0xff262b2f));
        mapCard.setClipToOutline(true);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        mapCard.addView(column, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout mapArea = new FrameLayout(this);
        mapArea.setBackgroundColor(0xff11181c);
        column.addView(mapArea, new LinearLayout.LayoutParams(-1, 0, 1f));
        try {
            Configuration.getInstance().load(getApplicationContext(),
                    getSharedPreferences("central_map_config", MODE_PRIVATE));
            Configuration.getInstance().setUserAgentValue("CentralFusion/1.13 (Android; GPS preview)");
            File base = new File(getFilesDir(), "osmdroid");
            File tiles = new File(base, "tiles");
            tiles.mkdirs();
            Configuration.getInstance().setOsmdroidBasePath(base);
            Configuration.getInstance().setOsmdroidTileCache(tiles);
            Configuration.getInstance().setTileFileSystemCacheMaxBytes(96L * 1024L * 1024L);
            Configuration.getInstance().setTileFileSystemCacheTrimBytes(64L * 1024L * 1024L);
            miniMap = new MapView(this);
            miniMap.setTileSource(TileSourceFactory.MAPNIK);
            miniMap.setMultiTouchControls(true);
            miniMap.getController().setZoom(4.0);
            miniMap.getController().setCenter(new GeoPoint(-14.24, -51.93)); // overview, not a claimed position
            boolean useNetwork = !localApMode();
            miniMap.setUseDataConnection(useNetwork);
            mapOnlineAllowed = useNetwork;
            miniMap.getOverlayManager().getTilesOverlay().setLoadingBackgroundColor(0xff12191d);
            miniMap.getOverlayManager().getTilesOverlay().setLoadingLineColor(0xff202a31);
            // Darken actual map tiles (not a fabricated map); attribution stays legible.
            miniMap.getOverlayManager().getTilesOverlay().setColorFilter(new ColorMatrixColorFilter(new float[]{
                    -.72f,0,0,0,196, 0,-.68f,0,0,198, 0,0,-.63f,0,202, 0,0,0,1,0}));
            mapArea.addView(miniMap, new FrameLayout.LayoutParams(-1, -1));
        } catch (Exception ignored) {
            if (miniMap != null) { try { miniMap.onDetach(); } catch (Exception ignoredDetach) { } }
            miniMap = null;
            TextView unavailable = playerText("Mapa indisponível", PLAYER_MUTED, "sans-serif", 2);
            unavailable.setGravity(Gravity.CENTER);
            unavailable.setTextSize(15);
            mapArea.addView(unavailable, new FrameLayout.LayoutParams(-1, -1));
        }
        mapStatus = playerText("Mapa · aguardando GPS", PLAYER_TEXT, "sans-serif", 1);
        mapStatus.setTextSize(11);
        mapStatus.setPadding(dp(7),dp(4),dp(7),dp(4));
        mapStatus.setBackground(roundedColor(0xe6101519, dp(6), 0));
        FrameLayout.LayoutParams statusLp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT);
        statusLp.leftMargin = dp(5); statusLp.topMargin = dp(5); statusLp.rightMargin = dp(5);
        mapArea.addView(mapStatus,statusLp);
        // Attribution required for OSM, even when showing cached tiles.
        if (miniMap != null) {
            TextView attribution = playerText("© OpenStreetMap contributors", 0xffe4e9ed, "sans-serif", 1);
            attribution.setTextSize(9);
            attribution.setPadding(dp(4),dp(2),dp(4),dp(2));
            attribution.setBackgroundColor(0xd9101519);
            FrameLayout.LayoutParams attrLp = new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.RIGHT);
            mapArea.addView(attribution,attrLp);
            attribution.setOnClickListener(v -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright"))); }
                catch (Exception ignored) { }
            });
        }
        // The larger map actions remain exclusively for destination and mirroring.
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        MapActionView destination = new MapActionView(this, false);
        destination.setContentDescription("Buscar destino no Waze");
        destination.setOnClickListener(v -> launchNavigator());
        destination.setFocusable(true);
        actions.addView(destination, new LinearLayout.LayoutParams(0, -1, 1f));
        View separator = new View(this);
        separator.setBackgroundColor(0xff272f35);
        actions.addView(separator, new LinearLayout.LayoutParams(dp(1), -1));
        MapActionView mirror = new MapActionView(this, true);
        mirror.setContentDescription("Espelhar iPhone via AirPlay");
        mirror.setOnClickListener(v -> openMirrorReceiver());
        mirror.setFocusable(true);
        actions.addView(mirror, new LinearLayout.LayoutParams(0, -1, 1f));
        column.addView(actions,new LinearLayout.LayoutParams(-1,dp(44)));
        root.addView(mapCard,new FrameLayout.LayoutParams(1,1));
    }

    private int clampBrightness(int percent) {
        return Math.max(MIN_BRIGHTNESS, Math.min(MAX_BRIGHTNESS, percent));
    }

    private int readSystemBrightnessPercent() {
        try {
            int level = Settings.System.getInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, 128);
            return clampBrightness(Math.round(level * 100f / 255f));
        } catch (Exception ignored) {
            return 50;
        }
    }

    private void loadBrightnessPreference() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        brightnessChosen = prefs.contains(PREF_SCREEN_BRIGHTNESS);
        brightnessPercent = brightnessChosen
                ? clampBrightness(prefs.getInt(PREF_SCREEN_BRIGHTNESS, 50))
                : readSystemBrightnessPercent();
    }

    private void applyDashboardBrightness() {
        if (parkingMode) return; // Never replace the ECO dim/sleep override.
        try {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = brightnessChosen
                    ? brightnessPercent / 100f
                    : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            getWindow().setAttributes(lp);
        } catch (Exception ignored) { }
    }

    /**
     * Android 5.1 grants WRITE_SETTINGS at install time. On Android 6+ it
     * requires special access. Use a local window override even if denied;
     * the global adjustment is necessary for iMirror/Waze in the foreground.
     */
    private boolean applyDeviceBrightness() {
        if (parkingMode) return false;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 23 &&
                    !Settings.System.canWrite(this)) return false;
            int level = Math.round(brightnessPercent * 255f / 100f);
            boolean modeSet = Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
            boolean levelSet = Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, level);
            return modeSet && levelSet;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void commitBrightnessSelection() {
        if (!brightnessChosen) return;
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt(PREF_SCREEN_BRIGHTNESS, brightnessPercent).apply();
        if (parkingMode) return;
        boolean global = applyDeviceBrightness();
        if (!global) {
            Toast.makeText(this, "Brilho ajustado apenas na Central. Verifique a permissão de alterar configurações do sistema.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void setupBrightnessSlider() {
        brightnessSlider = new BrightnessSeekBar(this);
        brightnessSlider.setMax(MAX_BRIGHTNESS - MIN_BRIGHTNESS);
        brightnessSlider.setKeyProgressIncrement(5);
        brightnessSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar bar) {
                brightnessDragging = true;
                brightnessGestureChanged = false;
            }
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser || parkingMode) return;
                brightnessPercent = clampBrightness(MIN_BRIGHTNESS + progress);
                brightnessChosen = true;
                applyDashboardBrightness(); // Immediate preview during the gesture.
                refreshBrightnessControl();
                if (brightnessDragging) brightnessGestureChanged = true;
                else commitBrightnessSelection(); // Keyboard/accessibility adjustments.
            }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                boolean changed = brightnessGestureChanged;
                brightnessDragging = false;
                brightnessGestureChanged = false;
                if (changed) commitBrightnessSelection();
                refreshBrightnessControl();
            }
        });
        refreshBrightnessControl();
        root.addView(brightnessSlider,new FrameLayout.LayoutParams(1,1));
    }

    private void refreshBrightnessControl() {
        if (brightnessSlider == null) return;
        brightnessSlider.setProgress(brightnessPercent - MIN_BRIGHTNESS);
        brightnessSlider.setContentDescription("Brilho da tela: " + brightnessPercent + " por cento");
        brightnessSlider.setEnabled(!parkingMode);
        brightnessSlider.setAlpha(parkingMode ? .45f : 1f);
        brightnessSlider.invalidate();
    }

    /**
     * Native Android SeekBar retains touch, keyboard and accessibility behavior.
     * Draw a high-contrast, wide track and large thumb in the Fusion palette.
     * The complete control, including the label, is a touch target.
     */
    private class BrightnessSeekBar extends SeekBar {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        BrightnessSeekBar(Context context) {
            super(context);
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            setPadding(dp(15), 0, dp(15), 0);
            setBackground(null);
            setThumb(null);
            setFocusable(true);
            setContentDescription("Brilho da tela");
        }

        @Override protected synchronized void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight();
            float x0=getPaddingLeft(), x1=w-getPaddingRight();
            if(x1<=x0||h<=0)return;
            p.setStyle(Paint.Style.FILL);
            p.setShader(null);
            if (isFocused() || isPressed()) {
                p.setColor(0xff15232a);
                c.drawRoundRect(new RectF(0,0,w,h),dp(9),dp(9),p);
            }
            float labelY=h*.27f, sunY=h*.21f;
            float labelSize=Math.min(dp(14),h*.24f);
            float sunR=Math.min(dp(5),h*.085f);
            float sunX=x0+sunR;
            p.setColor(PLAYER_BLUE);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f,dp(1)));
            c.drawCircle(sunX,sunY,sunR*.64f,p);
            for(int i=0;i<8;i++){
                double angle=i*Math.PI/4;
                float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);
                c.drawLine(sunX+dx*sunR,sunY+dy*sunR,
                        sunX+dx*sunR*1.45f,sunY+dy*sunR*1.45f,p);
            }
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(fusionRegular);
            p.setTextSize(labelSize);
            p.setTextAlign(Paint.Align.LEFT);
            p.setColor(PLAYER_MUTED);
            c.drawText("Brilho",sunX+sunR*2.2f,labelY,p);
            p.setTypeface(fusionBold);
            p.setTextAlign(Paint.Align.RIGHT);
            p.setColor(PLAYER_TEXT);
            c.drawText((getProgress()+MIN_BRIGHTNESS)+"%",x1,labelY,p);
            float cy=h*.65f;
            float trackHalf=Math.min(dp(5),h*.095f);
            float thumbR=Math.min(dp(12),h*.22f);
            float fraction=getMax()==0?0f:getProgress()/(float)getMax();
            float x=x0+(x1-x0)*fraction;
            RectF track=new RectF(x0,cy-trackHalf,x1,cy+trackHalf);
            p.setColor(0xff28343c);
            c.drawRoundRect(track,trackHalf,trackHalf,p);
            if(x>x0){
                int save=c.save();
                c.clipRect(x0,cy-trackHalf,x,cy+trackHalf);
                p.setShader(new LinearGradient(x0,cy,x1,cy,0xff2184b4,0xff8adcf6,Shader.TileMode.CLAMP));
                c.drawRoundRect(track,trackHalf,trackHalf,p);
                p.setShader(null);
                c.restoreToCount(save);
            }
            p.setColor(0xff0b1c24);
            c.drawCircle(x,cy,thumbR+dp(2),p);
            p.setColor(0xffe1f5ff);
            c.drawCircle(x,cy,thumbR,p);
            p.setColor(0xff9bd7ef);
            c.drawCircle(x,cy,thumbR*.48f,p);
        }
    }

    private void resumeMiniMap() {
        if (miniMap == null || mapResumed) return;
        try { miniMap.onResume(); mapResumed = true; } catch (Exception ignored) { }
    }

    private void pauseMiniMap() {
        if (miniMap == null || !mapResumed) return;
        try { miniMap.onPause(); } catch (Exception ignored) { }
        mapResumed = false;
    }

    private class MapActionView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final boolean mirror;
        MapActionView(Context context, boolean mirror) {
            super(context);
            this.mirror = mirror;
            setClickable(true);
        }
        @Override protected void drawableStateChanged(){ super.drawableStateChanged(); invalidate(); }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(),h=getHeight(); if(w<=0||h<=0)return;
            p.setStyle(Paint.Style.FILL);
            p.setColor(isPressed() || isFocused()?0xff20292e:0xff101417);
            c.drawRect(0,0,w,h,p);
            float pad=Math.min(h*.18f,w*.06f), icon=Math.min(h*.31f,w*.13f);
            float cx=pad+icon, cy=h*.5f;
            p.setColor(0xff172d36);
            c.drawRoundRect(new RectF(cx-icon,cy-icon,cx+icon,cy+icon),h*.13f,h*.13f,p);
            p.setColor(PLAYER_BLUE); p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.5f,h*.035f));
            if (mirror) {
                // Two offset screens depict screen mirroring rather than audio output.
                float a=icon*.70f, b=icon*.48f;
                c.drawRoundRect(new RectF(cx-a,cy-b,cx+a*.45f,cy+b*.65f),h*.045f,h*.045f,p);
                c.drawRoundRect(new RectF(cx-a*.43f,cy-b*.64f,cx+a,cy+b),h*.045f,h*.045f,p);
            } else {
                c.drawCircle(cx-h*.035f,cy-h*.045f,h*.115f,p);
                c.drawLine(cx+h*.055f,cy+h*.05f,cx+h*.17f,cy+h*.16f,p);
            }
            p.setStyle(Paint.Style.FILL);
            float tx=cx+icon+pad*.75f, available=Math.max(1f,w-tx-pad-h*.18f);
            String title = mirror ? "Espelhar iPhone" : "Buscar destino";
            String subtitle = mirror ? "AirPlay" : "Waze";
            p.setTypeface(fusionBold); p.setTextSize(h*.32f); p.setColor(PLAYER_TEXT);
            // Compact labels accommodate smaller display widths.
            if (p.measureText(title)>available) {
                title=mirror?"Espelhar":"Destino";
                subtitle=mirror?"iPhone":"Waze";
            }
            if(p.measureText(title)>available) p.setTextSize(p.getTextSize()*available/p.measureText(title));
            c.drawText(title,tx,h*.46f,p);
            p.setTypeface(fusionRegular); p.setTextSize(h*.23f); p.setColor(PLAYER_MUTED);
            if(p.measureText(subtitle)>available) p.setTextSize(p.getTextSize()*available/p.measureText(subtitle));
            c.drawText(subtitle,tx,h*.76f,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(1.5f,h*.035f)); p.setColor(PLAYER_BLUE);
            Path arrow=new Path(); arrow.moveTo(w-pad-h*.12f,h*.34f); arrow.lineTo(w-pad,h*.50f);
            arrow.lineTo(w-pad-h*.12f,h*.66f); c.drawPath(arrow,p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    private void updateMiniMap(Location location) {
        if (location == null || miniMap == null) return;
        try {
            GeoPoint point = new GeoPoint(location.getLatitude(), location.getLongitude());
            if (mapMarker == null) {
                mapMarker = new Marker(miniMap);
                mapMarker.setTitle("Posição GPS");
                mapMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
                miniMap.getOverlays().add(mapMarker);
            }
            mapMarker.setPosition(point);
            miniMap.getController().setCenter(point);
            if (!mapCentered) {
                miniMap.getController().setZoom(16.5);
                mapCentered = true;
            }
            miniMap.invalidate();
        } catch (Exception ignored) { }
    }

    private void refreshMiniMap() {
        if (miniMap == null) {
            if (mapStatus != null) mapStatus.setText("Mapa indisponível");
            return;
        }
        // Wi-Fi Direct isn't our internet link; never make repeated tile requests on it.
        boolean online = !localApMode() && !apOwned && !apPending;
        if (mapOnlineAllowed == null || online != mapOnlineAllowed) {
            miniMap.setUseDataConnection(online);
            mapOnlineAllowed = online;
            miniMap.invalidate();
        }
        boolean recent = lastGpsFixAt > 0 && SystemClock.elapsedRealtime()-lastGpsFixAt < 15000L;
        if (mapMarker != null) mapMarker.setEnabled(recent);
        if (mapStatus != null) mapStatus.setText(online
                ? (recent ? "Mapa · GPS ativo" : "Mapa · aguardando GPS")
                : (recent ? "GPS ativo · mapa em cache" : "Somente cache · aguardando GPS"));
    }

    private void setupMusicPanel() {
        musicCard = new FrameLayout(this);
        musicCard.setClipChildren(false);
        musicCard.setClipToPadding(false);
        musicCard.setBackgroundColor(Color.TRANSPARENT);

        musicArtwork = new ImageView(this);
        musicArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        musicArtwork.setBackground(roundedColor(0xff14181d, dp(13), 0xff262b30));
        musicArtwork.setClipToOutline(true);
        musicArtwork.setElevation(dp(8));
        musicArtwork.setImageDrawable(new AlbumPlaceholder());
        musicArtwork.setContentDescription("Capa da música. Toque para abrir o receptor AirPlay.");
        musicArtwork.setOnClickListener(v -> openSelectedReceiver());
        musicArtwork.setFocusable(true);
        musicCard.addView(musicArtwork, new FrameLayout.LayoutParams(1, 1));

        musicEyebrow = playerText("Spotify  ·  AirPlay", PLAYER_TEXT, "sans-serif-medium", 1);
        musicEyebrow.setLetterSpacing(0f);
        musicEyebrow.setOnClickListener(v -> showSpotifyIPhoneSyncDialog());
        musicEyebrow.setContentDescription("Configurações Spotify e AirPlay");
        musicCard.addView(musicEyebrow, new FrameLayout.LayoutParams(1, 1));

        musicTitleView = playerText("Aguardando reprodução", PLAYER_TEXT, "sans-serif-medium", 2);
        musicTitleView.setLineSpacing(0, 1.04f);
        musicTitleView.setGravity(Gravity.CENTER);
        musicCard.addView(musicTitleView, new FrameLayout.LayoutParams(1, 1));

        musicSourceView = playerText("iPhone via AirPlay", PLAYER_MUTED, "sans-serif", 2);
        musicSourceView.setGravity(Gravity.CENTER);
        musicCard.addView(musicSourceView, new FrameLayout.LayoutParams(1, 1));

        musicProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        musicProgress.setMax(1000);
        // A slim flat track with a rounded blue fill, independent of the legacy Android theme.
        Drawable track = roundedColor(0xff303b48, dp(4), 0);
        Drawable fill = new ClipDrawable(roundedColor(PLAYER_BLUE, dp(4), 0), Gravity.LEFT, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{track, fill});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        musicProgress.setProgressDrawable(layers);
        musicProgress.setVisibility(View.INVISIBLE);
        musicProgress.setContentDescription("Progresso da música");
        musicCard.addView(musicProgress, new FrameLayout.LayoutParams(1, 1));

        musicTime = playerText("", PLAYER_MUTED, "sans-serif-medium", 1);
        musicDuration = playerText("", PLAYER_MUTED, "sans-serif-medium", 1);
        musicDuration.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        musicTime.setVisibility(View.INVISIBLE);
        musicDuration.setVisibility(View.INVISIBLE);
        musicCard.addView(musicTime, new FrameLayout.LayoutParams(1, 1));
        musicCard.addView(musicDuration, new FrameLayout.LayoutParams(1, 1));

        final int[] keys = {KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_NEXT};
        final String[] descriptions = {"Música anterior", "Reproduzir ou pausar", "Próxima música"};
        playerControls = new TransportButton[keys.length];
        for (int i = 0; i < keys.length; i++) {
            final int key = keys[i];
            TransportButton view = new TransportButton(key);
            view.setContentDescription(descriptions[i]);
            view.setOnClickListener(v -> {
                if (key == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                    // Use explicit transport commands for the validated receiver, never generic autoplay.
                    MediaController current = findReceiverController();
                    PlaybackState currentState = null;
                    try { if (current != null) currentState = current.getPlaybackState(); } catch (Exception ignored) { }
                    boolean playing = currentState != null
                            ? currentState.getState() == PlaybackState.STATE_PLAYING
                            : playerState == PlaybackState.STATE_PLAYING;
                    if (localApMode()) dispatchMediaKey(playing ? KeyEvent.KEYCODE_MEDIA_PAUSE : KeyEvent.KEYCODE_MEDIA_PLAY);
                    else dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                } else dispatchMediaKey(key);
                handler.postDelayed(() -> { if (dashboardForeground && !parkingMode) refreshPanels(); }, 300);
            });
            view.setFocusable(true);
            playerControls[i] = view;
            musicCard.addView(view, new FrameLayout.LayoutParams(1, 1));
        }

        musicAccess = playerText("Abrir receptor", PLAYER_BLUE, "sans-serif-medium", 1);
        musicAccess.setOnClickListener(v -> {
            if (!localApMode() || !apOwned || apRetryBlocked) requestSpotifyRecovery();
            else if (!hasMediaAccess()) openMediaAccessSettings();
            else requestSpotifyRecovery();
        });
        musicAccess.setGravity(Gravity.CENTER);
        musicAccess.setFocusable(true);
        musicCard.addView(musicAccess, new FrameLayout.LayoutParams(1, 1));

        playerMenu = playerText("⋮", PLAYER_TEXT, "sans-serif-medium", 1);
        playerMenu.setGravity(Gravity.CENTER);
        playerMenu.setContentDescription("Menu da Central Fusion");
        playerMenu.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3377c7ff),
                roundedColor(0xff101113, dp(9), 0xff27292c), null));
        playerMenu.setOnClickListener(v -> showPlayerMenu());
        playerMenu.setFocusable(true);
        musicCard.addView(playerMenu, new FrameLayout.LayoutParams(1, 1));

        root.addView(musicCard, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showPlayerMenu() {
        String[] options = {"Spotify / AirPlay", "Abrir receptor AirPlay", "Acesso à mídia",
                "Reconectar SYNC", "Redes Wi-Fi", "Bluetooth", "Comando de voz",
                "Aplicativos", "Configurações do tablet", "Reconectar Spotify"};
        new AlertDialog.Builder(this).setTitle("Central Fusion")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: showSpotifyIPhoneSyncDialog(); break;
                        case 1: openSelectedReceiver(); break;
                        case 2: openMediaAccessSettings(); break;
                        case 3: autoConnectSync(true); break;
                        case 4: openWifiNetworks(); break;
                        case 5: startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); break;
                        case 6: startVoiceCommand(); break;
                        case 7: startActivity(new Intent(MainActivity.this, AppsActivity.class)); break;
                        case 8: startActivity(new Intent(Settings.ACTION_SETTINGS)); break;
                        case 9: requestSpotifyRecovery(); break;
                    }
                })
                .setNegativeButton("Fechar", null).show();
    }

    /** Original, resolution-independent placeholder; never shows fabricated album art. */
    private static final class AlbumPlaceholder extends Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void draw(Canvas c) {
            Rect bounds = getBounds();
            float w = bounds.width(), h = bounds.height(), cx = bounds.exactCenterX(), cy = bounds.exactCenterY();
            p.setShader(new LinearGradient(bounds.left, bounds.top, bounds.right, bounds.bottom,
                    0xff21262c, 0xff0d1014, Shader.TileMode.CLAMP));
            c.drawRect(bounds, p);
            p.setShader(null);
            float size = Math.min(w, h);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(size * .004f);
            p.setColor(0xff30465a);
            c.drawCircle(cx, cy, size * .29f, p);
            c.drawCircle(cx, cy, size * .36f, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xff77c7ff);
            // Simple musical note on a subdued gradient.
            c.drawRoundRect(new RectF(cx + size*.012f, cy-size*.15f, cx+size*.031f, cy+size*.09f),
                    size*.008f, size*.008f, p);
            c.drawOval(new RectF(cx-size*.09f, cy+size*.065f, cx+size*.031f, cy+size*.145f), p);
            Path flag = new Path();
            flag.moveTo(cx+size*.03f, cy-size*.15f);
            flag.cubicTo(cx+size*.14f, cy-size*.12f, cx+size*.08f, cy-size*.04f, cx+size*.12f, cy-size*.02f);
            flag.cubicTo(cx+size*.08f, cy-size*.06f, cx+size*.07f, cy-size*.075f, cx+size*.03f, cy-size*.084f);
            flag.close();
            c.drawPath(flag, p);
        }
        @Override public void setAlpha(int alpha) { p.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { p.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    /** Native click target with drawn geometric controls, independent of system glyph fonts. */
    private final class TransportButton extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int key;
        TransportButton(int key) {
            super(MainActivity.this);
            this.key = key;
            setClickable(true);
        }
        @Override protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight(), cx = w*.5f, cy = h*.5f;
            float r = Math.min(w,h)*.46f;
            boolean actualPlaying = playerState == PlaybackState.STATE_PLAYING;
            boolean toggle = key == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
            boolean isPlay = key == KeyEvent.KEYCODE_MEDIA_PLAY || (toggle && !actualPlaying);
            boolean isPause = key == KeyEvent.KEYCODE_MEDIA_PAUSE || (toggle && actualPlaying);
            boolean primary = toggle;
            p.setColor(primary ? PLAYER_BLUE : (isPressed() || isFocused() ? 0xff26333c : 0xff1b1d20));
            c.drawCircle(cx, cy, r, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, r*.032f));
            p.setColor(primary ? 0xff93d4ff : 0xff2d3034);
            c.drawCircle(cx, cy, r, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(primary ? 0xff101a25 : PLAYER_TEXT);
            float a = r*.36f;
            if (isPlay) {
                Path path = new Path();
                path.moveTo(cx-a*.66f, cy-a);
                path.lineTo(cx+a, cy);
                path.lineTo(cx-a*.66f, cy+a);
                path.close();
                c.drawPath(path,p);
            } else if (isPause) {
                c.drawRoundRect(new RectF(cx-a*.78f, cy-a, cx-a*.18f,cy+a), a*.14f,a*.14f,p);
                c.drawRoundRect(new RectF(cx+a*.18f, cy-a, cx+a*.78f,cy+a), a*.14f,a*.14f,p);
            } else {
                boolean next = key == KeyEvent.KEYCODE_MEDIA_NEXT;
                float sign = next ? 1f : -1f;
                Path path = new Path();
                path.moveTo(cx-sign*a,cy-a);
                path.lineTo(cx+sign*a*.58f,cy);
                path.lineTo(cx-sign*a,cy+a);
                path.close();
                c.drawPath(path,p);
                float bx = cx+sign*a*.9f;
                c.drawRoundRect(new RectF(bx-a*.12f,cy-a,bx+a*.12f,cy+a),a*.1f,a*.1f,p);
            }
        }
    }

    private boolean hasMediaAccess() {
        String enabled = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (enabled == null) return false;
        ComponentName expected = new ComponentName(this, ReceiverSessionAccess.class);
        for (String entry : enabled.split(":")) {
            if (expected.equals(ComponentName.unflattenFromString(entry))) return true;
        }
        return false;
    }

    private void openMediaAccessSettings() {
        new AlertDialog.Builder(this)
                .setTitle("Acesso à mídia")
                .setMessage("Permita o acesso a notificações da Central Lite para tentar ler a faixa e controlar somente o receptor AirPlay. Nem todo receptor disponibiliza uma sessão Android. A opção é voluntária.")
                .setPositiveButton("CONFIGURAR", (dialog, which) -> {
                    try { startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")); }
                    catch (Exception ignored) { Toast.makeText(this, "Abra as configurações de acesso a notificações.", Toast.LENGTH_LONG).show(); }
                })
                .setNegativeButton("AGORA NÃO", null).show();
    }

    private MediaController findReceiverController() {
        if (!hasMediaAccess() || !localApMode()) return null;
        try {
            MediaSessionManager manager = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (manager == null) return null;
            String pkg = selectedReceiverPackage();
            List<MediaController> sessions = manager.getActiveSessions(new ComponentName(this, ReceiverSessionAccess.class));
            for (MediaController controller : sessions) {
                if (pkg.equals(controller.getPackageName())) return controller;
            }
        } catch (Exception ignored) { }
        return null;
    }

    private String mediaText(CharSequence value, String fallback) {
        return TextUtils.isEmpty(value) ? fallback : value.toString();
    }

    private String mediaTime(long ms) {
        long seconds = Math.max(0L, ms / 1000L);
        return String.format(Locale.getDefault(), "%d:%02d", seconds / 60L, seconds % 60L);
    }

    private void setTimelineVisible(boolean visible) {
        int visibility = visible ? View.VISIBLE : View.INVISIBLE;
        musicProgress.setVisibility(visibility);
        musicTime.setVisibility(visibility);
        musicDuration.setVisibility(visibility);
    }

    private void refreshPanels() {
        refreshMiniMap();
        if (musicTitleView == null) return;
        MediaController controller = findReceiverController();
        MediaMetadata metadata = null;
        PlaybackState state = null;
        try {
            if (controller != null) { metadata = controller.getMetadata(); state = controller.getPlaybackState(); }
        } catch (Exception ignored) { }

        int newState = state != null ? state.getState() : PlaybackState.STATE_NONE;
        if (newState != playerState) {
            playerState = newState;
            if (playerControls != null) {
                for (TransportButton button : playerControls) button.invalidate();
                if (playerControls.length == 3) playerControls[1].setContentDescription(
                        newState == PlaybackState.STATE_PLAYING ? "Pausar" : "Reproduzir");
            }
        }

        Bitmap art = null;
        String artKey = "";
        boolean airplay = localApMode();
        if (airplay) {
            SpannableString source = new SpannableString("Spotify  ·  AirPlay");
            source.setSpan(new ForegroundColorSpan(0xff74dcb0),0,7,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            source.setSpan(new ForegroundColorSpan(PLAYER_MUTED),7,source.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            musicEyebrow.setText(source);
        } else musicEyebrow.setText("Áudio do tablet");
        if (metadata != null) {
            String title = mediaText(metadata.getText(MediaMetadata.METADATA_KEY_TITLE),
                    mediaText(metadata.getText(MediaMetadata.METADATA_KEY_DISPLAY_TITLE), "Áudio do iPhone"));
            String artist = mediaText(metadata.getText(MediaMetadata.METADATA_KEY_ARTIST),
                    mediaText(metadata.getText(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE), "AirPlay"));
            musicTitleView.setText(title);
            musicSourceView.setText(artist);
            art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (art == null) art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (art == null) art = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
            artKey = title + "\u001f" + artist + "\u001f" +
                    mediaText(metadata.getText(MediaMetadata.METADATA_KEY_ALBUM), "");
            long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            if (duration > 0 && state != null && state.getPosition() >= 0) {
                long position = state.getPosition();
                if (newState == PlaybackState.STATE_PLAYING && state.getLastPositionUpdateTime() > 0) {
                    position += (long)(Math.max(0L, SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime()) * state.getPlaybackSpeed());
                }
                position = Math.min(duration, Math.max(0L, position));
                musicProgress.setProgress((int)(1000.0 * position / duration));
                musicTime.setText(mediaTime(position));
                musicDuration.setText(mediaTime(duration));
                setTimelineVisible(true);
            } else { setTimelineVisible(false); }
        } else {
            musicTitleView.setText(airplay ? "Spotify no iPhone" : "Áudio do tablet");
            musicSourceView.setText(!airplay ? "AirPlay desativado" :
                    (apOwned ? (receiverRestartBusy() ? "Iniciando AirPlay" : "Aguardando iPhone")
                            : (apPending || apRetryScheduled ? "Preparando Wi-Fi Direct" :
                            (!driveSessionActive ? "Aguardando SYNC" : "Rede DIRECT indisponível"))));
            setTimelineVisible(false);
        }
        // Do not redraw the large image on every playback tick. Clear it for a new track or no metadata.
        if (!artKey.equals(lastArtworkKey) || (art != null) != (lastArtwork != null)) {
            lastArtworkKey = artKey;
            lastArtwork = art;
            if (art != null) musicArtwork.setImageBitmap(art);
            else musicArtwork.setImageDrawable(new AlbumPlaceholder());
        }
        // No extra prompt when the validated receiver session is available.
        boolean accessPrompt = airplay && apOwned && !hasMediaAccess();
        musicAccess.setText(!airplay ? "Ativar Spotify / AirPlay  ›" :
                accessPrompt ? "Ativar acesso à mídia  ›" : "Reconectar Spotify  ›");
        musicAccess.setVisibility(!airplay || accessPrompt || metadata == null ? View.VISIBLE : View.INVISIBLE);
    }

    private boolean dispatchReceiverControl(int keyCode) {
        MediaController controller = findReceiverController();
        if (controller != null) {
            try {
                MediaController.TransportControls transport = controller.getTransportControls();
                switch (keyCode) {
                    case KeyEvent.KEYCODE_MEDIA_PLAY: transport.play(); return true;
                    case KeyEvent.KEYCODE_MEDIA_PAUSE: transport.pause(); return true;
                    case KeyEvent.KEYCODE_MEDIA_NEXT: transport.skipToNext(); return true;
                    case KeyEvent.KEYCODE_MEDIA_PREVIOUS: transport.skipToPrevious(); return true;
                    default: return false;
                }
            } catch (Exception ignored) { }
        }
        return false;
    }

    private TextView makeMediaControl(String value) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(Color.WHITE);
        v.setTextSize(17);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(2), dp(4), dp(2), dp(4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(30, 39, 52));
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), Color.rgb(84, 104, 130));
        v.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        lp.leftMargin = dp(2);
        lp.rightMargin = dp(2);
        v.setLayoutParams(lp);
        return v;
    }

    private void showMusicPanel() {
        musicPanelVisible = true;
        if (musicCard != null) musicCard.setVisibility(View.VISIBLE);
        refreshPanels();
        if (fordSplash != null && fordSplash.getVisibility() == View.VISIBLE) fordSplash.bringToFront();
    }

    private void showMapPanel() {
        showMusicPanel();
    }

    private void resumeChromeAudioIfNeeded() {
        if (localApMode() || parkingMode) return;
        try {
            AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audio != null && audio.isMusicActive()) return;
        } catch (Exception ignored) { }
        dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY);
    }

    private void dispatchMediaKey(int keyCode) {
        if (localApMode()) {
            if (!dispatchReceiverControl(keyCode)) {
                Toast.makeText(this, "Use o volante ou abra o receptor; sessão AirPlay não disponível ao painel.", Toast.LENGTH_SHORT).show();
            }
            return; // Never send generic play/pause to the unrelated native player.
        }
        try {
            AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return;
            long now = SystemClock.uptimeMillis();
            audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Exception ignored) { }
    }

    private void ensureSavedWifiConnection() {
        if (wifiManager == null || parkingMode) return;
        if (localApMode()) {
            if (driveSessionActive) startLocalAp();
            return; // Do not race Direct creation with saved-network reconnects.
        }
        if (apOwned || apPending || p2pStopping) return;
        try {
            if (!wifiManager.isWifiEnabled()) wifiManager.setWifiEnabled(true);
        } catch (Exception ignored) { }

        // Android 5.1 already knows the passwords of networks saved in system settings.
        // We simply enable Wi-Fi, scan and ask the framework to reconnect to the best saved network.
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (parkingMode || apOwned || apPending || localApMode()) return;
                try {
                    wifiManager.startScan();
                    wifiManager.reconnect();
                } catch (Exception ignored) { }
            }
        }, 900);
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (parkingMode || apOwned || apPending || localApMode()) return;
                try { wifiManager.reconnect(); } catch (Exception ignored) { }
                if (dashboard != null) dashboard.invalidate();
            }
        }, 3800);
    }

    private void openWifiNetworks() {
        if (localApMode() || apOwned || apPending) { showSpotifyIPhoneSyncDialog(); return; }
        try {
            if (wifiManager != null) {
                if (!wifiManager.isWifiEnabled()) wifiManager.setWifiEnabled(true);
                wifiManager.startScan();
            }
        } catch (Exception ignored) { }
        try {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception ignored) { }
        }
    }

    private String currentWifiLabel() {
        if (localApMode() && driveSessionActive && !parkingMode) return apPending || apRetryScheduled ? "AirPlay iniciando" : apOwned ? "Wi-Fi Direct" : "AirPlay indisponível";
        if (wifiManager == null) return "Buscar rede";
        try {
            if (!wifiManager.isWifiEnabled()) return "Wi-Fi desligado";
            WifiInfo info = wifiManager.getConnectionInfo();
            String ssid = info != null ? cleanSsid(info.getSSID()) : null;
            if (ssid != null && info.getNetworkId() != -1) {
                if (ssid.length() > 16) ssid = ssid.substring(0, 15) + "…";
                return ssid;
            }
        } catch (Exception ignored) { }
        return "Buscar rede";
    }

    private String cleanSsid(String ssid) {
        if (ssid == null || "<unknown ssid>".equalsIgnoreCase(ssid)) return null;
        if (ssid.length() >= 2 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
            return ssid.substring(1, ssid.length() - 1);
        }
        return ssid;
    }

    private void rememberAndPauseMusicForParking() {
        if (localApMode()) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_RESUME_MUSIC, false).apply();
            return; // The iPhone automation owns Spotify playback in AirPlay mode.
        }
        boolean active = false;
        try {
            AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            active = audio != null && audio.isMusicActive();
        } catch (Exception ignored) { }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_RESUME_MUSIC, active).apply();
        if (active) dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE);
    }

    private void resumeLastMusicAfterIgnition() {
        if (localApMode()) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(PREF_RESUME_MUSIC, false).apply();
            return;
        }
        boolean shouldResume = getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(PREF_RESUME_MUSIC, false);
        if (!shouldResume || parkingMode) return;
        try {
            AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audio != null && audio.isMusicActive()) return;
        } catch (Exception ignored) { }
        String lastSource = getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_LAST_MEDIA, "");
        showMusicPanel();
        if ("newpipe".equals(lastSource)) {
            try {
                Intent open = getPackageManager().getLaunchIntentForPackage(NEWPIPE_PKG);
                if (open != null) startActivity(open);
            } catch (Exception ignored) { }
        }
        handler.postDelayed(new Runnable() {
            @Override public void run() { if (!localApMode() && !parkingMode) dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY); }
        }, 700);
        handler.postDelayed(new Runnable() {
            @Override public void run() { if (!localApMode() && !parkingMode) dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY); }
        }, 1700);
    }

    private void setupNewPipeInstallerReceivers() {
        newPipeDownloadReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (!DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) return;
                long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
                if (id != newPipeDownloadId || id < 0) return;
                try {
                    DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    Uri apkUri = dm != null ? dm.getUriForDownloadedFile(id) : null;
                    if (apkUri == null) return;
                    Intent install = new Intent(Intent.ACTION_VIEW);
                    install.setDataAndType(apkUri, "application/vnd.android.package-archive");
                    install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(install);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Não consegui abrir o instalador do NewPipe.", Toast.LENGTH_LONG).show();
                }
            }
        };
        registerReceiver(newPipeDownloadReceiver, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE));

        newPipePackageReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                Uri data = intent.getData();
                if (data == null || !NEWPIPE_PKG.equals(data.getSchemeSpecificPart())) return;
                String pending = getSharedPreferences(PREFS, MODE_PRIVATE).getString("pending_youtube_url", "");
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("pending_youtube_url").apply();
                handler.postDelayed(new Runnable() {
                    @Override public void run() {
                        installOrLaunchNewPipe(pending.isEmpty() ? null : Uri.parse(pending));
                    }
                }, 500);
            }
        };
        IntentFilter packageFilter = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        packageFilter.addDataScheme("package");
        registerReceiver(newPipePackageReceiver, packageFilter);
    }

    private void installOrLaunchNewPipe(Uri youtubeUri) {
        try {
            getPackageManager().getApplicationInfo(NEWPIPE_PKG, 0);
            Intent open;
            if (youtubeUri != null) {
                open = new Intent(Intent.ACTION_VIEW, youtubeUri);
                open.setPackage(NEWPIPE_PKG);
            } else {
                open = getPackageManager().getLaunchIntentForPackage(NEWPIPE_PKG);
            }
            if (open != null) startActivity(open);
            return;
        } catch (Exception ignored) { }

        if (youtubeUri != null) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("pending_youtube_url", youtubeUri.toString()).apply();
        }
        try {
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) throw new IllegalStateException("DownloadManager indisponível");
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(NEWPIPE_APK_URL));
            request.setTitle("NewPipe 0.28.7");
            request.setDescription("Versão compatível com Android 5");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setAllowedOverRoaming(true);
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, "NewPipe_v0.28.7.apk");
            newPipeDownloadId = dm.enqueue(request);
            Toast.makeText(this, "Baixando NewPipe. Ao terminar, confirme Instalar uma única vez.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(NEWPIPE_APK_URL))); }
            catch (Exception ignored2) { }
        }
    }

    private void handleExternalIntent(Intent intent) {
        if (intent == null) return;
        if (intent.getBooleanExtra("voice_from_steering", false) ||
                "android.intent.action.VOICE_COMMAND".equals(intent.getAction())) {
            handler.postDelayed(new Runnable() {
                @Override public void run() { startVoiceCommand(); }
            }, 250);
        }
        Uri data = intent.getData();
        if (data != null) {
            String host = data.getHost();
            if (host != null) {
                String h = host.toLowerCase(Locale.US);
                if (h.contains("youtube.com") || h.equals("youtu.be")) {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_LAST_MEDIA, "newpipe").apply();
                    installOrLaunchNewPipe(data);
                }
            }
        }
    }

    private void startVoiceCommand() {
        try {
            Intent voice = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
            voice.putExtra(RecognizerIntent.EXTRA_PROMPT, "Ford Voice — diga um comando");
            startActivityForResult(voice, REQ_VOICE_COMMAND);
        } catch (Exception e) {
            Toast.makeText(this, "Reconhecimento de voz não disponível neste tablet.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_VOICE_COMMAND || resultCode != RESULT_OK || data == null) return;
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty()) return;
        executeVoiceCommand(results.get(0));
    }

    private void executeVoiceCommand(String spoken) {
        String cmd = normalizeCommand(spoken);
        if (cmd.startsWith("ir para ") || cmd.startsWith("navegar para ") || cmd.startsWith("levar para ")) {
            String destination = spoken.replaceFirst("(?i)^(ir para|navegar para|levar para)\\s+", "").trim();
            if (destination.length() > 0) launchWazeDestination(destination);
            else showDestinationDialog();
        } else if (cmd.contains("abrir mapa") || cmd.contains("abrir navegacao") || cmd.equals("mapas") || cmd.contains("waze") || cmd.contains("navegador")) {
            showDestinationDialog();
        } else if (cmd.contains("internet") || cmd.contains("wifi") || cmd.contains("wi fi") || cmd.contains("buscar rede")) {
            openWifiNetworks();
        } else if (cmd.contains("conectar sync") || cmd.contains("conecte sync") || cmd.equals("sync")) {
            autoConnectSync(true);
        } else if (cmd.contains("abrir bluetooth") || cmd.equals("bluetooth")) {
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
        } else if (cmd.contains("abrir waze") || cmd.equals("waze")) {
            launchWazeApp();
        } else if (cmd.contains("proxima musica") || cmd.contains("proxima faixa") || cmd.equals("proxima")) {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT);
        } else if (cmd.contains("musica anterior") || cmd.contains("faixa anterior") || cmd.equals("anterior")) {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        } else if (cmd.contains("pausar") || cmd.contains("pause")) {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE);
        } else if (cmd.contains("continuar musica") || cmd.contains("tocar musica") || cmd.equals("tocar")) {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY);
        } else if (cmd.contains("spotify") || cmd.contains("abrir musica")) {
            showSpotifyIPhoneSyncDialog();
        } else if (cmd.contains("youtube") || cmd.contains("newpipe")) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(PREF_LAST_MEDIA, "newpipe").apply();
            installOrLaunchNewPipe(null);
        } else if (cmd.contains("abrir chrome") || cmd.contains("google")) {
            launchPackage("com.android.chrome", "https://www.google.com");
        } else {
            Toast.makeText(this, "Comando não reconhecido: " + spoken, Toast.LENGTH_SHORT).show();
        }
    }

    private String normalizeCommand(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return normalized.toLowerCase(new Locale("pt", "BR")).trim();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_HEADSETHOOK ||
                (android.os.Build.VERSION.SDK_INT >= 21 && keyCode == KeyEvent.KEYCODE_VOICE_ASSIST)) {
            startVoiceCommand();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private TextView makePill(String value, int textSp) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(Color.WHITE);
        v.setTextSize(textSp);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(9), dp(5), dp(9), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(205, 0, 0, 0));
        bg.setCornerRadius(dp(8));
        v.setBackground(bg);
        return v;
    }

    private void positionOverlayViews() {
        root.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) placeDashboardCards();
        });
        root.post(() -> placeDashboardCards());
    }

    private void placeDashboardCards() {
        int w=root.getWidth(),h=root.getHeight();
        if(w<=0||h<=0||musicCard==null)return;
        int left=Math.round(w*.021f), leftW=Math.round(w*.48f);
        int right=Math.round(w*.516f), rightW=w-right-left;
        int column=leftW-Math.round(w*.038f), columnX=left+(leftW-column)/2;
        int top=Math.round(h*.145f), bottom=Math.round(h*.966f);
        // All dimensions scale with the landscape tablet, keeping real touch targets.
        int artSize=Math.min(Math.round(w*.215f),Math.round(h*.355f));
        int artY=Math.round(h*.204f);
        placePlayer(musicArtwork,left+(leftW-artSize)/2,artY,artSize,artSize);
        musicEyebrow.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.028f);
        musicTitleView.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.047f);
        musicSourceView.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.029f);
        musicTime.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.023f);
        musicDuration.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.023f);
        musicAccess.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.024f);
        playerMenu.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*.041f);
        placePlayer(musicEyebrow,left+Math.round(w*.055f),Math.round(h*.152f),column-Math.round(w*.033f),Math.round(h*.049f));
        placePlayer(musicTitleView,columnX,Math.round(h*.568f),column,Math.round(h*.083f));
        placePlayer(musicSourceView,columnX,Math.round(h*.653f),column,Math.round(h*.049f));
        placePlayer(musicProgress,columnX,Math.round(h*.724f),column,Math.max(3,Math.round(h*.007f)));
        placePlayer(musicTime,columnX,Math.round(h*.738f),column/2,Math.round(h*.033f));
        placePlayer(musicDuration,columnX+column/2,Math.round(h*.738f),column-column/2,Math.round(h*.033f));
        int small=Math.min(Math.round(h*.092f),column/5);
        int main=Math.min(Math.round(h*.112f),column/4);
        int gap=Math.max(dp(6),Math.round(w*.029f));
        int start=left+(leftW-2*small-main-2*gap)/2;
        int cy=Math.round(h*.841f);
        placePlayer(playerControls[0],start,cy-small/2,small,small);
        placePlayer(playerControls[1],start+small+gap,cy-main/2,main,main);
        placePlayer(playerControls[2],start+small+gap+main+gap,cy-small/2,small,small);
        placePlayer(musicAccess,columnX,Math.round(h*.907f),column,Math.round(h*.048f));
        int menu=Math.round(h*.067f);
        placePlayer(playerMenu,w-left-menu,Math.round(h*.037f),menu,menu);
        // Below the clock, on the vehicle card's unused right side. The whole
        // slider is about 25% of the tablet width, rather than the old footer buttons.
        int brightnessX = right+Math.round(w*.205f);
        int brightnessRight = w-left-Math.round(w*.012f);
        int brightnessTop = Math.round(h*.147f);
        int brightnessHeight = Math.round(h*.105f);
        if(brightnessSlider!=null)placePlayer(brightnessSlider,brightnessX,brightnessTop,
                brightnessRight-brightnessX,brightnessHeight);
        if(carMotion!=null)placePlayer(carMotion,right+Math.round(w*.012f),Math.round(h*.254f),
                rightW-Math.round(w*.024f),Math.round(h*.313f));
        if(ambientWave!=null)placePlayer(ambientWave,Math.round(w*.264f),Math.round(h*.025f),
                Math.round(w*.415f),Math.round(h*.090f));
        if(mapCard!=null)placePlayer(mapCard,right,Math.round(h*.591f),rightW,bottom-Math.round(h*.591f));
        musicCard.setVisibility(View.VISIBLE);
        if(fordSplash!=null && fordSplash.getVisibility()==View.VISIBLE)fordSplash.bringToFront();
    }

    private void placePlayer(View view, int x, int y, int width, int height) {
        if (view == null) return;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) view.getLayoutParams();
        lp.leftMargin = x;
        lp.topMargin = y;
        lp.width = Math.max(1, width);
        lp.height = Math.max(1, height);
        view.setLayoutParams(lp);
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(value * density));
    }

    private void launchNavigator() {
        if (!isWazeInstalled()) {
            showWazeInstallDialog();
            return;
        }
        showDestinationDialog();
    }

    private boolean isWazeInstalled() {
        try {
            getPackageManager().getPackageInfo(WAZE_PACKAGE, 0);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void showWazeInstallDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Instalar Waze compatível")
                .setMessage("Este Android 5.1 precisa de uma versão antiga do Waze. A versão 4.89.0.1 foi feita para Android 5.0+ e suporta ARMv7. Toque em BAIXAR WAZE, instale uma única vez e depois volte para a Central Lite.")
                .setPositiveButton("BAIXAR WAZE", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(WAZE_COMPAT_PAGE))); }
                        catch (Exception e) { Toast.makeText(MainActivity.this, "Não consegui abrir a página do Waze.", Toast.LENGTH_LONG).show(); }
                    }
                })
                .setNeutralButton("MAPA WEB", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        openGoogleMapsWeb(null);
                    }
                })
                .setNegativeButton("CANCELAR", null)
                .show();
    }

    private void showDestinationDialog() {
        final EditText input = new EditText(this);
        input.setHint("Ex.: Goiânia Shopping");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        int pad = dp(18);
        FrameLayout box = new FrameLayout(this);
        box.setPadding(pad, dp(4), pad, 0);
        box.addView(input, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Para onde vamos?")
                .setMessage("Digite um endereço, cidade ou local. A Central localiza e envia o destino ao Waze.")
                .setView(box)
                .setPositiveButton("WAZE", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String destination = input.getText().toString().trim();
                        if (destination.length() == 0) launchWazeApp();
                        else launchWazeDestination(destination);
                    }
                })
                .setNeutralButton("MAPA WEB", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String destination = input.getText().toString().trim();
                        openGoogleMapsWeb(destination);
                    }
                })
                .setNegativeButton("CANCELAR", null)
                .create();
        dialog.show();
    }

    private void launchWazeDestination(final String destination) {
        ensureNavigationLocationReady();
        if (!isWazeInstalled()) {
            showWazeInstallDialog();
            return;
        }
        if (destination == null || destination.trim().length() == 0) {
            launchWazeApp();
            return;
        }

        Toast.makeText(this, "Procurando destino...", Toast.LENGTH_SHORT).show();
        final String query = destination.trim();

        new Thread(new Runnable() {
            @Override public void run() {
                HttpURLConnection connection = null;
                BufferedReader reader = null;
                try {
                    String endpoint = "https://nominatim.openstreetmap.org/search?format=json&limit=1&countrycodes=br&q="
                            + Uri.encode(query);
                    URL url = new URL(endpoint);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(7000);
                    connection.setReadTimeout(7000);
                    connection.setRequestProperty("User-Agent", "CentralLite/1.10.0 Android");
                    connection.setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9");
                    connection.connect();

                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
                    StringBuilder json = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) json.append(line);

                    JSONArray results = new JSONArray(json.toString());
                    if (results.length() == 0) {
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                Toast.makeText(MainActivity.this, "Local não encontrado. Abrindo o Waze para pesquisar.", Toast.LENGTH_LONG).show();
                                launchWazeApp();
                            }
                        });
                        return;
                    }

                    JSONObject first = results.getJSONObject(0);
                    final double lat = Double.parseDouble(first.getString("lat"));
                    final double lon = Double.parseDouble(first.getString("lon"));
                    runOnUiThread(new Runnable() {
                        @Override public void run() { openWazeCoordinates(lat, lon); }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(MainActivity.this, "Não consegui pesquisar agora. Abrindo o Waze.", Toast.LENGTH_LONG).show();
                            launchWazeApp();
                        }
                    });
                } finally {
                    try { if (reader != null) reader.close(); } catch (Exception ignored) { }
                    if (connection != null) connection.disconnect();
                }
            }
        }).start();
    }

    private void openWazeCoordinates(double lat, double lon) {
        ensureNavigationLocationReady();
        if (!isWazeInstalled()) {
            showWazeInstallDialog();
            return;
        }
        try {
            Uri uri = Uri.parse("waze://?ll=" + lat + "," + lon + "&navigate=yes");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setPackage(WAZE_PACKAGE);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            return;
        } catch (Exception ignored) { }

        try {
            Uri uri = Uri.parse("https://www.waze.com/ul?ll=" + lat + "%2C" + lon + "&navigate=yes");
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception e) {
            Toast.makeText(this, "Não consegui abrir o Waze.", Toast.LENGTH_LONG).show();
        }
    }

    private void launchWazeApp() {
        ensureNavigationLocationReady();
        Intent launch = getPackageManager().getLaunchIntentForPackage(WAZE_PACKAGE);
        if (launch != null) {
            try {
                launch.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(launch);
                return;
            } catch (Exception ignored) { }
        }
        showWazeInstallDialog();
    }

    private void openGoogleMapsWeb(String destination) {
        try {
            String url;
            if (destination == null || destination.trim().length() == 0) {
                url = "https://www.google.com/maps";
            } else {
                url = "https://www.google.com/maps/dir/?api=1&destination=" + Uri.encode(destination.trim());
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            Intent chrome = getPackageManager().getLaunchIntentForPackage("com.android.chrome");
            if (chrome != null) intent.setPackage("com.android.chrome");
            startActivity(intent);
        } catch (Exception ignored) { }
    }

    private boolean isSyncDevice(BluetoothDevice device) {
        if (device == null) return false;
        String name = null;
        try { name = device.getName(); } catch (Exception ignored) { }
        if (name == null) return false;
        String upper = name.toUpperCase(Locale.US);
        return upper.contains("SYNC") || upper.contains("FORD");
    }

    private BluetoothDevice findPairedSyncDevice() {
        if (bluetoothAdapter == null) return null;
        try {
            Set<BluetoothDevice> bonded = bluetoothAdapter.getBondedDevices();
            if (bonded != null) {
                for (BluetoothDevice device : bonded) {
                    if (isSyncDevice(device)) return device;
                }
            }
        } catch (Exception ignored) { }
        return null;
    }

    private void updateSyncStatus() {
        if (bluetoothAdapter == null) {
            dashboard.syncStatus = "Sem Bluetooth";
        } else if (!bluetoothAdapter.isEnabled()) {
            dashboard.syncStatus = "Bluetooth off";
        } else {
            BluetoothDevice sync = findPairedSyncDevice();
            if (sync == null) {
                dashboard.syncStatus = "Pareie 1x";
            } else if (bluetoothAdapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED) {
                dashboard.syncStatus = "Conectado";
            } else {
                dashboard.syncStatus = "Pronto";
            }
        }
        dashboard.invalidate();
    }

    /**
     * Android 5.1 can turn Bluetooth on programmatically. Ford SYNC normally reconnects
     * automatically to a bonded device when both sides become available. We also make a
     * best-effort A2DP reconnect through the legacy profile API used by old Android builds.
     * If that hidden method is blocked by the device ROM, the normal system auto-reconnect
     * still remains available and the manual Bluetooth button is the fallback.
     */
    private void autoConnectSync(final boolean userInitiated) {
        if (bluetoothAdapter == null) {
            dashboard.syncStatus = "Sem Bluetooth";
            dashboard.invalidate();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            dashboard.syncStatus = "Ligando BT...";
            dashboard.invalidate();
            try { bluetoothAdapter.enable(); } catch (Exception ignored) { }
            handler.postDelayed(new Runnable() {
                @Override public void run() { autoConnectSync(userInitiated); }
            }, 2600);
            return;
        }

        final BluetoothDevice syncDevice = findPairedSyncDevice();
        if (syncDevice == null) {
            dashboard.syncStatus = "Pareie 1x";
            dashboard.invalidate();
            if (userInitiated) {
                try { startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); } catch (Exception ignored) { }
            }
            return;
        }

        dashboard.syncStatus = "Conectando...";
        dashboard.invalidate();

        try {
            bluetoothAdapter.getProfileProxy(this, new BluetoothProfile.ServiceListener() {
                @Override
                public void onServiceConnected(final int profile, final BluetoothProfile proxy) {
                    boolean alreadyConnected = false;
                    try { alreadyConnected = proxy.getConnectedDevices().contains(syncDevice); } catch (Exception ignored) { }

                    if (alreadyConnected) {
                        syncLinkConnected = true;
                        dashboard.syncStatus = "Conectado";
                        onSyncConnectedForIgnition();
                    } else {
                        boolean requested = false;
                        try {
                            Method connect = proxy.getClass().getMethod("connect", BluetoothDevice.class);
                            connect.setAccessible(true);
                            Object result = connect.invoke(proxy, syncDevice);
                            requested = !(result instanceof Boolean) || ((Boolean) result);
                        } catch (Exception ignored) { }
                        dashboard.syncStatus = requested ? "Conectando..." : "Aguardando SYNC";
                    }
                    dashboard.invalidate();

                    handler.postDelayed(new Runnable() {
                        @Override public void run() {
                            try { bluetoothAdapter.closeProfileProxy(profile, proxy); } catch (Exception ignored) { }
                            updateSyncStatus();
                        }
                    }, 3500);
                }

                @Override public void onServiceDisconnected(int profile) { }
            }, BluetoothProfile.A2DP);
        } catch (Exception e) {
            dashboard.syncStatus = "Aguardando SYNC";
            dashboard.invalidate();
        }
    }

    /** Calm ambient accent in the header; no network or bitmaps, stopped in standby. */
    private class AmbientWaveView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path line = new Path();
        private boolean running;
        private long started;
        AmbientWaveView(Context context){super(context);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        private final Runnable tick=new Runnable(){@Override public void run(){if(!running)return;invalidate();postDelayed(this,60);}};
        void startAnimations(){if(running)return;running=true;started=SystemClock.uptimeMillis();post(tick);}
        void stopAnimations(){running=false;removeCallbacks(tick);}
        @Override protected void onDetachedFromWindow(){stopAnimations();super.onDetachedFromWindow();}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();if(w<4||h<4)return;
            line.reset();
            for(int i=0;i<=100;i++){
                float n=i/100f;
                float envelope=(float)Math.pow(Math.max(0,Math.sin(Math.PI*n)),.62);
                float y=h*.5f-(float)Math.sin(n*Math.PI*2.9-.36)*h*.23f*envelope;
                if(i==0)line.moveTo(0,y);else line.lineTo(n*w,y);
            }
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(Math.max(1f,h*.024f));
            p.setShader(new LinearGradient(0,0,w,0,new int[]{0x003db1b5,0x703db1b5,0x953dbbc0,0x703db1b5,0x003db1b5},new float[]{0f,.15f,.5f,.85f,1f},Shader.TileMode.CLAMP));
            p.setShadowLayer(h*.09f,0,0,0x6647c2cf);c.drawPath(line,p);
            float t=running?(SystemClock.uptimeMillis()-started)/1500f:0f;
            float center=.12f+.76f*(.5f-.5f*(float)Math.cos(t));
            p.setStrokeWidth(Math.max(1.3f,h*.035f));
            p.setShader(new LinearGradient((center-.25f)*w,0,(center+.25f)*w,0,
                    new int[]{0x0084f1f4,0x6684f1f4,0xee84f1f4,0x6684f1f4,0x0084f1f4},
                    new float[]{0f,.25f,.5f,.75f,1f},Shader.TileMode.CLAMP));
            p.setShadowLayer(h*.15f,0,0,0x995fedf3);c.drawPath(line,p);
            p.clearShadowLayer();p.setShader(null);
        }
    }

    private class CarMotionView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Rect src = new Rect();
        private final RectF dst = new RectF();
        private Bitmap carBitmap;
        private long motionStartedAt = SystemClock.uptimeMillis();
        private int lightMode = 0; // 0 idle, 1 headlights, 2 hazards
        private boolean lightsOn = false;
        private int lightTogglesLeft = 0;
        private boolean motionRunning = false;

        CarMotionView(Context context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            carBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.fusion_car_anim);
            if (carBitmap != null) src.set(Math.min(7,carBitmap.getWidth()/20),0,
                    carBitmap.getWidth(),carBitmap.getHeight()-Math.min(11,carBitmap.getHeight()/20));
        }

        private final Runnable motionTick = new Runnable() {
            @Override public void run() {
                if (!motionRunning) return;
                invalidate();
                // ~12.5 fps is visibly smooth while staying friendly to the old SM-T280 GPU.
                postDelayed(this, 80);
            }
        };

        private final Runnable lightTick = new Runnable() {
            @Override public void run() {
                if (lightTogglesLeft <= 0) {
                    lightsOn = false;
                    lightMode = 0;
                    invalidate();
                    return;
                }
                lightsOn = !lightsOn;
                lightTogglesLeft--;
                invalidate();
                postDelayed(this, lightMode == 1 ? 300 : 420);
            }
        };

        void startIgnitionAnimation() {
            removeCallbacks(lightTick);
            lightMode = 1;
            lightsOn = false;
            lightTogglesLeft = 6; // 3 flashes
            post(lightTick);
        }

        void startHazardAnimation() {
            removeCallbacks(lightTick);
            lightMode = 2;
            lightsOn = false;
            lightTogglesLeft = 6; // 3 flashes
            post(lightTick);
        }

        void startAnimations() {
            if (motionRunning) return;
            motionRunning = true;
            motionStartedAt = SystemClock.uptimeMillis();
            post(motionTick);
        }

        void stopAnimations() {
            motionRunning = false;
            removeCallbacks(motionTick);
            removeCallbacks(lightTick);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            if (carBitmap == null || getWidth() <= 0 || getHeight() <= 0) return;

            int w = getWidth();
            int h = getHeight();
            // Preserve the source car aspect ratio within the approved upper-right card.
            float fit=Math.min(w*.98f/src.width(),h*.97f/src.height());
            float dw=src.width()*fit,dh=src.height()*fit;
            dst.set((w-dw)*.5f,(h-dh)*.5f,(w+dw)*.5f,(h+dh)*.5f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f,h*.006f));
            paint.setColor(0x5062c8fe);
            float drift=(float)Math.sin((SystemClock.uptimeMillis()-motionStartedAt)/1700f)*h*.025f;
            c.drawOval(new RectF(w*.06f,h*.64f+drift,w*.94f,h*.96f+drift),paint);
            paint.setColor(0x2862c8fe);
            c.drawOval(new RectF(w*.03f,h*.68f-drift,w*.97f,h*.99f-drift),paint);
            paint.setStyle(Paint.Style.FILL);

            float seconds = (SystemClock.uptimeMillis() - motionStartedAt) / 1000f;
            // Real visible movement: gentle lateral sway + vertical float + small presentation rotation.
            float dx = (float) Math.sin(seconds * 0.72f) * w * 0.0085f;
            float dy = (float) Math.sin(seconds * 1.05f) * h * 0.0100f;
            float rotation = (float) Math.sin(seconds * 0.48f) * 1.15f;
            float breathe = 1.0f + (float) Math.sin(seconds * 0.55f) * 0.006f;
            float yaw = 1.0f + (float) Math.sin(seconds * 0.34f) * 0.012f;

            float cx = dst.centerX();
            float cy = dst.centerY();
            c.save();
            c.translate(dx, dy);
            c.rotate(rotation, cx, cy);
            c.scale(breathe * yaw, breathe, cx, cy);
            paint.setColor(Color.WHITE);
            c.drawBitmap(carBitmap, src, dst, paint);

            if (lightsOn) {
                if (lightMode == 1) drawHeadlights(c, w, h);
                else if (lightMode == 2) drawHazards(c, w, h);
            }
            c.restore();
        }

        private void drawHeadlights(Canvas c, int w, int h) {
            paint.setColor(Color.argb(190, 238, 248, 255));
            c.drawOval(new RectF(w * 0.335f, h * 0.390f, w * 0.575f, h * 0.555f), paint);
            paint.setColor(Color.argb(135, 210, 236, 255));
            c.drawOval(new RectF(w * 0.018f, h * 0.405f, w * 0.105f, h * 0.550f), paint);
        }

        private void drawHazards(Canvas c, int w, int h) {
            paint.setColor(Color.argb(205, 255, 156, 35));
            c.drawOval(new RectF(w * 0.505f, h * 0.410f, w * 0.575f, h * 0.540f), paint);
            c.drawOval(new RectF(w * 0.030f, h * 0.420f, w * 0.083f, h * 0.540f), paint);
        }
    }

    private class FordSplashView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Rect src = new Rect();
        private final RectF dst = new RectF();
        private Bitmap logoBitmap;
        private boolean showing = false;
        private long startedAt = 0L;

        FordSplashView(Context context) {
            super(context);
            setVisibility(View.GONE);
            setClickable(false);
            logoBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ford_logo_start);
            if (logoBitmap != null) src.set(0, 0, logoBitmap.getWidth(), logoBitmap.getHeight());
        }

        private final Runnable frameTick = new Runnable() {
            @Override public void run() {
                if (!showing) return;
                invalidate();
                if (SystemClock.uptimeMillis() - startedAt >= 2500L) {
                    showing = false;
                    setVisibility(View.GONE);
                    return;
                }
                postDelayed(this, 40);
            }
        };

        void play() {
            showing = true;
            startedAt = SystemClock.uptimeMillis();
            setVisibility(View.VISIBLE);
            bringToFront();
            removeCallbacks(frameTick);
            post(frameTick);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            if (!showing) return;
            int w = getWidth(), h = getHeight();
            float elapsed = SystemClock.uptimeMillis() - startedAt;
            float alpha;
            if (elapsed < 280f) alpha = elapsed / 280f;
            else if (elapsed > 2150f) alpha = Math.max(0f, 1f - ((elapsed - 2150f) / 350f));
            else alpha = 1f;
            float scale = 0.92f + Math.min(1f, elapsed / 550f) * 0.08f;

            paint.setColor(Color.argb((int)(230 * alpha), 6, 10, 18));
            c.drawRect(0, 0, w, h, paint);

            float cx = w * 0.50f;
            float cy = h * 0.43f;
            float logoW = w * 0.62f * scale;
            float logoH = logoW * 0.44f;

            // Restrained flowing cyan lines, only during the 2.5 second splash.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, h * .003f));
            for (int i = 0; i < 3; i++) {
                Path wave = new Path();
                float y = h * (.65f + i * .045f);
                float drift = (float)Math.sin(elapsed / 420f + i * .7f) * h * .023f;
                wave.moveTo(0, y + drift);
                wave.cubicTo(w * .25f, y - h * .09f, w * .74f, y + h * .08f, w, y - drift);
                paint.setColor(Color.argb((int)((65 - i * 13) * alpha), 77, 175, 236));
                c.drawPath(wave, paint);
            }
            paint.setStyle(Paint.Style.FILL);

            paint.setColor(Color.argb((int)(52 * alpha), 90, 160, 255));
            c.drawOval(new RectF(cx - logoW * 0.63f, cy - logoH * 0.72f,
                    cx + logoW * 0.63f, cy + logoH * 0.72f), paint);

            if (logoBitmap != null) {
                dst.set(cx - logoW / 2f, cy - logoH / 2f, cx + logoW / 2f, cy + logoH / 2f);
                paint.setAlpha((int)(255 * alpha));
                c.drawBitmap(logoBitmap, src, dst, paint);
                paint.setAlpha(255);
            }

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.040f);
            text.setColor(Color.argb((int)(215 * alpha), 220, 228, 240));
            c.drawText("Central Fusion", cx, cy + logoH * 0.78f + h * 0.04f, text);
        }
    }

    private class DashboardView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect src = new Rect();
        private final RectF dst = new RectF();
        private final RectF[] buttons = new RectF[7];
        private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        private final SimpleDateFormat dateFmt = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
        private Bitmap background;

        int speed = 0;
        int battery = 0;
        boolean charging = false;
        String gpsStatus = "Iniciando";
        String syncStatus = "Iniciando";

        // animationMode: 0 idle, 1 ignition/headlights, 2 shutdown/hazards
        int animationMode = 0;
        boolean animationLightsOn = false;
        int animationTogglesLeft = 0;
        boolean idleGlow = false;
        long touchDownAt = 0L;
        int touchDownButton = -1;
        boolean renderingRunning = false;

        DashboardView(Context context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            stroke.setStyle(Paint.Style.STROKE);
            // The full-screen legacy background is no longer decoded; the three-panel UI is lighter.
            startAnimations();
        }

        private final Runnable clockTick = new Runnable() {
            @Override public void run() {
                if (!renderingRunning) return;
                invalidate();
                postDelayed(this, 1000);
            }
        };

        private final Runnable animationTick = new Runnable() {
            @Override public void run() {
                if (animationTogglesLeft <= 0) {
                    animationLightsOn = false;
                    animationMode = 0;
                    invalidate();
                    return;
                }
                animationLightsOn = !animationLightsOn;
                animationTogglesLeft--;
                invalidate();
                postDelayed(this, animationMode == 1 ? 300 : 430);
            }
        };

        private final Runnable idleGlowTick = new Runnable() {
            @Override public void run() {
                idleGlow = !idleGlow;
                invalidate();
                postDelayed(this, idleGlow ? 650 : 7350);
            }
        };

        void startIgnitionAnimation() {
            removeCallbacks(animationTick);
            animationMode = 1;
            animationLightsOn = false;
            animationTogglesLeft = 6; // 3 complete flashes
            post(animationTick);
        }

        void startHazardAnimation() {
            removeCallbacks(animationTick);
            animationMode = 2;
            animationLightsOn = false;
            animationTogglesLeft = 6; // 3 complete hazard flashes
            post(animationTick);
        }

        void startAnimations() {
            if (renderingRunning) return;
            renderingRunning = true;
            post(clockTick);
        }

        void stopAnimations() {
            renderingRunning = false;
            removeCallbacks(clockTick);
            removeCallbacks(animationTick);
            removeCallbacks(idleGlowTick);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
            c.drawColor(Color.BLACK);
            float left=w*.021f,right=w*.516f,edge=w-left,top=h*.145f,bottom=h*.966f;
            float radius=h*.026f;
            RectF player=new RectF(left,top,w*.501f,bottom);
            paint.setColor(0xff0b0c0e);c.drawRoundRect(player,radius,radius,paint);
            stroke.setColor(0xff202124);stroke.setStrokeWidth(Math.max(1f,h*.0018f));
            c.drawRoundRect(player,radius,radius,stroke);
            RectF vehicle=new RectF(right,top,edge,h*.568f);
            paint.setShader(new RadialGradient(vehicle.centerX(),vehicle.bottom-h*.08f,w*.25f,
                    new int[]{0xff1e2429,0xff0e1012,0xff090a0b},new float[]{0f,.55f,1f},Shader.TileMode.CLAMP));
            c.drawRoundRect(vehicle,radius,radius,paint);paint.setShader(null);
            c.drawRoundRect(vehicle,radius,radius,stroke);
            paint.setColor(0xff161719);c.drawRect(left,h*.118f,edge,h*.118f+1f,paint);

            paint.setColor(PLAYER_BLUE);c.drawRoundRect(new RectF(left,h*.030f,left+w*.0045f,h*.098f),h*.004f,h*.004f,paint);
            float brandX=left+w*.014f;
            text.setTextAlign(Paint.Align.LEFT);text.setTypeface(fusionBold);text.setTextSize(h*.040f);text.setColor(PLAYER_TEXT);
            c.drawText("Central",brandX,h*.063f,text);
            float brandW=text.measureText("Central ");
            text.setColor(0xff95cfee);c.drawText("Fusion",brandX+brandW,h*.063f,text);
            text.setTypeface(fusionRegular);text.setTextSize(h*.022f);text.setColor(PLAYER_MUTED);
            c.drawText("Áudio e navegação",brandX,h*.094f,text);

            float menuW=h*.067f,timeX=edge-menuW-w*.013f;
            text.setTextAlign(Paint.Align.RIGHT);text.setTypeface(fusionBold);text.setTextSize(h*.047f);text.setColor(PLAYER_TEXT);
            c.drawText(timeFmt.format(new Date()),timeX,h*.085f,text);
            float wifiX=timeX-text.measureText("00:00")-w*.026f;
            boolean wifiOn=apOwned;
            try { if(wifiManager!=null)wifiOn=wifiOn||wifiManager.isWifiEnabled(); } catch(Exception ignored){}
            paint.setColor(wifiOn?0xffb9c8d1:0xff555b61);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,h*.0026f));paint.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<3;i++){
                float r=h*(.010f+i*.007f);
                c.drawArc(new RectF(wifiX-r,h*.075f-r,wifiX+r,h*.075f+r),230,80,false,paint);
            }
            paint.setStyle(Paint.Style.FILL);c.drawCircle(wifiX,h*.075f,h*.0027f,paint);
            float statusX=wifiX-w*.023f;
            text.setTypeface(fusionRegular);text.setTextSize(h*.023f);text.setColor(PLAYER_MUTED);
            String status=syncLinkConnected?"SYNC conectado":"SYNC aguardando";
            c.drawText(status,statusX,h*.079f,text);
            paint.setColor(syncLinkConnected?0xff50dda6:0xff75808a);
            c.drawCircle(statusX-text.measureText(status)-h*.013f,h*.071f,h*.0055f,paint);

            // Small green audio indicator and vehicle model, independent of GPS/audio.
            float dotX=left+w*.032f,dotY=h*.176f;
            paint.setColor(localApMode()?0xff1ed760:0xff75808a);c.drawCircle(dotX,dotY,h*.017f,paint);
            paint.setColor(0xff10231a);
            c.drawCircle(dotX-h*.004f,dotY+h*.005f,h*.0045f,paint);
            c.drawRoundRect(new RectF(dotX,dotY-h*.010f,dotX+h*.0035f,dotY+h*.007f),h*.0018f,h*.0018f,paint);
            text.setTextAlign(Paint.Align.LEFT);text.setTypeface(fusionRegular);text.setTextSize(h*.025f);text.setColor(PLAYER_MUTED);
            c.drawText("Ford",right+w*.018f,h*.185f,text);
            float vehicleDotX=right+w*.018f+text.measureText("Ford")+h*.024f;
            text.setTypeface(fusionBold);text.setTextSize(h*.060f);text.setColor(PLAYER_TEXT);
            c.drawText("Fusion",right+w*.018f,h*.240f,text);
            float modelW=text.measureText("Fusion ");
            text.setTypeface(fusionRegular);text.setTextSize(h*.029f);text.setColor(PLAYER_MUTED);
            c.drawText("2014",right+w*.018f+modelW,h*.239f,text);
            paint.setColor(syncLinkConnected?0xff50dda6:0xff75808a);
            c.drawCircle(vehicleDotX,h*.177f,h*.0065f,paint);
            for(int i=0;i<buttons.length;i++)buttons[i]=null;
        }

        private void drawPanel(Canvas c, float left, float top, float right, float bottom, int h) {
            RectF rect = new RectF(left, top, right, bottom);
            paint.setColor(Color.rgb(15, 25, 36));
            c.drawRoundRect(rect, h * .017f, h * .017f, paint);
            stroke.setColor(Color.rgb(48, 82, 104));
            stroke.setStrokeWidth(Math.max(1f, h * .002f));
            c.drawRoundRect(rect, h * .017f, h * .017f, stroke);
        }

        private void drawDynamicClock(Canvas c, int w, int h) {
            paint.setColor(Color.rgb(7, 11, 15));
            c.drawRect(w * 0.020f, h * 0.095f, w * 0.275f, h * 0.250f, paint);
            c.drawRect(w * 0.025f, h * 0.292f, w * 0.280f, h * 0.345f, paint);
            c.drawRect(w * 0.875f, h * 0.010f, w * 0.945f, h * 0.060f, paint);

            text.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
            text.setColor(Color.WHITE);
            text.setTextAlign(Paint.Align.LEFT);
            text.setTextSize(h * 0.150f);
            c.drawText(timeFmt.format(new Date()), w * 0.035f, h * 0.235f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.030f);
            text.setColor(Color.rgb(220, 220, 224));
            String date = dateFmt.format(new Date());
            if (date.length() > 0) date = date.substring(0,1).toUpperCase(new Locale("pt","BR")) + date.substring(1);
            c.drawText(date, w * 0.040f, h * 0.327f, text);

            text.setTextAlign(Paint.Align.RIGHT);
            text.setTextSize(h * 0.030f);
            text.setColor(Color.WHITE);
            c.drawText(timeFmt.format(new Date()), w * 0.925f, h * 0.045f, text);
        }

        private void drawDynamicSpeed(Canvas c, int w, int h) {
            paint.setColor(Color.rgb(8, 11, 15));
            c.drawCircle(w * 0.868f, h * 0.280f, h * 0.062f, paint);

            text.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
            text.setTextAlign(Paint.Align.CENTER);
            text.setTextSize(h * 0.110f);
            text.setColor(Color.WHITE);
            c.drawText(String.valueOf(speed), w * 0.868f, h * 0.310f, text);
        }

        private void drawDynamicBattery(Canvas c, int w, int h) {
            paint.setColor(Color.rgb(16, 21, 28));
            c.drawRect(w * 0.095f, h * 0.470f, w * 0.180f, h * 0.575f, paint);

            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            text.setTextSize(h * 0.052f);
            text.setColor(Color.WHITE);
            c.drawText(battery + "%", w * 0.100f, h * 0.528f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.024f);
            text.setColor(Color.rgb(105, 230, 85));
            c.drawText(charging ? "Carregando" : "Em uso", w * 0.100f, h * 0.565f, text);
        }

        private void drawDynamicGps(Canvas c, int w, int h) {
            paint.setColor(Color.rgb(16, 21, 28));
            c.drawRect(w * 0.835f, h * 0.500f, w * 0.950f, h * 0.545f, paint);

            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.024f);
            text.setColor(Color.rgb(105, 230, 85));
            c.drawText(gpsStatus, w * 0.845f, h * 0.530f, text);
        }

        private void prepareButtons(int w, int h) {
            float top = h * 0.849f;
            float bottom = h * 0.969f;
            float[][] xs = {
                    {0.018f, 0.155f},
                    {0.165f, 0.298f},
                    {0.307f, 0.435f},
                    {0.445f, 0.568f},
                    {0.577f, 0.698f},
                    {0.707f, 0.833f},
                    {0.842f, 0.978f}
            };
            for (int i = 0; i < buttons.length; i++) {
                buttons[i] = new RectF(w * xs[i][0], top, w * xs[i][1], bottom);
            }
        }

        private void drawInternetTile(Canvas c, int w, int h) {
            RectF r = buttons[0];
            if (r == null) return;
            float radius = h * 0.020f;

            paint.setColor(Color.rgb(25, 29, 38));
            c.drawRoundRect(r, radius, radius, paint);
            stroke.setColor(Color.rgb(78, 82, 90));
            stroke.setStrokeWidth(Math.max(1f, h * 0.0015f));
            c.drawRoundRect(r, radius, radius, stroke);

            float cx = r.centerX();
            float cy = r.top + r.height() * 0.37f;
            float rr = Math.min(r.width(), r.height()) * 0.28f;

            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setColor(Color.rgb(70, 155, 255));
            stroke.setStrokeWidth(Math.max(3f, h * 0.008f));
            RectF a1 = new RectF(cx - rr, cy - rr * 0.70f, cx + rr, cy + rr * 1.30f);
            RectF a2 = new RectF(cx - rr * 0.70f, cy - rr * 0.40f, cx + rr * 0.70f, cy + rr);
            RectF a3 = new RectF(cx - rr * 0.40f, cy - rr * 0.10f, cx + rr * 0.40f, cy + rr * 0.70f);
            c.drawArc(a1, 215, 110, false, stroke);
            c.drawArc(a2, 215, 110, false, stroke);
            c.drawArc(a3, 215, 110, false, stroke);
            paint.setColor(Color.rgb(100, 210, 255));
            c.drawCircle(cx, cy + rr * 0.74f, h * 0.010f, paint);
            stroke.setStrokeCap(Paint.Cap.BUTT);

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.032f);
            text.setColor(Color.WHITE);
            c.drawText("Internet", cx, r.top + r.height() * 0.78f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.0175f);
            text.setColor(Color.rgb(190, 195, 202));
            c.drawText(currentWifiLabel(), cx, r.top + r.height() * 0.91f, text);
        }

        /** Replace the old Spotify tile visually without touching the approved background artwork. */
        /** Navigation tile using Waze when installed, with web fallback. */
        private void drawNavigatorTile(Canvas c, int w, int h) {
            RectF r = buttons[1];
            if (r == null) return;
            float radius = h * 0.020f;

            paint.setColor(Color.rgb(25, 29, 38));
            c.drawRoundRect(r, radius, radius, paint);
            stroke.setColor(Color.rgb(78, 82, 90));
            stroke.setStrokeWidth(Math.max(1f, h * 0.0015f));
            c.drawRoundRect(r, radius, radius, stroke);

            float cx = r.centerX();
            float cy = r.top + r.height() * 0.37f;
            float rr = Math.min(r.width(), r.height()) * 0.22f;

            // Lightweight navigation/compass symbol.
            paint.setColor(Color.rgb(45, 140, 235));
            c.drawCircle(cx, cy, rr, paint);
            stroke.setColor(Color.rgb(235, 245, 255));
            stroke.setStrokeWidth(Math.max(2f, rr * 0.10f));
            c.drawCircle(cx, cy, rr * 0.82f, stroke);

            Path nav = new Path();
            nav.moveTo(cx + rr * 0.12f, cy - rr * 0.62f);
            nav.lineTo(cx - rr * 0.48f, cy + rr * 0.48f);
            nav.lineTo(cx + rr * 0.04f, cy + rr * 0.22f);
            nav.lineTo(cx + rr * 0.42f, cy + rr * 0.54f);
            nav.close();
            paint.setColor(Color.WHITE);
            c.drawPath(nav, paint);

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.031f);
            text.setColor(Color.WHITE);
            c.drawText("Destino", cx, r.top + r.height() * 0.78f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.018f);
            text.setColor(Color.rgb(190, 195, 202));
            c.drawText("Waze", cx, r.top + r.height() * 0.91f, text);
        }

        private void drawSyncTile(Canvas c, int w, int h) {
            RectF r = buttons[2];
            if (r == null) return;
            float radius = h * 0.020f;

            paint.setColor(Color.rgb(25, 29, 38));
            c.drawRoundRect(r, radius, radius, paint);
            stroke.setColor(Color.rgb(78, 82, 90));
            stroke.setStrokeWidth(Math.max(1f, h * 0.0015f));
            c.drawRoundRect(r, radius, radius, stroke);

            float cx = r.centerX();
            float iconCy = r.top + r.height() * 0.38f;
            paint.setColor(Color.rgb(34, 112, 230));
            c.drawOval(new RectF(cx - r.width() * 0.25f, iconCy - r.height() * 0.22f,
                    cx + r.width() * 0.25f, iconCy + r.height() * 0.22f), paint);

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            text.setTextSize(h * 0.032f);
            text.setColor(Color.WHITE);
            c.drawText("SYNC", cx, iconCy + h * 0.010f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.035f);
            c.drawText("SYNC", cx, r.top + r.height() * 0.80f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.0175f);
            text.setColor(syncStatus.equals("Conectado") ? Color.rgb(105, 230, 85) : Color.rgb(185, 190, 198));
            c.drawText(syncStatus, cx, r.top + r.height() * 0.925f, text);
        }


        /** Música principal: NewPipe em segundo plano; segure para abrir o Chrome. */
        private void drawChromeTile(Canvas c, int w, int h) {
            RectF r = buttons[4];
            if (r == null) return;
            float radius = h * 0.020f;

            paint.setColor(Color.rgb(25, 29, 38));
            c.drawRoundRect(r, radius, radius, paint);
            stroke.setColor(Color.rgb(78, 82, 90));
            stroke.setStrokeWidth(Math.max(1f, h * 0.0015f));
            c.drawRoundRect(r, radius, radius, stroke);

            float cx = r.centerX();
            float cy = r.top + r.height() * 0.36f;
            float iw = r.width() * 0.43f;
            float ih = r.height() * 0.29f;

            // Spotify visual: playback runs on the iPhone and audio goes to Ford SYNC.
            float sr = Math.min(iw, ih) * 0.58f;
            paint.setColor(Color.rgb(30, 215, 96));
            c.drawCircle(cx, cy, sr, paint);
            stroke.setColor(Color.rgb(8, 18, 12));
            stroke.setStrokeWidth(Math.max(2f, h * 0.006f));
            stroke.setStrokeCap(Paint.Cap.ROUND);
            RectF wave1 = new RectF(cx - sr * 0.62f, cy - sr * 0.35f,
                    cx + sr * 0.62f, cy + sr * 0.25f);
            RectF wave2 = new RectF(cx - sr * 0.52f, cy - sr * 0.10f,
                    cx + sr * 0.52f, cy + sr * 0.38f);
            RectF wave3 = new RectF(cx - sr * 0.42f, cy + sr * 0.10f,
                    cx + sr * 0.42f, cy + sr * 0.48f);
            c.drawArc(wave1, 205, 130, false, stroke);
            c.drawArc(wave2, 205, 130, false, stroke);
            c.drawArc(wave3, 205, 130, false, stroke);
            stroke.setStrokeCap(Paint.Cap.BUTT);

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.034f);
            text.setColor(Color.WHITE);
            c.drawText("Spotify", cx, r.top + r.height() * 0.78f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.0175f);
            text.setColor(Color.rgb(190, 195, 202));
            c.drawText(localApMode() ? "iPhone • AirPlay" : isSyncAudioConnected() ? "iPhone • SYNC" : "iPhone • Bluetooth", cx, r.top + r.height() * 0.91f, text);
        }

        /** Quick microphone/voice-command tile. */
        private void drawCommandsTile(Canvas c, int w, int h) {
            RectF r = buttons[5];
            if (r == null) return;
            float radius = h * 0.020f;

            paint.setColor(Color.rgb(25, 29, 38));
            c.drawRoundRect(r, radius, radius, paint);
            stroke.setColor(Color.rgb(78, 82, 90));
            stroke.setStrokeWidth(Math.max(1f, h * 0.0015f));
            c.drawRoundRect(r, radius, radius, stroke);

            float cx = r.centerX();
            float cy = r.top + r.height() * 0.35f;
            float micW = r.width() * 0.14f;
            float micH = r.height() * 0.27f;

            paint.setColor(Color.rgb(75, 165, 255));
            c.drawRoundRect(new RectF(cx - micW, cy - micH, cx + micW, cy + micH),
                    micW, micW, paint);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(Math.max(2f, h * 0.006f));
            stroke.setColor(Color.WHITE);
            c.drawArc(new RectF(cx - micW * 1.7f, cy - micH * 0.25f,
                    cx + micW * 1.7f, cy + micH * 1.45f), 0, 180, false, stroke);
            c.drawLine(cx, cy + micH * 1.15f, cx, cy + micH * 1.65f, stroke);
            c.drawLine(cx - micW * 0.9f, cy + micH * 1.65f, cx + micW * 0.9f, cy + micH * 1.65f, stroke);

            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.030f);
            text.setColor(Color.WHITE);
            c.drawText("Ford Voice", cx, r.top + r.height() * 0.78f, text);

            text.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            text.setTextSize(h * 0.018f);
            text.setColor(Color.rgb(190, 195, 202));
            c.drawText("Assistente", cx, r.top + r.height() * 0.91f, text);
        }

        private void drawCarAnimation(Canvas c, int w, int h) {
            // Very subtle idle glow so the car feels alive without continuously taxing this old tablet.
            if (idleGlow && animationMode == 0) {
                paint.setColor(Color.argb(18, 120, 175, 255));
                c.drawOval(new RectF(w * 0.285f, h * 0.305f, w * 0.765f, h * 0.650f), paint);
            }

            if (!animationLightsOn) return;

            if (animationMode == 1) {
                // Headlight flash: white/blue soft glows positioned over the visible Fusion headlights.
                paint.setColor(Color.argb(175, 235, 247, 255));
                c.drawOval(new RectF(w * 0.425f, h * 0.425f, w * 0.555f, h * 0.505f), paint);
                paint.setColor(Color.argb(105, 205, 230, 255));
                c.drawOval(new RectF(w * 0.255f, h * 0.420f, w * 0.320f, h * 0.495f), paint);
            } else if (animationMode == 2) {
                // Hazard flash: amber glows on both front lamp areas.
                paint.setColor(Color.argb(195, 255, 155, 35));
                c.drawOval(new RectF(w * 0.515f, h * 0.420f, w * 0.555f, h * 0.490f), paint);
                c.drawOval(new RectF(w * 0.255f, h * 0.423f, w * 0.292f, h * 0.488f), paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                touchDownAt = System.currentTimeMillis();
                touchDownButton = findButtonAt(event.getX(), event.getY());
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                int button = findButtonAt(event.getX(), event.getY());
                long held = System.currentTimeMillis() - touchDownAt;
                if (button >= 0 && button == touchDownButton) {
                    // Segure Spotify para usar NewPipe como alternativa.
                    // Segure Aplicativos para Configurações.
                    if (button == 4 && held >= 650) {
                        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                                .putString(PREF_LAST_MEDIA, "newpipe").apply();
                        installOrLaunchNewPipe(null);
                    } else if (button == 6 && held >= 650) {
                        startActivity(new Intent(Settings.ACTION_SETTINGS));
                    } else {
                        handleButton(button);
                    }
                }
                touchDownButton = -1;
                return true;
            }
            return true;
        }

        private int findButtonAt(float x, float y) {
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i] != null && buttons[i].contains(x, y)) return i;
            }
            return -1;
        }

        private void handleButton(int index) {
            switch (index) {
                case 0:
                    openWifiNetworks();
                    break;
                case 1:
                    launchNavigator();
                    break;
                case 2:
                    autoConnectSync(true);
                    break;
                case 3:
                    startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                    break;
                case 4:
                    resumeChromeOnNextReturn = false;
                    showSpotifyIPhoneSyncDialog();
                    break;
                case 5:
                    startVoiceCommand();
                    break;
                case 6:
                    startActivity(new Intent(MainActivity.this, AppsActivity.class));
                    break;
            }
        }
    }
}

