package org.example.session12_pratice.config;

import org.example.session12_pratice.service.BookStoreService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * =============================================================
 * McpServerConfig — Cấu hình MCP Server
 * =============================================================
 *
 * Config này đăng ký BookStoreService như một ToolCallbackProvider,
 * để Spring AI tự động scan các method có @Tool trong service
 * và expose chúng qua giao thức MCP.
 *
 * Khi MCP Client (hoặc AI model) kết nối vào server này,
 * họ sẽ thấy các tool: countBooks, getBooksByCategory,
 * getOrdersByStatus, exportReport, searchBooks.
 * =============================================================
 */
@Configuration
public class McpServerConfig {

    /**
     * Đăng ký toàn bộ @Tool methods trong BookStoreService
     * vào MCP Server thông qua ToolCallbackProvider.
     */
    @Bean
    public ToolCallbackProvider bookStoreToolProvider(BookStoreService bookStoreService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(bookStoreService)
                .build();
    }
}
