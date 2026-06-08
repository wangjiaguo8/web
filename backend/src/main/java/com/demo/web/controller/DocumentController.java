package com.demo.web.controller;

import com.demo.web.dto.ApiResponse;
import com.demo.web.model.Document;
import com.demo.web.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(required = false) String title) {
        try {
            Document doc = documentService.upload(file, title);
            return ResponseEntity.ok(ApiResponse.ok("上传成功", doc));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> list() {
        List<Document> docs = documentService.listAll();
        return ResponseEntity.ok(ApiResponse.ok("ok", docs));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> get(@PathVariable Long id) {
        Document doc = documentService.getById(id);
        return ResponseEntity.ok(ApiResponse.ok("ok", doc));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }
}
