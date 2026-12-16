package com.lifelink.labinsight.service;

import com.lifelink.labinsight.dto.StoredFileInfo;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    StoredFileInfo storeFile(MultipartFile file);
    Resource loadFileAsResource(String storagePath);
    void deleteFile(String storagePath);
}
