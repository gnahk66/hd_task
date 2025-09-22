package edu.deakin.sit218.vulnapp.repository;

import edu.deakin.sit218.vulnapp.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByCustomerName(String customerName);
    List<Order> findByProductName(String productName);
    List<Order> findByStatus(String status);
}