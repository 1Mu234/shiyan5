package org.example.service;

import org.example.dao.BookDao;
import org.example.dao.BorrowRecordDao;
import org.example.model.Book;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 图书 Service —— 业务逻辑层
 *
 * Phase2 新增：修改 / 删除 / 按作者搜索
 * Phase4 预留：库存变更封装
 */
public class BookService {

    private final BookDao bookDao = new BookDao();
    private final BorrowRecordDao borrowRecordDao = new BorrowRecordDao();

    // ============ 查询 ============

    /** 查询全部 */
    public List<Book> listAll() {
        try {
            List<Book> list = bookDao.findAll();
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("查询图书列表失败：" + e.getMessage(), e);
        }
    }

    /** 按 ID 查询（编辑页回显用） */
    public Book getById(Integer id) {
        try {
            Book b = bookDao.findById(id);
            if (b == null) {
                throw new IllegalArgumentException("图书不存在，ID=" + id);
            }
            return b;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("查询图书失败：" + e.getMessage(), e);
        }
    }

    /** 按关键字搜索 —— 同时匹配 书名 + 作者 */
    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }
        try {
            List<Book> list = bookDao.searchByKeyword(keyword.trim());
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("搜索失败：" + e.getMessage(), e);
        }
    }

    /** 按作者单独搜索（保留入口，Servlet 可直接调用） */
    public List<Book> searchByAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            return listAll();
        }
        try {
            List<Book> list = bookDao.searchByAuthor(author.trim());
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("按作者搜索失败：" + e.getMessage(), e);
        }
    }

    // ============ 写操作 ============

    /** 新增图书 */
    public void addBook(Book book) {
        validate(book);
        try {
            bookDao.insert(book);
        } catch (SQLException e) {
            throw new RuntimeException("新增图书失败：" + e.getMessage(), e);
        }
    }

    /** 修改图书 */
    public void updateBook(Book book) {
        if (book.getId() == null) {
            throw new IllegalArgumentException("缺少图书 ID，无法修改");
        }
        validate(book);
        try {
            int rows = bookDao.update(book);
            if (rows == 0) {
                throw new IllegalArgumentException("图书不存在或已被删除，ID=" + book.getId());
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("修改图书失败：" + e.getMessage(), e);
        }
    }

    /** 删除图书 —— 有未归还借阅记录时禁止删除 */
    public void deleteBook(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("缺少图书 ID");
        }
        try {
            if (borrowRecordDao.hasActiveByBookId(id)) {
                throw new IllegalStateException("该图书存在未归还的借阅记录，无法删除");
            }
            int rows = bookDao.deleteById(id);
            if (rows == 0) {
                throw new IllegalArgumentException("图书不存在或已被删除，ID=" + id);
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("删除图书失败：" + e.getMessage(), e);
        }
    }

    /** 库存变更（Phase4 借阅/归还调用） */
    public int changeStock(Integer id, int delta) {
        if (id == null) {
            throw new IllegalArgumentException("缺少图书 ID");
        }
        try {
            return bookDao.updateStockDelta(id, delta);
        } catch (SQLException e) {
            throw new RuntimeException("库存更新失败：" + e.getMessage(), e);
        }
    }

    // ============ 共用校验 ============

    private void validate(Book book) {
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (book.getStock() == null || book.getStock() < 0) {
            book.setStock(0);
        }
        if (book.getPrice() == null || book.getPrice() < 0) {
            book.setPrice(0.0);
        }
    }
}
