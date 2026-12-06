package org.example.veportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "portal_resources")
public class PortalResource extends BaseEntity {
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, length = 30)
    private String category;
    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;
    @Column(length = 1000)
    private String description;
    @Column(name = "external_url", length = 1000)
    private String externalUrl;
    @Column(name = "file_name", length = 255)
    private String fileName;
    @Column(name = "storage_key", length = 255)
    private String storageKey;
    @Column(name = "content_type", length = 150)
    private String contentType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id")
    private UserAccount uploadedBy;

    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }
    public String getCategory() { return category; }
    public void setCategory(String value) { category = value; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String value) { resourceType = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public String getExternalUrl() { return externalUrl; }
    public void setExternalUrl(String value) { externalUrl = value; }
    public String getFileName() { return fileName; }
    public void setFileName(String value) { fileName = value; }
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String value) { storageKey = value; }
    public String getContentType() { return contentType; }
    public void setContentType(String value) { contentType = value; }
    public UserAccount getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(UserAccount value) { uploadedBy = value; }
}
