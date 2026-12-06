package org.example.veportal.dto.response;

public record PortalResourceResponse(Long id, String title, String category, String resourceType,
                                     String description, String externalUrl, String fileName,
                                     String contentType, String downloadUrl) { }
