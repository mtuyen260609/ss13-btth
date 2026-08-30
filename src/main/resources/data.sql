-- =============================================
-- Sample Data for Session 12 — Bookstore MCP
-- Bảng BOOKS: 5 đầu sách
-- =============================================
INSERT INTO books (title, author, category, price, stock) VALUES
    ('Lap Trinh Java Hieu Qua', 'Joshua Bloch', 'Lap Trinh', 250000, 15),
    ('Clean Code', 'Robert C. Martin', 'Lap Trinh', 320000, 8),
    ('Thiet Ke Huong Doi Tuong', 'Nguyen Van An', 'Lap Trinh', 180000, 20),
    ('Tri Tue Nhan Tao Can Ban', 'Tran Thi Binh', 'AI & ML', 290000, 12),
    ('Spring Boot In Action', 'Craig Walls', 'Lap Trinh', 410000, 5);

-- =============================================
-- Bảng ORDERS: 5 đơn hàng
-- =============================================
INSERT INTO orders (customer_name, book_title, quantity, total_price, status, order_date) VALUES
    ('Nguyen Hoang Long', 'Clean Code', 2, 640000, 'COMPLETED', '2026-08-01'),
    ('Tran Thi Mai', 'Lap Trinh Java Hieu Qua', 1, 250000, 'COMPLETED', '2026-08-05'),
    ('Le Van Tuan', 'Tri Tue Nhan Tao Can Ban', 3, 870000, 'PENDING', '2026-08-10'),
    ('Pham Thu Ha', 'Spring Boot In Action', 1, 410000, 'PENDING', '2026-08-15'),
    ('Vu Dinh Khoa', 'Thiet Ke Huong Doi Tuong', 2, 360000, 'CANCELLED', '2026-08-20');
