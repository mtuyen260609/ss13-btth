package org.example.session12_pratice.repository;

import org.example.session12_pratice.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository cho entity Book — truy xuất dữ liệu sách từ H2 database.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByCategory(String category);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByStockGreaterThan(int stock);
}
