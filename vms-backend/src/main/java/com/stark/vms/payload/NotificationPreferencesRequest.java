package com.stark.vms.payload;

public record NotificationPreferencesRequest(boolean documentNotifications,
                                             boolean maintenanceNotifications,
                                             boolean systemNotifications) {}
