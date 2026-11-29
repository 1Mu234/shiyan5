package org.example.service;

import org.example.common.DbManager;
import org.example.dao.BookDao;
import org.example.dao.BorrowRecordDao;
import org.example.dao.ReaderDao;
import org.example.model.Book;
import org.example.model.BorrowRecord;
import org.example.model.Reader;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 借阅 Service —— Phase4 新增
 *
 * 核心业务：
 *   borrow(bookId, readerId)  —— 借阅登记：校验 → 减库存 → 写记录，同一事务内
 *   return(recordId)           —— 归还登记：更新记录 → 加库存，同一事务内
 *
 * 事务方案：
 *   DbUtils 本身不自动事务，需手动 Connection.setAutoCommit(false)
 *   QueryRunner.update(Connection, sql, args) 支持传入同一个 Connection
 *   成功 commit，异常 rollback，finally close
 */
public class BorrowService {

    private final BookDao bookDao = new BookDao();
    private final ReaderDao readerDao = new ReaderDao();
    private final BorrowRecordDao borrowRecordDao = new BorrowRecordDao();

    /** 默认借阅期限（天） */
    private static final int DEFAULT_BORROW_DAYS = 30;

    // ============ 查询 ============

    public List<BorrowRecord> listAll() {
        try {
            List<BorrowRecord> list = borrowRecordDao.findAllWithDetail();
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("查询借阅记录失败：" + e.getMessage(), e);
        }
    }

    public List<BorrowRecord> listByReader(Integer readerId) {
        try {
            List<BorrowRecord> list = borrowRecordDao.findByReaderWithDetail(readerId);
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("查询读者借阅记录失败：" + e.getMessage(), e);
        }
    }

    // ============ 借阅（Phase4 核心） ============

    /**
     * 借阅图书 —— 事务：库存 -1 + 写借阅记录
     */
    public void borrow(Integer bookId, Integer readerId) {
        if (bookId == null)   throw new IllegalArgumentException("缺少图书 ID");
        if (readerId == null) throw new IllegalArgumentException("缺少读者 ID");

        Connection conn = null;
        boolean ok = false;
        try {
            // ==== 1. 先做前置校验（可在事务外，失败直接返回不占连接）====
            Book book = bookDao.findById(bookId);
            if (book == null) throw new IllegalArgumentException("图书不存在，ID=" + bookId);
            if (book.getStock() == null || book.getStock() <= 0) {
                throw new IllegalStateException("图书《" + book.getTitle() + "》库存不足，无法借阅");
            }
            Reader reader = readerDao.findById(readerId);
            if (reader == null) throw new IllegalArgumentException("读者不存在，ID=" + readerId);
            if (reader.getStatus() != null && reader.getStatus() == 0) {
                throw new IllegalStateException("读者《" + reader.getName() + "》已停用，无法借阅");
            }
            // 同书同一读者是否有未归还记录（防重复借出）
            // 这里简单放开，允许同书多本借出

            // ==== 2. 开事务 ====
            conn = DbManager.getConnection();
            conn.setAutoCommit(false);

            // ==== 3. 减库存 ====
            int rows = bookDao.updateStockDelta(conn, bookId, -1);
            if (rows == 0) {
                throw new IllegalStateException("库存更新失败，可能该书已被删除");
            }

            // ==== 4. 写借阅记录 ====
            BorrowRecord rec = new BorrowRecord();
            rec.setBookId(bookId);
            rec.setReaderId(readerId);
            Date today = new Date();
            rec.setBorrowDate(today);
            Calendar cal = Calendar.getInstance();
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_YEAR, DEFAULT_BORROW_DAYS);
            rec.setDueDate(cal.getTime());
            rec.setStatus("BORROWED");

            borrowRecordDao.insert(conn, rec);

            // ==== 5. 提交 ====
            conn.commit();
            ok = true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            throw new RuntimeException("借阅登记失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    if (!ok) { /* rollback 已在 catch 里做了，这里兜底 */ }
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    // ============ 归还（Phase4 核心） ============

    /**
     * 归还图书 —— 事务：更新记录 + 库存 +1
     */
    public void returnBook(Integer recordId) {
        if (recordId == null) throw new IllegalArgumentException("缺少借阅记录 ID");

        Connection conn = null;
        boolean ok = false;
        try {
            BorrowRecord rec = borrowRecordDao.findById(recordId);
            if (rec == null) throw new IllegalArgumentException("借阅记录不存在，ID=" + recordId);
            if ("RETURNED".equals(rec.getStatus())) {
                throw new IllegalStateException("该记录已归还，请勿重复操作");
            }

            conn = DbManager.getConnection();
            conn.setAutoCommit(false);

            // 更新记录为已归还
            borrowRecordDao.returnBook(conn, recordId);

            // 库存 +1
            bookDao.updateStockDelta(conn, rec.getBookId(), +1);

            conn.commit();
            ok = true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            throw new RuntimeException("归还登记失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
