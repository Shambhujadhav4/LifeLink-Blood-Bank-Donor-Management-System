package com.lifelink.labinsight;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.labinsight.dto.StoredFileInfo;
import com.lifelink.labinsight.service.FileStorageService;
import com.lifelink.labinsight.service.impl.FileStorageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    private FileStorageService fileStorageService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageServiceImpl(tempDir.toString());
    }

    @Test
    void storeValidPdfFile_Success() {
        byte[] content = "%PDF-1.4 sample content".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "blood_report.pdf",
                "application/pdf",
                content
        );

        StoredFileInfo info = fileStorageService.storeFile(file);

        assertNotNull(info);
        assertNotNull(info.getStoragePath());
        assertEquals("blood_report.pdf", info.getOriginalFileName());
        assertEquals("application/pdf", info.getMimeType());
        assertEquals((long) content.length, info.getSizeBytes());
        assertNotNull(info.getChecksumSha256());
        assertEquals(64, info.getChecksumSha256().length());

        // Verify resource retrieval
        Resource resource = fileStorageService.loadFileAsResource(info.getStoragePath());
        assertTrue(resource.exists());
        assertTrue(resource.isReadable());
    }

    @Test
    void storeEmptyFile_ThrowsBadRequestException() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(BadRequestException.class, () -> fileStorageService.storeFile(emptyFile));
    }

    @Test
    void storeUnsupportedMimeType_ThrowsBadRequestException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "script.exe",
                "application/x-msdownload",
                "MZ...".getBytes()
        );

        assertThrows(BadRequestException.class, () -> fileStorageService.storeFile(file));
    }

    @Test
    void storePathTraversalFilename_ThrowsBadRequestException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "../../secret.pdf",
                "application/pdf",
                "content".getBytes()
        );

        assertThrows(BadRequestException.class, () -> fileStorageService.storeFile(file));
    }

    @Test
    void loadNonExistentFile_ThrowsResourceNotFoundException() {
        assertThrows(ResourceNotFoundException.class, () ->
                fileStorageService.loadFileAsResource(tempDir.resolve("non_existent.pdf").toString())
        );
    }
}
