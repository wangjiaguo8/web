package com.demo.web.repository;

import com.demo.web.model.FileRecord;
import java.util.Optional;
import com.demo.web.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileRepository extends JpaRepository<FileRecord, Long> {
    Optional<FileRecord> findByOriginalName(String originalName);
    List<FileRecord> findByUserOrderByCreatedAtDesc(User user);
    List<FileRecord> findAllByOrderByCreatedAtDesc();
    List<FileRecord> findBySharedTrueOrderByCreatedAtDesc();
}
