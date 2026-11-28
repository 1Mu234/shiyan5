package org.example.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.example.common.DbManager;
import org.example.model.Book;

import java.sql.SQLException;
import java.util.List;

/**
 * 图书 DAO —— 数据访问层
 *
 * 使用 Apache Commons DbUtils + Druid 连接池
 * 优势：比手写 JDBC 样板代码少很多，比 MyBatis 更轻量
 *
 * JavaEE8 兼容性：
 *   - 使用 javax.sql.DataSource（DbUtils 依赖 javax，Druid 兼容 javax/jakarta 双环境）
 *   - 不出现任何 jakarta.* 引用
 */
public class BookDao {

    private final QueryRunner runner = new QueryRunner(DbManager.getDataSource());

    /** 新增图书 */
    public int insert(Book book) throws SQLException {
        String sql = "INSERT INTO book (title, author, isbn, publisher, " +
                     "publish_date, price, stock, description, create_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";
        return runner.update(sql,
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublisher(),
                book.getPublishDate(),
                book.getPrice(),
                book.getStock(),
                book.getDescription()
        );
    }

    /** 查询全部 */
    public List<Book> findAll() throws SQLException {
        String sql = "SELECT * FROM book ORDER BY id DESC";
        return runner.query(sql, new BeanListHandler<>(Book.class));
    }

    /** 按 ID 查询 */
    public Book findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM book WHERE id = ?";
        return runner.query(sql, new BeanHandler<>(Book.class), id);
    }

    /** 按书名模糊搜索 */
    public List<Book> searchByTitle(String keyword) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? ORDER BY id DESC";
        return runner.query(sql, new BeanListHandler<>(Book.class),
                "%" + keyword + "%");
    }

    /** 总数 */
    public Long count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM book";
        return runner.query(sql, new ScalarHandler<>());
    }
}
