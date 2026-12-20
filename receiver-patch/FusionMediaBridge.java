package patch;

import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Android 5/API 21 media session for the existing iMirror audio service.
 *  All metadata and transport operations use the receiver's own AirPlay state.
 *  No audio capture, network requests, or independent audio player.
 *  GPL-3.0: integration patch for the GPL-3.0 iMirror Android 5 v16 port.
 */
public final class FusionMediaBridge extends MediaSession.Callback implements Runnable {
    private static final String TAG = "FusionMediaBridge";
    private static FusionMediaBridge instance;
    private final Service service;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final MediaSession session;
    private Object lastInfo;
    private boolean active, playing, closed;
    private int pollsWithoutInfo;
    private boolean loggedError;
    private static final long ACTIONS = PlaybackState.ACTION_PLAY |
            PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE |
            PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS;

    private FusionMediaBridge(Service service) {
        this.service = service;
        session = new MediaSession(service, "FusionAirPlay");
        session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS |
                MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
        session.setCallback(this, handler);
        session.setActive(false);
        handler.post(this);
    }

    public static void attach(Service service) {
        try {
            if (instance != null) instance.close();
            instance = new FusionMediaBridge(service);
            Log.i(TAG, "Media bridge ready");
        } catch (Throwable e) { Log.e(TAG, "Media bridge unavailable", e); }
    }
    public static void detach(Service service) {
        try {
            if (instance != null && instance.service == service) {
                instance.close();
                instance = null;
            }
        } catch (Throwable e) { Log.e(TAG, "Media bridge cleanup", e); }
    }
    private void close() {
        closed = true;
        handler.removeCallbacks(this);
        session.setActive(false);
        session.release();
        lastInfo = null;
    }

    private static Object readField(Object obj, String name) throws Exception {
        if (obj == null) return null;
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(obj);
    }
    private static Object call(Object obj, String name) throws Exception {
        if (obj == null) return null;
        return obj.getClass().getMethod(name).invoke(obj);
    }
    private Object readInfo() throws Exception {
        Object flow = call(service, "getNowPlaying");
        if (flow == null) return null;
        // Invoke via the public interface: internal StateFlow implementations may be non-public.
        Method getValue = Class.forName("kotlinx.coroutines.flow.StateFlow").getMethod("getValue");
        return getValue.invoke(flow);
    }
    private String stringValue(Object info, String getter) throws Exception {
        Object value = call(info, getter);
        return value instanceof String ? (String) value : "";
    }
    private static Bitmap boundedArtwork(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > 4 * 1024 * 1024) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;
        int sample = 1;
        while (Math.max(opts.outWidth, opts.outHeight) / sample > 512) sample *= 2;
        opts.inSampleSize = sample;
        opts.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
    }
    private MediaMetadata makeMetadata(Object info) throws Exception {
        String title = stringValue(info, "getTitle");
        String artist = stringValue(info, "getArtist");
        String album = stringValue(info, "getAlbum");
        if (title.isEmpty()) title = "Áudio do iPhone";
        if (artist.isEmpty()) artist = stringValue(info, "getSenderName");
        MediaMetadata.Builder b = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, album);
        Object bytes = call(info, "getArtwork");
        if (bytes instanceof byte[]) {
            Bitmap artwork = boundedArtwork((byte[]) bytes);
            if (artwork != null) {
                b.putBitmap(MediaMetadata.METADATA_KEY_ART, artwork);
            }
        }
        // v16 does not expose duration or position; do not manufacture them.
        return b.build();
    }
    private boolean receiverStreaming() throws Exception {
        Object ar = readField(service, "airPlayReceiver");
        if (ar == null) return false;
        // v16 intentionally retains NowPlayingInfo on audio-only TEARDOWN (pause).
        // Its stream server reference, unlike the patched audioPlaying flag, clears then.
        for (String field : new String[]{"audioServer", "bufferedAudioServer", "audioSocket"}) {
            try { if (readField(ar, field) != null) return true; }
            catch (NoSuchFieldException ignored) { }
        }
        return false;
    }
    private void setState(boolean streaming) {
        playing = streaming;
        session.setPlaybackState(new PlaybackState.Builder()
                .setActions(ACTIONS)
                .setState(streaming ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                        PlaybackState.PLAYBACK_POSITION_UNKNOWN, streaming ? 1f : 0f,
                        SystemClock.elapsedRealtime()).build());
    }
    private void clearPlayback() {
        if (!active && lastInfo == null) return;
        session.setPlaybackState(new PlaybackState.Builder()
                .setState(PlaybackState.STATE_STOPPED, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 0f)
                .build());
        session.setMetadata(null);
        session.setActive(false);
        active = false;
        playing = false;
        lastInfo = null;
    }
    @Override public void run() {
        if (closed) return;
        try {
            Object info = readInfo();
            if (info == null) {
                if (++pollsWithoutInfo >= 2) clearPlayback();
            } else {
                pollsWithoutInfo = 0;
                boolean streaming = receiverStreaming();
                if (!active || !info.equals(lastInfo)) {
                    session.setMetadata(makeMetadata(info));
                    lastInfo = info;
                }
                if (!active || playing != streaming) setState(streaming);
                if (!active) {
                    session.setActive(true);
                    active = true;
                    Log.i(TAG, "AirPlay audio media session active");
                }
            }
            loggedError = false;
        } catch (Throwable e) {
            if (!loggedError) Log.e(TAG, "Unable to read receiver audio state", e);
            loggedError = true;
            try { clearPlayback(); } catch (Throwable ignored) { }
        } finally {
            if (!closed) handler.postDelayed(this, 700L);
        }
    }

    private void command(String command) {
        if (!active || closed) return;
        try {
            service.getClass().getMethod("sendAirPlayRemoteCommand", String.class)
                    .invoke(service, command);
        } catch (Throwable e) { Log.e(TAG, "Receiver command failed", e); }
    }
    @Override public void onPlay() { if (!playing) command("playpause"); }
    @Override public void onPause() { if (playing) command("playpause"); }
    @Override public void onSkipToNext() { command("nextitem"); }
    @Override public void onSkipToPrevious() { command("previtem"); }
    @Override public boolean onMediaButtonEvent(Intent intent) {
        if (intent == null || !Intent.ACTION_MEDIA_BUTTON.equals(intent.getAction())) return false;
        KeyEvent e = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
        if (e == null || !active) return false;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_PLAY:
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_NEXT:
            case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.KEYCODE_MEDIA_PLAY: onPlay(); break;
                        case KeyEvent.KEYCODE_MEDIA_PAUSE: onPause(); break;
                        case KeyEvent.KEYCODE_MEDIA_NEXT:
                        case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: onSkipToNext(); break;
                        case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                        case KeyEvent.KEYCODE_MEDIA_REWIND: onSkipToPrevious(); break;
                        default: command("playpause"); break;
                    }
                }
                return true;
            default: return super.onMediaButtonEvent(intent);
        }
    }
}
