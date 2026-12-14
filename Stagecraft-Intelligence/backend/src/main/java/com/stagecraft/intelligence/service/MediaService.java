package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.MediaAsset;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MediaCategory;
import com.stagecraft.intelligence.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg", "webp", "svg", "gltf", "glb", "pdf", "txt", "md",
            "mp3", "wav", "mp4", "webm", "json");

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png", "image/jpeg", "image/webp", "image/svg+xml",
            "model/gltf+json", "model/gltf-binary", "application/octet-stream",
            "application/pdf", "text/plain", "text/markdown",
            "audio/mpeg", "audio/wav", "audio/x-wav", "video/mp4", "video/webm",
            "application/json");

    private final MediaAssetRepository mediaRepository;

    @Value("${app.storage.root:../storage}")
    private String storageRoot;

    @Transactional(readOnly = true)
    public List<MediaAsset> list(MediaCategory category, String search) {
        if (search != null && !search.isBlank()) {
            return mediaRepository.findByOriginalNameContainingIgnoreCaseOrderByCreatedAtDesc(search.trim());
        }
        if (category != null) {
            return mediaRepository.findByCategoryOrderByCreatedAtDesc(category);
        }
        return mediaRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    @Audited(action = "UPLOAD_MEDIA", entityType = "MediaAsset")
    public MediaAsset upload(MultipartFile file, MediaCategory category, String entityType, UUID entityId,
                             String description, String tags, String uploadedBy) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        String originalName = sanitize(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new DomainConflictException("File extension ." + extension + " is not permitted");
        }
        String contentType = file.getContentType() == null
                ? "application/octet-stream" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new DomainConflictException("Content type " + contentType + " is not permitted");
        }
        if (file.getSize() > 60L * 1024 * 1024) {
            throw new DomainConflictException("File exceeds the 60 MB limit");
        }

        String tenantId = TenantContext.requireTenantId();
        MediaCategory resolvedCategory = category == null ? categoryOf(contentType) : category;
        String storedName = UUID.randomUUID() + "." + extension;
        Path root = Paths.get(storageRoot).toAbsolutePath().normalize();
        Path directory = root.resolve(tenantId).resolve(resolvedCategory.name().toLowerCase(Locale.ROOT)).normalize();
        if (!directory.startsWith(root)) {
            throw new DomainConflictException("Invalid storage path");
        }
        Files.createDirectories(directory);
        Path target = directory.resolve(storedName).normalize();
        if (!target.startsWith(root)) {
            throw new DomainConflictException("Invalid storage path");
        }
        String checksum = checksum(file);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        MediaAsset asset = new MediaAsset();
        asset.setFileName(storedName);
        asset.setOriginalName(originalName);
        asset.setContentType(contentType);
        asset.setSize(file.getSize());
        asset.setStorageKey(root.relativize(target).toString().replace('\\', '/'));
        asset.setCategory(resolvedCategory);
        asset.setEntityType(entityType);
        asset.setEntityId(entityId);
        asset.setUploadedBy(uploadedBy);
        asset.setChecksum(checksum);
        asset.setScanStatus("BASIC_VALIDATION_ONLY");
        asset.setDescription(description);
        asset.setTags(tags);
        return mediaRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public MediaDownload download(UUID id) {
        MediaAsset asset = mediaRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Media asset", id));
        Path root = Paths.get(storageRoot).toAbsolutePath().normalize();
        Path path = root.resolve(asset.getStorageKey()).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) {
            throw new NotFoundException("Stored file is no longer available");
        }
        return new MediaDownload(asset, new FileSystemResource(path));
    }

    @Transactional
    @Audited(action = "DELETE_MEDIA", entityType = "MediaAsset")
    public void delete(UUID id) {
        MediaAsset asset = mediaRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Media asset", id));
        try {
            Path root = Paths.get(storageRoot).toAbsolutePath().normalize();
            Files.deleteIfExists(root.resolve(asset.getStorageKey()).normalize());
        } catch (IOException ex) {
            log.warn("Unable to remove stored media file {}: {}", asset.getStorageKey(), ex.getMessage());
        }
        mediaRepository.delete(asset);
    }

    public record MediaDownload(MediaAsset asset, Resource resource) {
    }

    private String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "upload";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_").replaceAll("\\.\\.", "_").trim();
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private MediaCategory categoryOf(String contentType) {
        if (contentType.startsWith("image/")) {
            return MediaCategory.IMAGE;
        }
        if (contentType.startsWith("audio/")) {
            return MediaCategory.AUDIO;
        }
        if (contentType.startsWith("video/")) {
            return MediaCategory.VIDEO;
        }
        if (contentType.contains("gltf") || contentType.contains("octet-stream")) {
            return MediaCategory.MODEL;
        }
        if (contentType.startsWith("text/") || contentType.equals("application/pdf")) {
            return MediaCategory.DOCUMENT;
        }
        return MediaCategory.OTHER;
    }

    private String checksum(MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream();
             DigestInputStream digestInput = new DigestInputStream(in, MessageDigest.getInstance("SHA-256"))) {
            byte[] buffer = new byte[8192];
            while (digestInput.read(buffer) != -1) {
                // consume stream to compute digest
            }
            return HexFormat.of().formatHex(digestInput.getMessageDigest().digest());
        } catch (Exception ex) {
            return null;
        }
    }
}
