package org.example.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.example.common.DbBeanHandler;
import org.example.common.DbManager;
import org.example.model.Book;

import java.sql.SQLException;
import java.util.List;

/**
 * 图书 DAO —— 数据访问层
 *
 * 使用 Apache Commons DbUtils + Druid 连接池
 *
 * Bean 列名映射：publish_date → publishDate, create_time → createTime
 *   通过 DbBeanHandler.list() / DbBeanHandler.one() 自动完成下划线→驼峰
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
        return runner.query(sql, DbBeanHandler.list(Book.class));
    }

    /** 按 ID 查询 */
    public Book findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM book WHERE id = ?";
        return runner.query(sql, DbBeanHandler.one(Book.class), id);
    }

    /** 按书名模糊搜索 */
    public List<Book> searchByTitle(String keyword) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? ORDER BY id DESC";
        return runner.query(sql, DbBeanHandler.list(Book.class), "%" + keyword + "%");
    }

    /** 按作者模糊搜索 */
    public List<Book> searchByAuthor(String keyword) throws SQLException {
        String sql = "SELECT * FROM book WHERE author LIKE ? ORDER BY id DESC";
        return runner.query(sql, DbBeanHandler.list(Book.class), "%" + keyword + "%");
    }

    /** 按关键字同时匹配 书名/作者 */
    public List<Book> searchByKeyword(String keyword) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ? OR author LIKE ? ORDER BY id DESC";
        String like = "%" + keyword + "%";
        return runner.query(sql, DbBeanHandler.list(Book.class), like, like);
    }

    /** 修改图书 */
    public int update(Book book) throws SQLException {
        String sql = "UPDATE book SET title=?, author=?, isbn=?, publisher=?, " +
                     "publish_date=?, price=?, stock=?, description=? WHERE id=?";
        return runner.update(sql,
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublisher(),
                book.getPublishDate(),
                book.getPrice(),
                book.getStock(),
                book.getDescription(),
                book.getId()
        );
    }

    /** 删除图书 */
    public int deleteById(Integer id) throws SQLException {
        return runner.update("DELETE FROM book WHERE id=?", id);
    }

    /** 库存增减（默认 Connection） */
    public int updateStockDelta(Integer id, int delta) throws SQLException {
        String sql = "UPDATE book SET stock = GREATEST(stock + ?, 0) WHERE id=?";
        return runner.update(sql, delta, id);
    }

    /** 库存增减 —— 带 Connection 重载（Phase4 事务内借阅/归还用） */
    public int updateStockDelta(java.sql.Connection conn, Integer id, int delta) throws SQLException {
        String sql = "UPDATE book SET stock = GREATEST(stock + ?, 0) WHERE id=?";
        return runner.update(conn, sql, delta, id);
    }

    /** 总数 */
    public Long count() throws SQLException {
        return runner.query("SELECT COUNT(*) FROM book", new ScalarHandler<>());
    }
}
