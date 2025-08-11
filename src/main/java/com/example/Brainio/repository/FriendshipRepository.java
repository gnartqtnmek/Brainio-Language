package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.Friendship;
import com.example.Brainio.entity.User;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    
    // Find friendship between two users (either direction)
    @Query("SELECT f FROM Friendship f WHERE (f.user = :user1 AND f.friend = :user2) OR (f.user = :user2 AND f.friend = :user1)")
    Optional<Friendship> findFriendshipBetween(@Param("user1") User user1, @Param("user2") User user2);
    
    // Find all friends of a user (accepted friendships)
    @Query("SELECT CASE WHEN f.user = :user THEN f.friend ELSE f.user END FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'")
    List<User> findFriends(@Param("user") User user);
    
    // Find pending friend requests sent by user
    List<Friendship> findByUserAndStatus(User user, Friendship.FriendshipStatus status);
    
    // Find pending friend requests received by user
    List<Friendship> findByFriendAndStatus(User friend, Friendship.FriendshipStatus status);
    
    // Find all friendships for user (any status)
    @Query("SELECT f FROM Friendship f WHERE f.user = :user OR f.friend = :user")
    List<Friendship> findAllFriendships(@Param("user") User user);
    
    // Find accepted friendships for user
    @Query("SELECT f FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'")
    List<Friendship> findAcceptedFriendships(@Param("user") User user);
    
    // Count friends for user
    @Query("SELECT COUNT(f) FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED'")
    Long countFriends(@Param("user") User user);
    
    // Count pending requests sent by user
    Long countByUserAndStatus(User user, Friendship.FriendshipStatus status);
    
    // Count pending requests received by user
    Long countByFriendAndStatus(User friend, Friendship.FriendshipStatus status);
    
    // Find recent friendships (accepted within date range)
    @Query("SELECT f FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = 'ACCEPTED' AND f.acceptedAt BETWEEN :startDate AND :endDate ORDER BY f.acceptedAt DESC")
    List<Friendship> findRecentFriendships(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Find mutual friends between two users
    @Query(value = """
        SELECT DISTINCT u.* FROM users u 
        WHERE u.id IN (
            SELECT CASE WHEN f1.user_id = :user1Id THEN f1.friend_id ELSE f1.user_id END
            FROM friendships f1 
            WHERE (f1.user_id = :user1Id OR f1.friend_id = :user1Id) AND f1.status = 'ACCEPTED'
        ) AND u.id IN (
            SELECT CASE WHEN f2.user_id = :user2Id THEN f2.friend_id ELSE f2.user_id END
            FROM friendships f2 
            WHERE (f2.user_id = :user2Id OR f2.friend_id = :user2Id) AND f2.status = 'ACCEPTED'
        )
        """, nativeQuery = true)
    List<User> findMutualFriends(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
    
    // Check if users are friends
    @Query("SELECT COUNT(f) > 0 FROM Friendship f WHERE (f.user = :user1 AND f.friend = :user2) OR (f.user = :user2 AND f.friend = :user1) AND f.status = 'ACCEPTED'")
    boolean areFriends(@Param("user1") User user1, @Param("user2") User user2);
    
    // Check if friend request exists (any status)
    @Query("SELECT COUNT(f) > 0 FROM Friendship f WHERE (f.user = :user1 AND f.friend = :user2) OR (f.user = :user2 AND f.friend = :user1)")
    boolean friendshipExists(@Param("user1") User user1, @Param("user2") User user2);
    
    // Find users with most friends (leaderboard)
    @Query(value = """
        SELECT u.*, COUNT(f.id) as friend_count 
        FROM users u 
        LEFT JOIN friendships f ON (u.id = f.user_id OR u.id = f.friend_id) AND f.status = 'ACCEPTED'
        GROUP BY u.id 
        ORDER BY friend_count DESC
        """, nativeQuery = true)
    List<Object[]> findUsersWithMostFriends();
    
    // Find users who might know each other (friends of friends)
    @Query(value = """
        SELECT DISTINCT u.* FROM users u
        WHERE u.id != :userId AND u.id NOT IN (
            SELECT CASE WHEN f.user_id = :userId THEN f.friend_id ELSE f.user_id END
            FROM friendships f 
            WHERE (f.user_id = :userId OR f.friend_id = :userId)
        ) AND u.id IN (
            SELECT CASE WHEN f2.user_id = friend_ids.friend_id THEN f2.friend_id ELSE f2.user_id END
            FROM (
                SELECT CASE WHEN f1.user_id = :userId THEN f1.friend_id ELSE f1.user_id END as friend_id
                FROM friendships f1 
                WHERE (f1.user_id = :userId OR f1.friend_id = :userId) AND f1.status = 'ACCEPTED'
            ) friend_ids
            JOIN friendships f2 ON (f2.user_id = friend_ids.friend_id OR f2.friend_id = friend_ids.friend_id) 
            WHERE f2.status = 'ACCEPTED'
        )
        LIMIT 20
        """, nativeQuery = true)
    List<User> findSuggestedFriends(@Param("userId") Long userId);
}
