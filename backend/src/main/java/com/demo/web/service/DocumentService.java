package com.demo.web.service;

import com.demo.web.model.Document;
import com.demo.web.repository.DocumentRepository;
import com.demo.web.repository.UserRepository;
import com.demo.web.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final Path uploadDir;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public DocumentService(@Value("${app.upload.dir}") String uploadDirPath,
                           DocumentRepository documentRepository,
                           UserRepository userRepository) {
        this.uploadDir = Paths.get(uploadDirPath, "docs").normalize();
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建文档目录", e);
        }
    }

    public Document upload(MultipartFile file, String title) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new RuntimeException("文件名不能为空");
        }

        String checkTitle = title != null && !title.isBlank() ? title : originalName;

        // 同名文件检查
        if (documentRepository.findByTitle(checkTitle).isPresent()) {
            throw new RuntimeException("同名文档已存在，请重命名后上传");
        }

        String content = new String(file.getBytes(), StandardCharsets.UTF_8);

        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot > 0) {
            ext = originalName.substring(dot).toLowerCase();
        }

        String uuidName = UUID.randomUUID() + ext;
        Path target = uploadDir.resolve(uuidName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new RuntimeException("路径异常");
        }
        Files.write(target, file.getBytes());

        Document doc = new Document();
        doc.setTitle(checkTitle);
        doc.setUuidFilename(uuidName);
        doc.setHtmlContent(content);
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            doc.setUser(userRepository.getReferenceById(userId));
        }
        doc.setCreatedAt(LocalDateTime.now());
        return documentRepository.save(doc);
    }

    public List<Document> listAll() {
        var up = SecurityUtils.getCurrentUser();
        if (up != null && up.role().name().equals("ROLE_ADMIN")) {
            return documentRepository.findAllByOrderByCreatedAtDesc();
        }
        var user = userRepository.getReferenceById(up.userId());
        return documentRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Document getById(Long id) {
        return documentRepository.findById(id).orElseThrow(() -> new RuntimeException("文档不存在"));
    }

    public void delete(Long id) {
        Document doc = getById(id);
        var up = SecurityUtils.getCurrentUser();
        if (up == null) throw new RuntimeException("未登录");
        boolean isOwner = doc.getUser() != null && doc.getUser().getId().equals(up.userId());
        boolean isAdmin = up.role().name().equals("ROLE_ADMIN");
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("没有删除权限");
        }
        try {
            Path path = uploadDir.resolve(doc.getUuidFilename()).normalize();
            Files.deleteIfExists(path);
        } catch (IOException ignored) {}
        documentRepository.delete(doc);
    }
}