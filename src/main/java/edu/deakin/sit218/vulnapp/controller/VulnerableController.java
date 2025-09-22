package edu.deakin.sit218.vulnapp.controller;

import edu.deakin.sit218.vulnapp.entity.Product;
import edu.deakin.sit218.vulnapp.entity.User;
import edu.deakin.sit218.vulnapp.entity.Order;
import edu.deakin.sit218.vulnapp.repository.ProductRepository;
import edu.deakin.sit218.vulnapp.repository.UserRepository;
import edu.deakin.sit218.vulnapp.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

@Controller
public class VulnerableController {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    // ============ XSS VULNERABILITY DEMONSTRATION ============
    
    @GetMapping("/search")
    public String searchPage() {
        return "search";
    }
    
    // Vulnerable XSS endpoint - directly displays user input
    @PostMapping("/search")
    public String searchProducts(@RequestParam String searchTerm, Model model) {
        // VULNERABILITY: Direct output of user input without encoding
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("message", "Search results for: " + searchTerm);
        
        List<Product> products = productRepository.findByNameContaining(searchTerm);
        model.addAttribute("products", products);
        
        return "search-results";
    }
    
    @GetMapping("/comment")
    public String commentPage() {
        return "comment";
    }
    
    // Vulnerable XSS endpoint for comments
    @PostMapping("/comment")
    public String addComment(@RequestParam String comment, Model model) {
        // VULNERABILITY: Direct output of user input without encoding
        model.addAttribute("comment", comment);
        model.addAttribute("message", "Comment added: " + comment);
        return "comment-result";
    }

    // ============ SQL INJECTION VULNERABILITY DEMONSTRATION ============
    
    @GetMapping("/vulnerable-search")
    public String vulnerableSearchPage() {
        return "vulnerable-search";
    }
    
    // Vulnerable SQL injection endpoint
    @PostMapping("/vulnerable-search")
    public String vulnerableSearch(@RequestParam String searchTerm, Model model) {
        try {
            // VULNERABILITY: Direct SQL string concatenation
            String sql = "SELECT * FROM products WHERE name LIKE '%" + searchTerm + "%'";
            
            Connection connection = DriverManager.getConnection("jdbc:h2:mem:testdb", "sa", "");
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            
            StringBuilder results = new StringBuilder();
            while (resultSet.next()) {
                results.append("ID: ").append(resultSet.getLong("id"))
                       .append(", Name: ").append(resultSet.getString("name"))
                       .append(", Quantity: ").append(resultSet.getInt("quantity"))
                       .append("<br>");
            }
            
            model.addAttribute("searchResults", results.toString());
            model.addAttribute("sqlQuery", sql);
            
            resultSet.close();
            statement.close();
            connection.close();
            
        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
        }
        
        return "sql-injection-results";
    }
    
    // Another vulnerable SQL injection endpoint using repository
    @PostMapping("/vulnerable-search-repo")
    public String vulnerableSearchRepo(@RequestParam String searchTerm, Model model) {
        // VULNERABILITY: Using native query with string concatenation
        List<Product> products = productRepository.findBySearchTermVulnerable(searchTerm);
        model.addAttribute("products", products);
        model.addAttribute("searchTerm", searchTerm);
        return "search-results";
    }

    // ============ FILE UPLOAD VULNERABILITY DEMONSTRATION ============
    
    @GetMapping("/upload")
    public String uploadPage() {
        return "upload";
    }
    
    // Vulnerable file upload endpoint
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, 
                           @RequestParam("description") String description,
                           RedirectAttributes redirectAttributes) {
        
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Please select a file to upload.");
            return "redirect:/upload";
        }
        
        try {
            // VULNERABILITY: No file type validation, no file size limits, no path traversal protection
            byte[] bytes = file.getBytes();
            Path path = Paths.get("uploads/" + file.getOriginalFilename());
            Files.write(path, bytes);
            
            redirectAttributes.addFlashAttribute("message", 
                "File uploaded successfully: " + file.getOriginalFilename() + 
                "<br>Description: " + description +
                "<br>Size: " + file.getSize() + " bytes");
                
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("message", "Error uploading file: " + e.getMessage());
        }
        
        return "redirect:/upload";
    }

    // ============ CSRF VULNERABILITY DEMONSTRATION ============
    
    @GetMapping("/transfer")
    public String transferPage(Model model) {
        model.addAttribute("balance", 1000.0); // Mock balance
        return "transfer";
    }
    
    // Vulnerable CSRF endpoint - no CSRF protection
    @PostMapping("/transfer")
    public String transferMoney(@RequestParam String toAccount, 
                              @RequestParam double amount,
                              @RequestParam String description,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        
        // VULNERABILITY: No CSRF token validation
        String username = authentication.getName();
        
        // Mock transfer logic
        redirectAttributes.addFlashAttribute("message", 
            "Transfer successful! $" + amount + " transferred to " + toAccount + 
            " by " + username + "<br>Description: " + description);
            
        return "redirect:/transfer";
    }
    
    @GetMapping("/delete-user")
    public String deleteUserPage() {
        return "delete-user";
    }
    
    // Vulnerable CSRF endpoint for user deletion
    @PostMapping("/delete-user")
    public String deleteUser(@RequestParam String username, RedirectAttributes redirectAttributes) {
        // VULNERABILITY: No CSRF protection, dangerous operation
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("message", "User " + username + " deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("message", "User " + username + " not found!");
        }
        
        return "redirect:/delete-user";
    }

    // ============ DATA AGGREGATION ATTACK DEMONSTRATION ============
    
    @GetMapping("/user-search")
    public String userSearchPage() {
        return "user-search";
    }
    
    // Vulnerable data aggregation endpoint
    @PostMapping("/user-search")
    public String searchUsers(@RequestParam String searchType, 
                            @RequestParam String searchValue,
                            Model model) {
        
        List<User> users = null;
        List<Object[]> basicInfo = null;
        
        // VULNERABILITY: Allows aggregation of sensitive data
        switch (searchType) {
            case "role":
                users = userRepository.findByRole(searchValue);
                break;
            case "email":
                users = userRepository.findByEmailContaining(searchValue);
                break;
            case "all":
                // VULNERABILITY: Returns all user basic info for aggregation
                basicInfo = userRepository.findAllUserBasicInfo();
                break;
        }
        
        model.addAttribute("users", users);
        model.addAttribute("basicInfo", basicInfo);
        model.addAttribute("searchType", searchType);
        model.addAttribute("searchValue", searchValue);
        
        return "user-search-results";
    }
    
    @GetMapping("/statistics")
    public String statisticsPage(Model model) {
        // VULNERABILITY: Exposes aggregated sensitive information
        List<Object[]> userStats = userRepository.findAllUserBasicInfo();
        List<User> allUsers = userRepository.findAll();
        
        model.addAttribute("userStats", userStats);
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("totalUsers", allUsers.size());
        
        return "statistics";
    }

    // ============ API ENDPOINTS FOR AJAX CALLS ============
    
    @GetMapping("/api/products")
    @ResponseBody
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    @PostMapping("/api/products")
    @ResponseBody
    public ResponseEntity<String> addProduct(@RequestParam String name, 
                                           @RequestParam Integer quantity,
                                           @RequestParam Double price,
                                           @RequestParam String description) {
        
        Product product = new Product(name, quantity, price, description);
        productRepository.save(product);
        
        return ResponseEntity.ok("Product added successfully");
    }
    
    @GetMapping("/api/orders")
    @ResponseBody
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    @PostMapping("/api/orders")
    @ResponseBody
    public ResponseEntity<String> addOrder(@RequestParam String customerName,
                                         @RequestParam String productName,
                                         @RequestParam Integer quantity) {
        
        Order order = new Order(customerName, productName, quantity, "PENDING");
        orderRepository.save(order);
        
        return ResponseEntity.ok("Order added successfully");
    }
}
