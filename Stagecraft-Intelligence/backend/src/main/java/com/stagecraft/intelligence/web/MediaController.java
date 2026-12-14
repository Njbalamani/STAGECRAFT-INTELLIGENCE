package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.MediaAsset;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MediaCategory;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.MediaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Tag(name = "Media Assets")
@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @GetMapping
    public List<MediaAsset> list(@RequestParam(required = false) MediaCategory category,
                                 @RequestParam(required = false) String search) {
        return mediaService.list(category, search);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER','CREW','SAFETY_OFFICER')")
    public MediaAsset upload(@RequestParam("file") MultipartFile file,
                             @RequestParam(required = false) MediaCategory category,
                             @RequestParam(required = false) String entityType,
                             @RequestParam(required = false) UUID entityId,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false) String tags,
                             @AuthenticationPrincipal JwtPrincipal principal) throws IOException {
        return mediaService.upload(file, category, entityType, entityId, description, tags, principal.email());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        MediaService.MediaDownload download = mediaService.download(id);
        MediaAsset asset = download.asset();
        ContentDisposition disposition = ContentDisposition
                .builder(isInline(asset.getContentType()) ? "inline" : "attachment")
                .filename(asset.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .contentLength(asset.getSize() == null ? 0 : asset.getSize())
                .body(download.resource());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public void delete(@PathVariable UUID id) {
        mediaService.delete(id);
    }

    private boolean isInline(String contentType) {
        return contentType != null && (contentType.startsWith("image/")
                || contentType.startsWith("video/")
                || contentType.startsWith("audio/")
                || contentType.equals("application/pdf")
                || contentType.contains("gltf"));
    }
}
