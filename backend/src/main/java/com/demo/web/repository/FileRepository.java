package com.demo.web.repository;

import com.demo.web.model.FileRecord;
import com.demo.web.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileRepository extends JpaRepository<FileRecord, Long> {
    List<FileRecord> findByUserOrderByCreatedAtDesc(User user);
    List<FileRecord> findAllByOrderByCreatedAtDesc();
}
