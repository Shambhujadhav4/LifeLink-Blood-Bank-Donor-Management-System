package com.lifelink.labinsight.service.impl;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.labinsight.dto.StoredFileInfo;
import com.lifelink.labinsight.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path rootLocation;
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "image/png",
            "image/jpeg",
            "image/jpg"
    );

    public FileStorageServiceImpl(@Value("${app.storage.upload-dir:./data/lab-reports}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize lab report storage folder at: " + this.rootLocation, e);
        }
    }

    @Override
    public StoredFileInfo storeFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Failed to store file: Uploaded file is empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size exceeds maximum allowed limit of 10 MB. Current size: "
                    + (file.getSize() / (1024 * 1024)) + " MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Unsupported file type: '" + contentType + "'. Allowed types: PDF, PNG, JPEG.");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "report");
        if (originalFilename.contains("..")) {
            throw new BadRequestException("Filename contains invalid path sequence: " + originalFilename);
        }

        String extension = "";
        int extIndex = originalFilename.lastIndexOf('.');
        if (extIndex > 0) {
            extension = originalFilename.substring(extIndex).toLowerCase();
        } else if ("application/pdf".equalsIgnoreCase(contentType)) {
            extension = ".pdf";
        } else if ("image/png".equalsIgnoreCase(contentType)) {
            extension = ".png";
        } else {
            extension = ".jpg";
        }

        String secureStorageFileName = UUID.randomUUID() + extension;
        Path destinationFile = this.rootLocation.resolve(secureStorageFileName).normalize();

        if (!destinationFile.getParent().equals(this.rootLocation)) {
            throw new BadRequestException("Cannot store file outside target directory.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            // Calculate SHA-256 while streaming
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            String checksumSha256 = HexFormat.of().formatHex(digest.digest());

            // Save file to destination
            try (InputStream saveStream = file.getInputStream()) {
                Files.copy(saveStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return new StoredFileInfo(
                    destinationFile.toString(),
                    originalFilename,
                    contentType,
                    file.getSize(),
                    checksumSha256
            );
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to process and store uploaded laboratory report file.", e);
        }
    }

    @Override
    public Resource loadFileAsResource(String storagePath) {
        try {
            Path filePath = Paths.get(storagePath).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("Laboratory report file not found or is unreadable.");
            }
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Invalid file resource path: " + storagePath);
        }
    }

    @Override
    public void deleteFile(String storagePath) {
        try {
            Path filePath = Paths.get(storagePath).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Non-critical, log warning
        }
    }
}
