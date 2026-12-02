package com.stark.vms.controller;

import com.stark.vms.entity.DocumentType;
import com.stark.vms.payload.VehicleDocumentResponse;
import com.stark.vms.service.DocumentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {
    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping(value = "/vehicles/{vehicleId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleDocumentResponse upload(
            @PathVariable Long vehicleId,
            @RequestParam DocumentType type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam MultipartFile file) {
        return service.upload(vehicleId, type, expiryDate, file);
    }

    @GetMapping("/vehicles/{vehicleId}/documents")
    public List<VehicleDocumentResponse> byVehicle(@PathVariable Long vehicleId) {
        return service.list(vehicleId, false);
    }

    @GetMapping("/documents")
    public List<VehicleDocumentResponse> list(@RequestParam(defaultValue = "false") boolean expiringOnly) {
        return service.list(null, expiringOnly);
    }

    @GetMapping("/documents/{id}/file")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        DocumentService.DocumentFile document = service.download(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(document.filename(), StandardCharsets.UTF_8).build().toString())
                .body(document.resource());
    }

    @DeleteMapping("/documents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
