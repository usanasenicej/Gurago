-- Create admin user with specified credentials (password: admin123)
INSERT INTO users (username, email, password, role, email_verified, created_at, updated_at) 
VALUES ('admin', 'itsmeusnice@gmail.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', true, NOW(), NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN', email_verified = true;
