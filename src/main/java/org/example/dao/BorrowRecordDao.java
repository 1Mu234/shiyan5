package org.example.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.example.common.DbManager;
import org.example.model.BorrowRecord;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 借阅记录 DAO —— Phase3 新增
 *
 * Phase4 借阅/归还的事务控制：Service 层用 DbManager.getConnection() 拿 Connection，
 * 手动 setAutoCommit(false)，然后把 Connection 传入 runner.update(conn, ...) 方法
 * （DbUtils 的 QueryRunner.update 有 Connection 重载）
 */
public class BorrowRecordDao {

    private final QueryRunner runner = new QueryRunner(DbManager.getDataSource());

    /** 新增（无事务参数，简单版） */
    public int insert(BorrowRecord rec) throws SQLException {
        String sql = "INSERT INTO borrow_record " +
                     "(book_id, reader_id, borrow_date, due_date, status, note) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        return runner.update(sql,
                rec.getBookId(), rec.getReaderId(),
                rec.getBorrowDate(), rec.getDueDate(),
                rec.getStatus() == null ? "BORROWED" : rec.getStatus(),
                rec.getNote()
        );
    }

    /** 带 Connection 重载（事务内用）—— Phase4 专用 */
    public int insert(java.sql.Connection conn, BorrowRecord rec) throws SQLException {
        String sql = "INSERT INTO borrow_record " +
                     "(book_id, reader_id, borrow_date, due_date, status, note) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        return runner.update(conn, sql,
                rec.getBookId(), rec.getReaderId(),
                rec.getBorrowDate(), rec.getDueDate(),
                rec.getStatus() == null ? "BORROWED" : rec.getStatus(),
                rec.getNote()
        );
    }

    /** 全部记录（带 bookTitle / readerName 展示字段） */
    public List<BorrowRecord> findAllWithDetail() throws SQLException {
        String sql = "SELECT r.*, b.title AS book_title, rd.name AS reader_name " +
                     "FROM borrow_record r " +
                     "LEFT JOIN book b    ON r.book_id   = b.id " +
                     "LEFT JOIN reader rd ON r.reader_id = rd.id " +
                     "ORDER BY r.id DESC";
        List<Map<String, Object>> rows = runner.query(sql, new org.apache.commons.dbutils.handlers.MapListHandler());
        return mapRows(rows);
    }

    /** 按读者查（带明细） */
    public List<BorrowRecord> findByReaderWithDetail(Integer readerId) throws SQLException {
        String sql = "SELECT r.*, b.title AS book_title, rd.name AS reader_name " +
                     "FROM borrow_record r " +
                     "LEFT JOIN book b    ON r.book_id   = b.id " +
                     "LEFT JOIN reader rd ON r.reader_id = rd.id " +
                     "WHERE r.reader_id=? ORDER BY r.id DESC";
        List<Map<String, Object>> rows = runner.query(sql, new org.apache.commons.dbutils.handlers.MapListHandler(), readerId);
        return mapRows(rows);
    }

    /** 某图书是否存在未归还记录（删除图书前校验用） */
    public boolean hasActiveByBookId(Integer bookId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE book_id=? AND status='BORROWED'";
        Long c = runner.query(sql, new org.apache.commons.dbutils.handlers.ScalarHandler<>(), bookId);
        return c != null && c > 0;
    }

    /** 某读者是否有未归还记录（删除读者前校验用） */
    public boolean hasActiveByReaderId(Integer readerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE reader_id=? AND status='BORROWED'";
        Long c = runner.query(sql, new org.apache.commons.dbutils.handlers.ScalarHandler<>(), readerId);
        return c != null && c > 0;
    }

    public BorrowRecord findById(Integer id) throws SQLException {
        return runner.query("SELECT * FROM borrow_record WHERE id=?", new BeanHandler<>(BorrowRecord.class), id);
    }

    /** 归还（更新 return_date / status）—— 事务内用 */
    public int returnBook(java.sql.Connection conn, Integer id) throws SQLException {
        String sql = "UPDATE borrow_record SET return_date=CURDATE(), status='RETURNED' WHERE id=?";
        return runner.update(conn, sql, id);
    }

    /** 归还（无事务版本） */
    public int returnBook(Integer id) throws SQLException {
        String sql = "UPDATE borrow_record SET return_date=CURDATE(), status='RETURNED' WHERE id=?";
        return runner.update(sql, id);
    }

    // ========== Map → BorrowRecord 手动映射（DbUtils 没法自动把别名下划线转驼峰） ==========
    private List<BorrowRecord> mapRows(List<Map<String, Object>> rows) {
        List<BorrowRecord> list = new ArrayList<>();
        if (rows == null) return list;
        for (Map<String, Object> row : rows) {
            BorrowRecord r = new BorrowRecord();
            r.setId(toInt(row.get("id")));
            r.setBookId(toInt(row.get("book_id")));
            r.setReaderId(toInt(row.get("reader_id")));
            r.setBorrowDate((java.util.Date) row.get("borrow_date"));
            r.setDueDate(   (java.util.Date) row.get("due_date"));
            r.setReturnDate((java.util.Date) row.get("return_date"));
            r.setStatus((String) row.get("status"));
            r.setNote((String) row.get("note"));
            r.setBookTitle((String) row.get("book_title"));
            r.setReaderName((String) row.get("reader_name"));
            list.add(r);
        }
        return list;
    }

    private Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }
}
