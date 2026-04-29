package com.yiliao.admin.service;

import com.yiliao.admin.entity.FileUpload;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileUploadService {

    FileUpload getById(Long id);

    List<FileUpload> getList(String module, Long businessId, String fileType);

    FileUpload uploadFile(MultipartFile file, String module, Long businessId, Long uploadAdminId);

    List<FileUpload> uploadFiles(MultipartFile[] files, String module, Long businessId, Long uploadAdminId);

    boolean removeById(Long id);

    boolean removeByBusinessId(String module, Long businessId);
}
