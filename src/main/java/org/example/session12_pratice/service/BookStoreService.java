package org.example.session12_pratice.service;

import org.example.session12_pratice.entity.Book;
import org.example.session12_pratice.entity.Order;
import org.example.session12_pratice.repository.BookRepository;
import org.example.session12_pratice.repository.OrderRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * =============================================================
 * BookStoreService — MCP Server Service
 * =============================================================
 *
 * Service này đóng vai trò MCP Server, expose dữ liệu bookstore
 * thông qua hai loại MCP capability:
 *
 *   1. MCP Resource → Đọc dữ liệu (danh sách sách, đơn hàng)
 *   2. MCP Tool    → Hành động (đếm sách, xuất báo cáo Markdown)
 *
 * Spring AI tự động đăng ký các method có @Tool vào MCP server
 * và expose chúng cho AI model (Ollama) để gọi.
 * =============================================================
 */
@Service
public class BookStoreService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    public BookStoreService(BookRepository bookRepository, OrderRepository orderRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    // =========================================================
    // MCP RESOURCES — Đọc dữ liệu từ H2 database
    // =========================================================

    /**
     * MCP Resource: Lấy toàn bộ danh sách sách
     * URI: bookstore://books
     */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * MCP Resource: Lấy toàn bộ danh sách đơn hàng
     * URI: bookstore://orders
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // =========================================================
    // MCP TOOLS — Các hành động AI có thể gọi
    // =========================================================

    /**
     * MCP Tool: Đếm tổng số đầu sách trong hệ thống.
     * AI có thể gọi tool này khi user hỏi "Có bao nhiêu đầu sách?"
     */
    @Tool(name = "countBooks",
          description = "Đếm tổng số đầu sách hiện có trong hệ thống cửa hàng sách")
    public String countBooks() {
        long count = bookRepository.count();
        return "Hệ thống hiện có " + count + " đầu sách.";
    }

    /**
     * MCP Tool: Lấy danh sách sách theo thể loại.
     * AI có thể gọi khi user hỏi "Liệt kê sách lập trình"
     */
    @Tool(name = "getBooksByCategory",
          description = "Lấy danh sách sách theo thể loại. Ví dụ: 'Lập Trình', 'AI & ML'")
    public String getBooksByCategory(
            @ToolParam(description = "Tên thể loại sách, ví dụ: Lập Trình, AI & ML") String category) {

        List<Book> books = bookRepository.findByCategory(category);
        if (books.isEmpty()) {
            return "Không tìm thấy sách nào thuộc thể loại: " + category;
        }

        StringBuilder sb = new StringBuilder("Danh sách sách thể loại '" + category + "':\n");
        books.forEach(b -> sb.append(String.format(
                "- %s (tác giả: %s) — %,.0f VNĐ, còn %d cuốn\n",
                b.getTitle(), b.getAuthor(), b.getPrice(), b.getStock()
        )));
        return sb.toString();
    }

    /**
     * MCP Tool: Lấy đơn hàng theo trạng thái.
     * AI có thể gọi khi user hỏi "Liệt kê các đơn hàng gần đây"
     */
    @Tool(name = "getOrdersByStatus",
          description = "Lấy danh sách đơn hàng theo trạng thái: PENDING, COMPLETED, hoặc CANCELLED")
    public String getOrdersByStatus(
            @ToolParam(description = "Trạng thái đơn hàng: PENDING | COMPLETED | CANCELLED") String status) {

        List<Order> orders = orderRepository.findByStatus(status.toUpperCase());
        if (orders.isEmpty()) {
            return "Không có đơn hàng nào với trạng thái: " + status;
        }

        StringBuilder sb = new StringBuilder("Đơn hàng trạng thái '" + status + "':\n");
        orders.forEach(o -> sb.append(String.format(
                "- #%d | Khách: %s | Sách: %s | SL: %d | Tổng: %,.0f VNĐ | Ngày: %s\n",
                o.getId(), o.getCustomerName(), o.getBookTitle(),
                o.getQuantity(), o.getTotalPrice(), o.getOrderDate()
        )));
        return sb.toString();
    }

    /**
     * MCP Tool: Xuất báo cáo tổng hợp dạng Markdown.
     * AI có thể gọi khi user yêu cầu "Xuất báo cáo" hoặc "Tạo report"
     */
    @Tool(name = "exportReport",
          description = "Xuất báo cáo tổng hợp toàn bộ dữ liệu cửa hàng sách dưới dạng Markdown, " +
                        "bao gồm danh sách sách, đơn hàng, và thống kê doanh thu")
    public String exportReport() {
        List<Book> books = bookRepository.findAll();
        List<Order> orders = orderRepository.findAll();
        Double revenue = orderRepository.sumCompletedOrderRevenue();

        StringBuilder md = new StringBuilder();
        md.append("# 📚 BÁO CÁO CỬA HÀNG SÁCH\n");
        md.append("**Ngày tạo:** ").append(LocalDate.now()).append("\n\n");

        // --- Bảng sách ---
        md.append("## 1. Danh Sách Sách\n\n");
        md.append("| ID | Tên Sách | Tác Giả | Thể Loại | Giá (VNĐ) | Tồn Kho |\n");
        md.append("|----|----------|---------|----------|-----------|---------|\n");
        books.forEach(b -> md.append(String.format(
                "| %d | %s | %s | %s | %,.0f | %d |\n",
                b.getId(), b.getTitle(), b.getAuthor(),
                b.getCategory(), b.getPrice(), b.getStock()
        )));

        // --- Bảng đơn hàng ---
        md.append("\n## 2. Danh Sách Đơn Hàng\n\n");
        md.append("| ID | Khách Hàng | Tên Sách | SL | Tổng Tiền (VNĐ) | Trạng Thái | Ngày Đặt |\n");
        md.append("|----|-----------|----------|----|-----------------|------------|----------|\n");
        orders.forEach(o -> md.append(String.format(
                "| %d | %s | %s | %d | %,.0f | %s | %s |\n",
                o.getId(), o.getCustomerName(), o.getBookTitle(),
                o.getQuantity(), o.getTotalPrice(), o.getStatus(), o.getOrderDate()
        )));

        // --- Thống kê ---
        long completedCount = orders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count();
        long pendingCount   = orders.stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        long cancelledCount = orders.stream().filter(o -> "CANCELLED".equals(o.getStatus())).count();
        double totalRevenue = (revenue != null) ? revenue : 0.0;

        md.append("\n## 3. Thống Kê Tổng Hợp\n\n");
        md.append("| Chỉ Số | Giá Trị |\n");
        md.append("|--------|---------|\n");
        md.append(String.format("| Tổng số đầu sách | %d |\n", books.size()));
        md.append(String.format("| Tổng số đơn hàng | %d |\n", orders.size()));
        md.append(String.format("| Đơn hoàn thành | %d |\n", completedCount));
        md.append(String.format("| Đơn chờ xử lý | %d |\n", pendingCount));
        md.append(String.format("| Đơn đã huỷ | %d |\n", cancelledCount));
        md.append(String.format("| Doanh thu (COMPLETED) | %,.0f VNĐ |\n", totalRevenue));

        return md.toString();
    }

    /**
     * MCP Tool: Tìm kiếm sách theo từ khóa (tên sách hoặc tác giả).
     */
    @Tool(name = "searchBooks",
          description = "Tìm kiếm sách theo từ khóa trong tên tác giả")
    public String searchBooks(
            @ToolParam(description = "Từ khóa tìm kiếm theo tên tác giả") String keyword) {

        List<Book> results = bookRepository.findByAuthorContainingIgnoreCase(keyword);
        if (results.isEmpty()) {
            return "Không tìm thấy sách nào với từ khóa: " + keyword;
        }

        return results.stream()
                .map(b -> String.format("- \"%s\" — %s (%,.0f VNĐ)", b.getTitle(), b.getAuthor(), b.getPrice()))
                .collect(Collectors.joining("\n", "Kết quả tìm kiếm:\n", ""));
    }
}
