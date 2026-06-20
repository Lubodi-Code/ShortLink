package com.lubodi.shortlink.repository;

import com.lubodi.shortlink.model.Link;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Long> {

    Optional<Link> findByCode(String code);

    Optional<Link> findByOriginalUrl(String originalUrl);
}
