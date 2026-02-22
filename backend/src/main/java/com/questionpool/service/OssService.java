package com.questionpool.service;

import org.springframework.web.multipart.MultipartFile;

public interface OssService {
    String uploadFile(MultipartFile file, String directory);
    void deleteFile(String fileUrl);
    String getFileUrl(String objectKey);
}
