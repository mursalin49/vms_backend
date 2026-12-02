package com.stark.vms.service;

import com.stark.vms.entity.AppNotification;
import com.stark.vms.entity.AppUser;
import com.stark.vms.entity.DocumentType;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.entity.VehicleDocument;
import com.stark.vms.exception.NotFoundException;
import com.stark.vms.payload.VehicleDocumentResponse;
import com.stark.vms.repository.AppUserRepository;
import com.stark.vms.repository.NotificationRepository;
import com.stark.vms.repository.VehicleDocumentRepository;
import com.stark.vms.repository.VehicleRepository;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final List<String> ALLOWED_TYPES =
            List.of("application/pdf", "image/jpeg", "image/png", "image/webp");

    private final VehicleRepository vehicles;
    private final VehicleDocumentRepository documents;
    private final NotificationRepository notifications;
    private final AppUserRepository users;
    private final ObjectStorage storage;

    public DocumentService(VehicleRepository vehicles, VehicleDocumentRepository documents,
                           NotificationRepository notifications, AppUserRepository users,
                           ObjectStorage storage) {
        this.vehicles = vehicles;
        this.documents = documents;
        this.notifications = notifications;
        this.users = users;
        this.storage = storage;
    }

    @Transactional
    public VehicleDocumentResponse upload(Long vehicleId, DocumentType type, LocalDate expiryDate, MultipartFile file) {
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("Vehicle not found: " + vehicleId));
        if (type == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document type is required");
        if (expiryDate == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry date is required");
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A document file is required");
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Document file must not exceed 10 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF, JPEG, PNG and WebP files are supported");
        }

        String filename = safeFilename(file.getOriginalFilename());
        String key = "vehicle-documents/" + vehicleId + "/" + UUID.randomUUID();
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read uploaded document", e);
        }
        storage.upload(key, content);

        VehicleDocument document = new VehicleDocument();
        document.setVehicle(vehicle);
        document.setDocumentType(type);
        document.setOriginalFilename(filename);
        document.setContentType(contentType);
        document.setFileKey(key);
        document.setExpiryDate(expiryDate);
        try {
            document = documents.save(document);
            if (users.findAll().stream().anyMatch(AppUser::isDocumentNotifications)) {
                notifications.save(new AppNotification("DOCUMENT", "Document uploaded",
                        filename + " added for " + vehicle.getVehicleNumber(),
                        "/api/vehicles/" + vehicleId + "/documents"));
            }
            return VehicleDocumentResponse.from(document, downloadUrl(document));
        } catch (RuntimeException e) {
            try {
                storage.delete(key);
            } catch (RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> list(Long vehicleId, boolean expiringOnly) {
        List<VehicleDocument> records;
        if (vehicleId != null) {
            if (!vehicles.existsById(vehicleId)) throw new NotFoundException("Vehicle not found: " + vehicleId);
            records = documents.findByVehicle_IdOrderByExpiryDateAsc(vehicleId);
        } else if (expiringOnly) {
            records = documents.findByExpiryDateLessThanEqualOrderByExpiryDateAsc(LocalDate.now().plusDays(30));
        } else {
            records = documents.findAllByOrderByExpiryDateAsc();
        }
        return records.stream().map(document ->
                VehicleDocumentResponse.from(document, downloadUrl(document))).toList();
    }

    @Transactional
    public void delete(Long id) {
        VehicleDocument document = documents.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));
        storage.delete(document.getFileKey());
        documents.delete(document);
    }

    @Transactional(readOnly = true)
    public DocumentFile download(Long id) {
        VehicleDocument document = documents.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));
        return new DocumentFile(storage.download(document.getFileKey()),
                document.getOriginalFilename(), document.getContentType());
    }

    private String downloadUrl(VehicleDocument document) {
        return "/api/documents/" + document.getId() + "/file";
    }

    private String safeFilename(String originalFilename) {
        String candidate = originalFilename == null ? "document" : originalFilename.replace('\\', '/');
        String filename = candidate.substring(candidate.lastIndexOf('/') + 1).trim();
        if (filename.isBlank()) return "document";
        return filename.length() > 255 ? filename.substring(filename.length() - 255) : filename;
    }

    public record DocumentFile(Resource resource, String filename, String contentType) {}
}
