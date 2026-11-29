package org.example.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import org.example.common.DbBeanHandler;
import org.example.common.DbManager;
import org.example.model.Reader;

import java.sql.SQLException;
import java.util.List;

/**
 * 读者 DAO —— Phase3 新增
 * 列名映射：card_no→cardNo, phone→phone, create_time→createTime, status→status
 */
public class ReaderDao {

    private final QueryRunner runner = new QueryRunner(DbManager.getDataSource());

    public int insert(Reader reader) throws SQLException {
        String sql = "INSERT INTO reader (name, card_no, gender, phone, email, address, status, create_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
        return runner.update(sql,
                reader.getName(), reader.getCardNo(), reader.getGender(),
                reader.getPhone(), reader.getEmail(), reader.getAddress(),
                reader.getStatus() == null ? 1 : reader.getStatus()
        );
    }

    public List<Reader> findAll() throws SQLException {
        return runner.query("SELECT * FROM reader ORDER BY id DESC", DbBeanHandler.list(Reader.class));
    }

    public Reader findById(Integer id) throws SQLException {
        return runner.query("SELECT * FROM reader WHERE id=?", DbBeanHandler.one(Reader.class), id);
    }

    public Reader findByCardNo(String cardNo) throws SQLException {
        return runner.query("SELECT * FROM reader WHERE card_no=?", DbBeanHandler.one(Reader.class), cardNo);
    }

    /** 按姓名或借书证号模糊搜索 */
    public List<Reader> search(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String like = "%" + keyword.trim() + "%";
        String sql = "SELECT * FROM reader WHERE name LIKE ? OR card_no LIKE ? ORDER BY id DESC";
        return runner.query(sql, DbBeanHandler.list(Reader.class), like, like);
    }

    public int update(Reader reader) throws SQLException {
        String sql = "UPDATE reader SET name=?, card_no=?, gender=?, phone=?, email=?, " +
                     "address=?, status=? WHERE id=?";
        return runner.update(sql,
                reader.getName(), reader.getCardNo(), reader.getGender(),
                reader.getPhone(), reader.getEmail(), reader.getAddress(),
                reader.getStatus(), reader.getId()
        );
    }

    public int deleteById(Integer id) throws SQLException {
        return runner.update("DELETE FROM reader WHERE id=?", id);
    }

    public Long count() throws SQLException {
        return runner.query("SELECT COUNT(*) FROM reader", new ScalarHandler<>());
    }
}
