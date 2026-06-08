package com.demo.web.repository;

import com.demo.web.model.Music;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MusicRepository extends JpaRepository<Music, Long> {
    List<Music> findAllByOrderByCreatedAtDesc();
}
