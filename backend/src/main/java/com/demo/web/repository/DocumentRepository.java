package com.demo.web.repository;

import com.demo.web.model.Document;
import com.demo.web.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByUserOrderByCreatedAtDesc(User user);
    List<Document> findAllByOrderByCreatedAtDesc();
}
