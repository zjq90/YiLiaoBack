package com.yiliao.admin.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.yiliao.admin.entity.FileUpload;
import com.yiliao.admin.mapper.FileUploadMapper;
import com.yiliao.admin.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private FileUploadMapper fileUploadMapper;

    private static final String UPLOAD_BASE_PATH = "uploads/";
    private static final String[] IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"};
    private static final String[] DOC_TYPES = {"application/pdf", "application/msword", 
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"};

    @Override
    public FileUpload getById(Long id) {
        if (id == null) {
            return null;
        }
        return fileUploadMapper.selectById(id);
    }

    @Override
    public List<FileUpload> getList(String module, Long businessId, String fileType) {
        return fileUploadMapper.selectList(module, businessId, fileType);
    }

    @Override
    public FileUpload uploadFile(MultipartFile file, String module, Long businessId, Long uploadAdminId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String fileExt = FileUtil.extName(originalFilename);
            String contentType = file.getContentType();
            long fileSize = file.getSize();

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFileName = IdUtil.simpleUUID() + "." + fileExt;
            String relativePath = UPLOAD_BASE_PATH + module + "/" + datePath + "/" + newFileName;

            String webappPath = System.getProperty("user.dir") + "/src/main/webapp/";
            String fullPath = webappPath + relativePath;

            File destFile = new File(fullPath);
            if (!destFile.getParentFile().exists()) {
                destFile.getParentFile().mkdirs();
            }

            file.transferTo(destFile);

            FileUpload fileUpload = new FileUpload();
            fileUpload.setFileName(originalFilename);
            fileUpload.setFilePath("/" + relativePath.replace("\\", "/"));
            fileUpload.setFileSize(fileSize);
            fileUpload.setFileType(contentType);
            fileUpload.setFileExt(fileExt);
            fileUpload.setModule(module);
            fileUpload.setBusinessId(businessId);
            fileUpload.setUploadAdminId(uploadAdminId);

            fileUploadMapper.insert(fileUpload);

            return fileUpload;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public List<FileUpload> uploadFiles(MultipartFile[] files, String module, Long businessId, Long uploadAdminId) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        List<FileUpload> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                FileUpload fileUpload = uploadFile(file, module, businessId, uploadAdminId);
                result.add(fileUpload);
            }
        }
        return result;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        return fileUploadMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByBusinessId(String module, Long businessId) {
        if (module == null || businessId == null) {
            return false;
        }
        return fileUploadMapper.deleteByBusinessId(module, businessId) > 0;
    }
}
