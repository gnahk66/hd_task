DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE,
  password VARCHAR(100),
  email VARCHAR(100),
  role VARCHAR(20),
  full_name VARCHAR(100),
  address VARCHAR(200),
  phone VARCHAR(20)
);

CREATE TABLE products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  quantity INT,
  price DECIMAL(10,2),
  description VARCHAR(1000)
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(100),
  product_name VARCHAR(100),
  quantity INT,
  order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(20),
  notes VARCHAR(500)
);

INSERT INTO users (username, password, email, role, full_name, address, phone) VALUES 
('admin', 'admin123', 'admin@company.com', 'ADMIN', 'Admin User', '123 Admin St, City', '555-0001'),
('alice', 'alice123', 'alice@company.com', 'USER', 'Alice Johnson', '456 User Ave, City', '555-0002'),
('bob', 'bob123', 'bob@company.com', 'USER', 'Bob Smith', '789 Customer Rd, City', '555-0003'),
('manager', 'manager123', 'manager@company.com', 'MANAGER', 'Manager User', '321 Manager Blvd, City', '555-0004');

INSERT INTO products (name, quantity, price, description) VALUES 
('Laptop', 50, 999.99, 'High-performance laptop for business use'),
('Mouse', 200, 25.50, 'Wireless optical mouse'),
('Keyboard', 150, 75.00, 'Mechanical gaming keyboard'),
('Monitor', 75, 299.99, '27-inch 4K monitor'),
('Headphones', 100, 149.99, 'Noise-canceling wireless headphones');

INSERT INTO orders (customer_name, product_name, quantity, status, notes) VALUES 
('Alice Johnson', 'Laptop', 1, 'COMPLETED', 'Express delivery requested'),
('Bob Smith', 'Mouse', 2, 'PENDING', 'Standard shipping'),
('Alice Johnson', 'Keyboard', 1, 'COMPLETED', 'No special requirements'),
('Manager User', 'Monitor', 3, 'PROCESSING', 'Bulk order for office');
