INSERT INTO roles (name) VALUES ('ROLE_USER');
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');

INSERT INTO users (username, email, password, first_name, last_name, active, created_at) VALUES
('admin', 'admin@example.com', '$2a$10$Dow1RMb9ZjCJ7t8v4whz6e8xjFSl4N.Z0zKOFvMBrPKcfh/4hLk5y', 'Admin', 'User', TRUE, CURRENT_TIMESTAMP);

INSERT INTO user_roles (user_id, role_id) VALUES (1, 2);

INSERT INTO categories (name, description, created_at) VALUES ('Electronics', 'Electronics and gadgets', CURRENT_TIMESTAMP);

INSERT INTO products (name, description, price, stock_quantity, active, category_id, created_by, created_at) VALUES
('Laptop', 'High performance laptop', 1299.99, 10, TRUE, 1, 1, CURRENT_TIMESTAMP);
