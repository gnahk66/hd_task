package edu.deakin.sit218.vulnapp.repository;

import edu.deakin.sit218.vulnapp.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Vulnerable method for SQL injection demonstration
    @Query(value = "SELECT * FROM products WHERE name = :name", nativeQuery = true)
    List<Product> findByNameVulnerable(@Param("name") String name);
    
    // Vulnerable method for SQL injection demonstration
    @Query(value = "SELECT * FROM products WHERE " + "name = '" + ":name" + "'", nativeQuery = true)
    List<Product> findBySearchTermVulnerable(@Param("name") String searchTerm);
    
    // Safe method using JPA
    List<Product> findByNameContaining(String name);
}