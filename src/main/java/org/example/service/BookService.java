package org.example.service;

import org.example.dao.BookDao;
import org.example.model.Book;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 图书 Service —— 业务逻辑层
 *
 * 业务校验、事务控制（简单场景下这里把 DAO 异常包装成 RuntimeException）
 * 保持 DAO → Service → Servlet 三层解耦
 */
public class BookService {

    private final BookDao bookDao = new BookDao();

    /** 新增图书（带简单校验） */
    public void addBook(Book book) {
        // ========== 业务校验 ==========
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (book.getStock() == null || book.getStock() < 0) {
            book.setStock(0);
        }
        if (book.getPrice() == null || book.getPrice() < 0) {
            book.setPrice(0.0);
        }

        try {
            bookDao.insert(book);
        } catch (SQLException e) {
            throw new RuntimeException("新增图书失败：" + e.getMessage(), e);
        }
    }

    /** 查询全部 */
    public List<Book> listAll() {
        try {
            List<Book> list = bookDao.findAll();
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("查询图书列表失败：" + e.getMessage(), e);
        }
    }

    /** 按书名搜索 */
    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }
        try {
            List<Book> list = bookDao.searchByTitle(keyword.trim());
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("搜索失败：" + e.getMessage(), e);
        }
    }
}
