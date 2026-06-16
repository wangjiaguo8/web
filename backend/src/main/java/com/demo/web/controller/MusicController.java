package com.demo.web.controller;

import com.demo.web.dto.ApiResponse;
import com.demo.web.model.Music;
import com.demo.web.service.MusicService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/music")
public class MusicController {

    private final MusicService musicService;

    public MusicController(MusicService musicService) {
        this.musicService = musicService;
    }

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(required = false) String title,
                                              @RequestParam(required = false) String artist) {
        try {
            Music music = musicService.upload(file, title, artist);
            return ResponseEntity.ok(ApiResponse.ok("上传成功", music));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse> list() {
        List<Music> list = musicService.listAll();
        return ResponseEntity.ok(ApiResponse.ok("ok", list));
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<?> stream(@PathVariable Long id) {
        try {
            Music music = musicService.getById(id);
            Path filePath = musicService.getFilePath(music);
            var resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("文件不存在"));
            }

            String contentType = "audio/mpeg";
            String name = music.getUuidFilename().toLowerCase();
            if (name.endsWith(".wav")) contentType = "audio/wav";
            else if (name.endsWith(".ogg")) contentType = "audio/ogg";
            else if (name.endsWith(".flac")) contentType = "audio/flac";
            else if (name.endsWith(".aac") || name.endsWith(".m4a")) contentType = "audio/aac";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/batch")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteBatch(@RequestBody java.util.Map<String, java.util.List<Long>> body) {
        musicService.deleteBatch(body.get("ids"));
        return ResponseEntity.ok(ApiResponse.ok("批量删除成功"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        musicService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("删除成功"));
    }
}
