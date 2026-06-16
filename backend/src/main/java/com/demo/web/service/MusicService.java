package com.demo.web.service;

import com.demo.web.model.Music;
import com.demo.web.repository.MusicRepository;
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
public class MusicService {

    private final Path uploadDir;
    private final MusicRepository musicRepository;
    private final UserRepository userRepository;

    private static final List<String> AUDIO_TYPES = List.of(".mp3", ".wav", ".ogg", ".flac", ".aac", ".m4a", ".wma");

    public MusicService(@Value("${app.upload.dir}") String uploadDirPath,
                           MusicRepository musicRepository,
                           UserRepository userRepository) {
        this.uploadDir = Paths.get(uploadDirPath, "music").normalize();
        this.musicRepository = musicRepository;
        this.userRepository = userRepository;
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("无法创建音乐目录", e);
        }
    }

    public Music upload(MultipartFile file, String title, String artist) throws IOException {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new RuntimeException("文件名不能为空");
        }

        String checkTitle = title != null && !title.isBlank() ? title : originalName;

        // 同名文件检查
        if (musicRepository.findByTitle(checkTitle).isPresent()) {
            throw new RuntimeException("同名音乐已存在，请重命名后上传");
        }

        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot > 0) {
            ext = originalName.substring(dot).toLowerCase();
        }
        if (!AUDIO_TYPES.contains(ext)) {
            throw new RuntimeException("不支持的音频格式");
        }

        String uuidName = UUID.randomUUID() + ext;
        Path target = uploadDir.resolve(uuidName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new RuntimeException("路径异常");
        }

        file.transferTo(target);

        Music music = new Music();
        music.setTitle(checkTitle);
        music.setArtist(artist != null && !artist.isBlank() ? artist : "未知");
        music.setUuidFilename(uuidName);
        music.setFileSize(file.getSize());
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            music.setUser(userRepository.getReferenceById(userId));
        }
        music.setCreatedAt(LocalDateTime.now());
        return musicRepository.save(music);
    }

    public List<Music> listAll() {
        return musicRepository.findAllByOrderByCreatedAtDesc();
    }

    public Music getById(Long id) {
        return musicRepository.findById(id).orElseThrow(() -> new RuntimeException("音乐不存在"));
    }

    public Path getFilePath(Music music) {
        return uploadDir.resolve(music.getUuidFilename()).normalize();
    }

    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            try { delete(id); } catch (Exception ignored) {}
        }
    }

    public void delete(Long id) {
        Music music = getById(id);
        var up = SecurityUtils.getCurrentUser();
        if (up == null) throw new RuntimeException("未登录");
        boolean isOwner = music.getUser() != null && music.getUser().getId().equals(up.userId());
        boolean isAdmin = up.role().name().equals("ROLE_ADMIN");
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("没有删除权限");
        }
        try {
            Files.deleteIfExists(getFilePath(music));
        } catch (IOException ignored) {}
        musicRepository.delete(music);
    }
}