package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.FileUpload;
import com.yiliao.admin.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/upload")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<FileUpload>> list(
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) String fileType) {
        List<FileUpload> list = fileUploadService.getList(module, businessId, fileType);
        return Result.success(list);
    }

    @PostMapping("/image")
    @ResponseBody
    public Result<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Long businessId) {
        try {
            if (module == null) {
                module = "image";
            }
            FileUpload fileUpload = fileUploadService.uploadFile(file, module, businessId, 1L);
            Map<String, Object> result = new HashMap<>();
            result.put("id", fileUpload.getId());
            result.put("url", fileUpload.getFilePath());
            result.put("fileName", fileUpload.getFileName());
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/file")
    @ResponseBody
    public Result<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Long businessId) {
        try {
            if (module == null) {
                module = "file";
            }
            FileUpload fileUpload = fileUploadService.uploadFile(file, module, businessId, 1L);
            Map<String, Object> result = new HashMap<>();
            result.put("id", fileUpload.getId());
            result.put("url", fileUpload.getFilePath());
            result.put("fileName", fileUpload.getFileName());
            result.put("fileSize", fileUpload.getFileSize());
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/images")
    @ResponseBody
    public Result<List<Map<String, Object>>> uploadImages(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Long businessId) {
        try {
            if (module == null) {
                module = "image";
            }
            List<FileUpload> fileUploads = fileUploadService.uploadFiles(files, module, businessId, 1L);
            List<Map<String, Object>> result = fileUploads.stream().map(fileUpload -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", fileUpload.getId());
                map.put("url", fileUpload.getFilePath());
                map.put("fileName", fileUpload.getFileName());
                return map;
            }).collect(java.util.stream.Collectors.toList());
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = fileUploadService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
