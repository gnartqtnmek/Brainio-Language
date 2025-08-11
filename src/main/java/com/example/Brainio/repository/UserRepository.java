package com.example.Brainio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationToken(String verificationToken);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    
    List<User> findByRole(User.Role role);
    List<User> findByRoleIn(List<User.Role> roles);
    
    @Query("SELECT u FROM User u ORDER BY u.totalPoints DESC")
    List<User> findTopUsersByPoints();
    
    @Query("SELECT u FROM User u WHERE u.currentStreak > 0 ORDER BY u.currentStreak DESC")
    List<User> findTopUsersByStreak();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.currentStreak >= :minStreak")
    long countUsersWithMinStreak(@Param("minStreak") int minStreak);
} 