package com.stark.vms.payload;

import com.stark.vms.entity.AppUser;

public record ProfileResponse(String displayName, String email, String role) {
    public static ProfileResponse from(AppUser user) {
        return new ProfileResponse(user.getDisplayName(), user.getEmail(), "ADMIN");
    }
}
