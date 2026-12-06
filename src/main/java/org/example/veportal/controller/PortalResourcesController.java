package org.example.veportal.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.example.veportal.config.AppProperties;
import org.example.veportal.dto.ApiResponse;
import org.example.veportal.dto.response.PortalResourceResponse;
import org.example.veportal.entity.PortalResource;
import org.example.veportal.exception.BusinessException;
import org.example.veportal.exception.NotFoundException;
import org.example.veportal.repository.PortalResourceRepository;
import org.example.veportal.security.AuthenticatedUserProvider;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resources")
@PreAuthorize("hasAnyRole('FACULTY_COORDINATOR','ADMIN','GROUP_MENTOR','TA')")
public class PortalResourcesController {
    private final PortalResourceRepository repository;
    private final AuthenticatedUserProvider users;
    private final Path storage;

    public PortalResourcesController(PortalResourceRepository repository, AuthenticatedUserProvider users, AppProperties properties) {
        this.repository = repository; this.users = users;
        this.storage = Path.of(properties.storage().materialsDir()).toAbsolutePath().normalize().resolve("portal-resources");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PortalResourceResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(repository.findAllByOrderByCategoryAscCreatedAtDescIdDesc().stream().map(this::toResponse).toList(), "Portal resources retrieved"));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('FACULTY_COORDINATOR','ADMIN','GROUP_MENTOR','TA')")
    public ResponseEntity<ApiResponse<PortalResourceResponse>> create(@RequestParam String title,
            @RequestParam(defaultValue = "RESOURCE") String category,
            @RequestParam(defaultValue = "LINK") String resourceType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String externalUrl,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isBlank()) throw new BusinessException("Resource title is required");
        String cleanCategory = normalise(category, "RESOURCE", "BEST_PRACTICE");
        if ("BEST_PRACTICE".equals(cleanCategory) && !users.currentUser().getRole().isCoordinator()) throw new BusinessException("Only the Faculty Coordinator can add Best Practices");
        PortalResource resource = new PortalResource(); resource.setTitle(cleanTitle);
        resource.setCategory(cleanCategory);
        resource.setResourceType(normalise(resourceType, "LINK", "VIDEO", "AUDIO", "BOOK", "PDF"));
        resource.setDescription(description == null ? "" : description.trim()); resource.setExternalUrl(externalUrl == null ? null : externalUrl.trim()); resource.setUploadedBy(users.currentUser());
        if (file != null && !file.isEmpty()) {
            String original = file.getOriginalFilename() == null ? "resource" : Path.of(file.getOriginalFilename()).getFileName().toString();
            String lower = original.toLowerCase(Locale.ROOT);
            if (!(lower.endsWith(".pdf") || lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".m4a") || lower.endsWith(".epub") || lower.endsWith(".mobi") || lower.endsWith(".azw") || lower.endsWith(".azw3") || lower.endsWith(".fb2") || lower.endsWith(".txt") || lower.endsWith(".rtf") || lower.endsWith(".odt") || lower.endsWith(".doc") || lower.endsWith(".docx"))) throw new BusinessException("Unsupported resource file type");
            String key = UUID.randomUUID() + (lower.contains(".") ? lower.substring(lower.lastIndexOf('.')) : "");
            try { Files.createDirectories(storage); Files.copy(file.getInputStream(), storage.resolve(key), StandardCopyOption.REPLACE_EXISTING); } catch (IOException ex) { throw new BusinessException("Unable to store resource file"); }
            resource.setFileName(original); resource.setStorageKey(key); resource.setContentType(file.getContentType());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(toResponse(repository.save(resource)), "Portal resource created"));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        PortalResource resource = repository.findById(id).orElseThrow(() -> NotFoundException.resource("Resource", id));
        if (resource.getStorageKey() == null) return ResponseEntity.notFound().build();
        Path path = storage.resolve(resource.getStorageKey()).normalize(); if (!path.startsWith(storage)) throw new BusinessException("Invalid resource file");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFileName().replace("\"", "") + "\"").contentType(MediaType.parseMediaType(resource.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : resource.getContentType())).body(new FileSystemResource(path));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('FACULTY_COORDINATOR','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        PortalResource resource = repository.findById(id).orElseThrow(() -> NotFoundException.resource("Resource", id));
        if (resource.getStorageKey() != null) try { Files.deleteIfExists(storage.resolve(resource.getStorageKey()).normalize()); } catch (IOException ignored) { }
        repository.delete(resource); return ResponseEntity.ok(ApiResponse.success(null, "Portal resource removed"));
    }

    private PortalResourceResponse toResponse(PortalResource value) { return new PortalResourceResponse(value.getId(), value.getTitle(), value.getCategory(), value.getResourceType(), value.getDescription(), value.getExternalUrl(), value.getFileName(), value.getContentType(), value.getStorageKey() == null ? null : "/resources/" + value.getId() + "/download"); }
    private String normalise(String value, String... allowed) { String upper = value == null ? "" : value.trim().toUpperCase(Locale.ROOT); for (String item : allowed) if (item.equals(upper)) return upper; throw new BusinessException("Invalid resource category or type"); }
}
