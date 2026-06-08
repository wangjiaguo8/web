package com.demo.web.service;

import com.demo.web.model.FileRecord;
import com.demo.web.model.User;
import com.demo.web.repository.FileRepository;
import com.demo.web.repository.UserRepository;
import com.demo.web.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FileService {

    private final Path uploadDir;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    private static final List<String> BLOCKED_EXTENSIONS = List.of(".exe", ".bat", ".cmd", ".sh", ".msi", ".scr", ".dll", ".vbs", ".jar");

    public FileService(@Value("${app.upload.dir}") String uploadDirPath,
                       FileRepository fileRepository,
                       UserRepository userRepository) {
        this.uploadDir = Paths.get(uploadDirPath, "files").normalize();
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录", e);
        }
    }

    public FileRecord upload(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new RuntimeException("文件名不能为空");
        }

        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot > 0) {
            ext = originalName.substring(dot).toLowerCase();
        }
        if (BLOCKED_EXTENSIONS.contains(ext)) {
            throw new RuntimeException("不允许上传此文件类型");
        }

        String uuidName = UUID.randomUUID() + ext;
        Path target = uploadDir.resolve(uuidName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new RuntimeException("路径异常");
        }

        file.transferTo(target);

        FileRecord record = new FileRecord();
        record.setUuidFilename(uuidName);
        record.setOriginalName(originalName);
        record.setFileType(file.getContentType());
        record.setFileSize(file.getSize());
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            record.setUser(userRepository.getReferenceById(userId));
        }
        record.setCreatedAt(LocalDateTime.now());
        return fileRepository.save(record);
    }

    public List<FileRecord> listFiles() {
        var up = SecurityUtils.getCurrentUser();
        if (up != null && up.role().name().equals("ROLE_ADMIN")) {
            return fileRepository.findAllByOrderByCreatedAtDesc();
        }
        var user = userRepository.getReferenceById(up.userId());
        return fileRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public FileRecord getFile(Long id) {
        return fileRepository.findById(id).orElseThrow(() -> new RuntimeException("文件不存在"));
    }

    public Path getFilePath(FileRecord record) {
        return uploadDir.resolve(record.getUuidFilename()).normalize();
    }

    public void deleteFile(Long id) {
        FileRecord record = getFile(id);
        try {
            Files.deleteIfExists(getFilePath(record));
        } catch (IOException ignored) {
        }
        fileRepository.delete(record);
    }
}
