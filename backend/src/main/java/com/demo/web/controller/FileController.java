package com.demo.web.controller;

import com.demo.web.dto.ApiResponse;
import com.demo.web.model.FileRecord;
import com.demo.web.service.FileService;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(defaultValue = "true") boolean shared) {
        try {
            FileRecord record = fileService.upload(file, shared);
            return ResponseEntity.ok(ApiResponse.ok("上传成功", record));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> list() {
        List<FileRecord> files = fileService.listFiles();
        return ResponseEntity.ok(ApiResponse.ok("ok", files));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> download(@PathVariable Long id) {
        try {
            FileRecord record = fileService.getFile(id);
            Path filePath = fileService.getFilePath(record);
            var resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("文件不存在"));
            }

            String encoded = URLEncoder.encode(record.getOriginalName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/batch/delete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteBatch(@RequestBody java.util.Map<String, java.util.List<Long>> body) {
        java.util.List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("请选择要删除的文件"));
        }
        for (Long id : ids) {
            try { fileService.deleteFile(id); } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(ApiResponse.ok("批量删除成功，共 " + ids.size() + " 个"));
    }

    @PostMapping("/batch/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> downloadBatch(@RequestBody java.util.Map<String, java.util.List<Long>> body) {
        try {
            java.util.List<Long> ids = body.get("ids");
            if (ids == null || ids.isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("请选择要下载的文件"));
            }

            java.io.File zipFile = java.io.File.createTempFile("download_", ".zip");
            java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(zipFile));

            byte[] buffer = new byte[8192];
            for (Long id : ids) {
                try {
                    FileRecord record = fileService.getFile(id);
                    Path filePath = fileService.getFilePath(record);
                    java.io.File file = filePath.toFile();
                    if (!file.exists()) continue;

                    zos.putNextEntry(new java.util.zip.ZipEntry(record.getOriginalName()));
                    java.io.FileInputStream fis = new java.io.FileInputStream(file);
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                    fis.close();
                    zos.closeEntry();
                } catch (Exception ignored) {}
            }
            zos.close();

            var resource = new org.springframework.core.io.FileSystemResource(zipFile);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''batch-download.zip")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        fileService.deleteFile(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }
}
