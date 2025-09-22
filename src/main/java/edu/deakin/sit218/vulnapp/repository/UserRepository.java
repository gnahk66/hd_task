package edu.deakin.sit218.vulnapp.repository;

import edu.deakin.sit218.vulnapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    // Vulnerable method for data aggregation demonstration
    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") String role);
    
    // Vulnerable method for data aggregation demonstration
    @Query("SELECT u.username, u.email, u.fullName FROM User u")
    List<Object[]> findAllUserBasicInfo();
    
    // Vulnerable method for data aggregation demonstration
    @Query("SELECT u FROM User u WHERE u.email LIKE %:email%")
    List<User> findByEmailContaining(@Param("email") String email);
}