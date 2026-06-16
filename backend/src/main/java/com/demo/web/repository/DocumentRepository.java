package com.demo.web.repository;

import com.demo.web.model.Document;
import java.util.Optional;
import com.demo.web.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    Optional<Document> findByTitle(String title);
    List<Document> findByUserOrderByCreatedAtDesc(User user);
    List<Document> findAllByOrderByCreatedAtDesc();
}
