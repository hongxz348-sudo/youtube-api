package com.example.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.Video;


@Repository
public interface VideoRepository extends JpaRepository<Video,UUID> {
 
}
