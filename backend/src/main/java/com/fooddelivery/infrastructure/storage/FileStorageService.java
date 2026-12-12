package com.fooddelivery.infrastructure.storage;

import org.springframework.web.multipart.MultipartFile;

/** Abstraction over binary storage (local disk, S3, GCS, ...). */
public interface FileStorageService {

    /** Stores a file and returns its relative path ("subdirectory/name"). */
    String store(MultipartFile file, String subdirectory);

    /** Deletes a previously stored relative path, ignoring missing files. */
    void delete(String relativePath);
}
