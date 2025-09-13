package com.work.work.entity.repo;

import com.work.work.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepository extends JpaRepository<User, Long> {
    Page<User> findById(Long id, Pageable pageable);

    Page<User> findByUsernameContainingIgnoreCase(String q, Pageable pageable);

    boolean existsByUsername(String name);
}
