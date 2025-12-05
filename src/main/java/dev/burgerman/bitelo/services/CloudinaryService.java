package dev.burgerman.bitelo.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.BadRequestException;
import dev.burgerman.bitelo.model.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {
    private final Cloudinary cloudinary;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp");
    private static final String FOLDER_NAME = "profile-pictures";

    private String uploadProfilePicture(byte[] fileBytes, String contentType, UUID userId) {
        try {
            validateFile(fileBytes, contentType);
            String publicId = generatePublicId(userId);

            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = (Map<String, Object>) cloudinary.uploader().upload(
                    fileBytes,
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "folder", FOLDER_NAME,
                            "resource_type", "image",
                            "overwrite", true,
                            "width", 500,
                            "height", 500,
                            "crop", "fill",
                            "gravity", "auto:subject",
                            "quality", "auto:good",
                            "fetch_format", "auto"));

            return (String) uploadResult.get("secure_url");
        } catch (IOException e) {
            throw new DomainException("Failed to upload image", DomainErrorType.IMAGE_UPLOAD_FAILED);
        }
    }

    private String uploadThumbnail(byte[] fileBytes, String contentType, UUID userId) {
        try {
            validateFile(fileBytes, contentType);
            String publicId = generatePublicId(userId) + "_thumb";

            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = (Map<String, Object>) cloudinary.uploader().upload(
                    fileBytes,
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "folder", FOLDER_NAME,
                            "resource_type", "image",
                            "overwrite", true,
                            "width", 150,
                            "height", 150,
                            "crop", "thumb",
                            "gravity", "auto:subject",
                            "quality", "auto:good",
                            "fetch_format", "auto"));

            String thumbnailUrl = (String) uploadResult.get("secure_url");
            log.info("Thumbnail uploaded successfully for user {}: {}", userId, thumbnailUrl);
            return thumbnailUrl;

        } catch (BadRequestException e) {
            log.error("Validation error for user {}: {}", userId, e.getMessage());
            throw e;
        } catch (IOException e) {
            log.error("Failed to upload thumbnail for user {}", userId, e);
            throw new DomainException("Failed to upload thumbnail: " + e.getMessage(),
                    DomainErrorType.IMAGE_UPLOAD_FAILED);
        }
    }

    public Map<String, String> uploadProfileWithThumbnail(byte[] fileBytes, String contentType, UUID userId) {
        String profileUrl = uploadProfilePicture(fileBytes, contentType, userId);
        String thumbnailUrl = uploadThumbnail(fileBytes, contentType, userId);
        return Map.of(
                "profilePictureUrl", profileUrl,
                "thumbnailUrl", thumbnailUrl);
    }

    private void deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            log.warn("Attempted to delete null or empty image URL");
            return;
        }

        try {
            String publicId = extractPublicId(imageUrl);

            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.emptyMap());

            String resultStatus = (String) result.get("result");
            if ("ok".equals(resultStatus)) {
                log.info("Image deleted successfully: {}", publicId);
            } else {
                log.warn("Image deletion returned status '{}' for publicId: {}", resultStatus, publicId);
            }

        } catch (BadRequestException e) {
            log.error("Invalid image URL: {}", imageUrl, e);
            throw e;
        } catch (IOException e) {
            log.error("Failed to delete image from Cloudinary: {}", imageUrl, e);
            throw new DomainException("Failed to delete image: " + e.getMessage(), DomainErrorType.IMAGE_DELETE_FAILED);
        }
    }

    public void deleteProfileWithThumbnail(String profileUrl, String thumbnailUrl) {
        if (profileUrl != null && !profileUrl.isEmpty()) {
            deleteImage(profileUrl);
        }
        if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
            deleteImage(thumbnailUrl);
        }
    }

    public String getTransformedUrl(String originalUrl, int width, int height) {
        if (originalUrl == null || !originalUrl.contains("cloudinary.com")) {
            throw new BadRequestException("Invalid Cloudinary URL", DomainErrorType.INVALID_FILE);
        }

        String transformation = String.format("w_%d,h_%d,c_fill,q_auto,f_auto", width, height);
        return originalUrl.replace("/upload/", "/upload/" + transformation + "/");
    }

    public boolean imageExists(String imageUrl) {
        try {
            String publicId = extractPublicId(imageUrl);
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) cloudinary.api().resource(
                    publicId,
                    ObjectUtils.emptyMap());
            return result != null && result.containsKey("public_id");
        } catch (Exception e) {
            log.warn("Image does not exist or error checking: {}", imageUrl, e);
            return false;
        }
    }

    private void validateFile(byte[] fileBytes, String contentType) {
        if (fileBytes == null || fileBytes.length == 0) {
            throw new BadRequestException("File cannot be empty", DomainErrorType.INVALID_FILE);
        }
        if (fileBytes.length > MAX_FILE_SIZE) {
            throw new BadRequestException(
                    String.format("File size must be less than %dMB. Current size: %.2fMB",
                            MAX_FILE_SIZE / (1024 * 1024),
                            fileBytes.length / (1024.0 * 1024.0)),
                    DomainErrorType.INVALID_FILE);
        }
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("File must be an image", DomainErrorType.INVALID_FILE);
        }
        if (!ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException(
                    "Only JPEG, PNG, and WebP images are allowed. Received: " + contentType,
                    DomainErrorType.INVALID_FILE);
        }
    }

    private String generatePublicId(UUID userId) {
        return String.format("%s/%s/%s", FOLDER_NAME, userId.toString(), UUID.randomUUID());
    }

    private String extractPublicId(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            throw new BadRequestException("Image URL cannot be null or empty", DomainErrorType.INVALID_FILE);
        }

        if (!imageUrl.contains("cloudinary.com")) {
            throw new BadRequestException("Not a valid Cloudinary URL", DomainErrorType.INVALID_FILE);
        }

        String[] parts = imageUrl.split("/upload/");
        if (parts.length < 2) {
            throw new BadRequestException("Invalid Cloudinary URL format", DomainErrorType.INVALID_FILE);
        }

        String pathWithVersion = parts[1];

        // Remove version number (v1234567890/)
        String path = pathWithVersion.replaceFirst("v\\d+/", "");

        // Remove transformations if present (w_500,h_500,c_fill/)
        path = path.replaceFirst("^[^/]+/(?=[a-zA-Z])", "");

        // Remove file extension
        int lastDotIndex = path.lastIndexOf('.');
        if (lastDotIndex > 0) {
            path = path.substring(0, lastDotIndex);
        }

        return path;
    }

    public Map<String, Object> getImageMetadata(String imageUrl) {
        try {
            String publicId = extractPublicId(imageUrl);
            @SuppressWarnings("unchecked")
            Map<String, Object> metadata = (Map<String, Object>) cloudinary.api().resource(
                    publicId,
                    ObjectUtils.emptyMap());
            return metadata;
        } catch (Exception e) {
            log.error("Failed to get image metadata: {}", imageUrl, e);
            throw new DomainException("Failed to get image metadata", DomainErrorType.IMAGE_DOWNLOAD_FAILED);
        }
    }
}