package org.example.session12_pratice.controller;

import org.example.session12_pratice.entity.Book;
import org.example.session12_pratice.entity.Order;
import org.example.session12_pratice.service.BookStoreService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * =============================================================
 * BookStoreController — REST API Controller
 * =============================================================
 *
 * Cung cấp các endpoint:
 *
 *   GET  /api/books       → Danh sách sách (REST thuần)
 *   GET  /api/orders      → Danh sách đơn hàng (REST thuần)
 *   POST /api/chat        → Chat với AI (Ollama + MCP Tools)
 *   GET  /api/report      → Xuất báo cáo Markdown trực tiếp
 *
 * Endpoint /api/chat tích hợp Spring AI ChatClient,
 * AI model (Ollama) có thể tự động gọi các MCP Tool
 * để trả lời câu hỏi về dữ liệu cửa hàng.
 * =============================================================
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BookStoreController {

    private final BookStoreService bookStoreService;
    private final ChatClient chatClient;

    public BookStoreController(BookStoreService bookStoreService,
                               ChatClient.Builder chatClientBuilder,
                               @Qualifier("bookStoreToolProvider") ToolCallbackProvider toolCallbackProvider) {
        this.bookStoreService = bookStoreService;
        // Tạo ChatClient với Ollama và đăng ký MCP Tools từ BookStoreService
        this.chatClient = chatClientBuilder
                .defaultTools(toolCallbackProvider)
                .build();
    }

    // =========================================================
    // REST ENDPOINTS — Truy xuất dữ liệu trực tiếp từ DB
    // =========================================================

    /**
     * GET /api/books
     * Trả về toàn bộ danh sách sách
     */
    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookStoreService.getAllBooks();
    }

    /**
     * GET /api/orders
     * Trả về toàn bộ danh sách đơn hàng
     */
    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        return bookStoreService.getAllOrders();
    }

    /**
     * GET /api/report
     * Xuất báo cáo Markdown trực tiếp (không qua AI)
     */
    @GetMapping(value = "/report", produces = "text/plain;charset=UTF-8")
    public String getReport() {
        return bookStoreService.exportReport();
    }

    // =========================================================
    // AI CHAT ENDPOINT — Spring AI + Ollama + MCP Tools
    // =========================================================

    /**
     * POST /api/chat
     * Body: { "message": "Hiện có bao nhiêu đầu sách?" }
     *
     * AI (Ollama) sẽ tự động quyết định gọi MCP Tool phù hợp
     * để trả lời câu hỏi dựa trên dữ liệu thực từ H2 database.
     */
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.getOrDefault("message", "");

        if (userMessage.isBlank()) {
            return Map.of("error", "Vui lòng cung cấp nội dung câu hỏi trong field 'message'");
        }

        String systemPrompt = """
                Bạn là trợ lý AI của cửa hàng sách BookStore.
                Bạn có thể sử dụng các công cụ (tools) để:
                - Đếm số đầu sách (countBooks)
                - Xem sách theo thể loại (getBooksByCategory)
                - Xem đơn hàng theo trạng thái (getOrdersByStatus)
                - Tìm kiếm sách theo tác giả (searchBooks)
                - Xuất báo cáo tổng hợp (exportReport)
                
                Hãy trả lời bằng tiếng Việt, ngắn gọn và chính xác.
                """;

        String aiResponse = chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();

        return Map.of(
                "question", userMessage,
                "answer", aiResponse
        );
    }
}
