package com.stark.vms.payload;

import com.stark.vms.entity.DocumentType;
import com.stark.vms.entity.VehicleDocument;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record VehicleDocumentResponse(Long id, Long vehicleId, String vehicleNumber,
                                      DocumentType documentType, String originalFilename,
                                      String contentType, LocalDate expiryDate, String status,
                                      long daysUntilExpiry, String downloadUrl) {
    public static VehicleDocumentResponse from(VehicleDocument document, String downloadUrl) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), document.getExpiryDate());
        String status = days < 0 ? "EXPIRED" : days <= 30 ? "EXPIRING_SOON" : "VALID";
        return new VehicleDocumentResponse(document.getId(), document.getVehicle().getId(),
                document.getVehicle().getVehicleNumber(), document.getDocumentType(),
                document.getOriginalFilename(), document.getContentType(), document.getExpiryDate(),
                status, days, downloadUrl);
    }
}
