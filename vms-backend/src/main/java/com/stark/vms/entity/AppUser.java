package com.stark.vms.entity;
import jakarta.persistence.*;
@Entity @Table(name = "app_users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(name = "display_name", nullable = false, length = 120) private String displayName = "";
    @Column(name = "document_notifications", nullable = false) private boolean documentNotifications = true;
    @Column(name = "maintenance_notifications", nullable = false) private boolean maintenanceNotifications = true;
    @Column(name = "system_notifications", nullable = false) private boolean systemNotifications = true;
    protected AppUser() {}
    public AppUser(String email, String passwordHash) { this.email = email; this.passwordHash = passwordHash; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public boolean isDocumentNotifications() { return documentNotifications; }
    public void setDocumentNotifications(boolean documentNotifications) { this.documentNotifications = documentNotifications; }
    public boolean isMaintenanceNotifications() { return maintenanceNotifications; }
    public void setMaintenanceNotifications(boolean maintenanceNotifications) { this.maintenanceNotifications = maintenanceNotifications; }
    public boolean isSystemNotifications() { return systemNotifications; }
    public void setSystemNotifications(boolean systemNotifications) { this.systemNotifications = systemNotifications; }
}
