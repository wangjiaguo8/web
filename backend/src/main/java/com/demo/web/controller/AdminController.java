package com.demo.web.controller;

import com.demo.web.dto.AdminResetPasswordRequest;
import com.demo.web.dto.ApiResponse;
import com.demo.web.model.Document;
import com.demo.web.model.FileRecord;
import com.demo.web.model.Music;
import com.demo.web.model.User;
import com.demo.web.repository.DocumentRepository;
import com.demo.web.repository.FileRepository;
import com.demo.web.repository.MusicRepository;
import com.demo.web.repository.UserRepository;
import com.demo.web.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final FileRepository fileRepository;
    private final MusicRepository musicRepository;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public AdminController(UserService userService,
                           FileRepository fileRepository,
                           MusicRepository musicRepository,
                           DocumentRepository documentRepository,
                           UserRepository userRepository) {
        this.userService = userService;
        this.fileRepository = fileRepository;
        this.musicRepository = musicRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("users", userRepository.count());
        stats.put("files", fileRepository.count());
        stats.put("music", musicRepository.count());
        stats.put("documents", documentRepository.count());
        return ResponseEntity.ok(ApiResponse.ok("ok", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> listUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.ok("ok", users));
    }

    @PutMapping("/users/{id}/password")
    public ResponseEntity<ApiResponse> resetUserPassword(@PathVariable Long id, @Valid @RequestBody AdminResetPasswordRequest req) {
        userService.adminResetPassword(id, req.getNewPassword());
        return ResponseEntity.ok(ApiResponse.ok("密码已重置"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }

    @GetMapping("/files")
    public ResponseEntity<ApiResponse> allFiles() {
        List<FileRecord> files = fileRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("ok", files));
    }

    @DeleteMapping("/files/{id}")
    public ResponseEntity<ApiResponse> deleteFile(@PathVariable Long id) {
        fileRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }

    @PostMapping("/files/batch")
    public ResponseEntity<ApiResponse> deleteFiles(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().body(ApiResponse.error("请选择要删除的文件"));
        fileRepository.deleteAllById(ids);
        return ResponseEntity.ok(ApiResponse.ok("批量删除成功，共 " + ids.size() + " 个"));
    }

    @GetMapping("/music")
    public ResponseEntity<ApiResponse> allMusic() {
        List<Music> music = musicRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("ok", music));
    }

    @DeleteMapping("/music/{id}")
    public ResponseEntity<ApiResponse> deleteMusic(@PathVariable Long id) {
        musicRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }

    @PostMapping("/music/batch")
    public ResponseEntity<ApiResponse> deleteMusicBatch(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().body(ApiResponse.error("请选择要删除的音乐"));
        musicRepository.deleteAllById(ids);
        return ResponseEntity.ok(ApiResponse.ok("批量删除成功，共 " + ids.size() + " 个"));
    }

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse> allDocuments() {
        List<Document> docs = documentRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("ok", docs));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<ApiResponse> deleteDocument(@PathVariable Long id) {
        documentRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }

    @PostMapping("/documents/batch")
    public ResponseEntity<ApiResponse> deleteDocumentsBatch(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) return ResponseEntity.badRequest().body(ApiResponse.error("请选择要删除的文档"));
        documentRepository.deleteAllById(ids);
        return ResponseEntity.ok(ApiResponse.ok("批量删除成功，共 " + ids.size() + " 个"));
    }
}