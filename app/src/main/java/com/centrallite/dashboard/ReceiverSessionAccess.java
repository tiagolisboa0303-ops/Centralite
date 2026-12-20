package com.centrallite.dashboard;

import android.service.notification.NotificationListenerService;

/**
 * User-authorized entry point for MediaSessionManager on Android 5.1.
 * We do not inspect notification contents; the dashboard selects only the
 * configured AirPlay receiver's active media controller.
 */
public class ReceiverSessionAccess extends NotificationListenerService { }
