package com.stark.vms.payload;

import com.stark.vms.entity.AppUser;

public record NotificationPreferencesResponse(boolean documentNotifications,
                                              boolean maintenanceNotifications,
                                              boolean systemNotifications) {
    public static NotificationPreferencesResponse from(AppUser user) {
        return new NotificationPreferencesResponse(user.isDocumentNotifications(),
                user.isMaintenanceNotifications(), user.isSystemNotifications());
    }
}
