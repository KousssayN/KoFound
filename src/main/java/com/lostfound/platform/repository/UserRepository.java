package com.lostfound.platform.repository;

import com.lostfound.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);  // to check if email already exists
    long countByRoleName(String roleName);  // e.g., "STUDENT", "STAFF", "ADMIN"
    long count();
    
}