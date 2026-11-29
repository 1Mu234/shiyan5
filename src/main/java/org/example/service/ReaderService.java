package org.example.service;

import org.example.dao.BorrowRecordDao;
import org.example.dao.ReaderDao;
import org.example.model.Reader;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 读者 Service —— Phase3 新增
 * 业务校验 + 借阅记录关联校验
 */
public class ReaderService {

    private final ReaderDao readerDao = new ReaderDao();
    private final BorrowRecordDao borrowRecordDao = new BorrowRecordDao();

    // ============ 查询 ============

    public List<Reader> listAll() {
        try {
            List<Reader> list = readerDao.findAll();
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("查询读者列表失败：" + e.getMessage(), e);
        }
    }

    public List<Reader> search(String keyword) {
        try {
            List<Reader> list = readerDao.search(keyword);
            return list == null ? Collections.emptyList() : list;
        } catch (SQLException e) {
            throw new RuntimeException("搜索读者失败：" + e.getMessage(), e);
        }
    }

    public Reader getById(Integer id) {
        try {
            Reader r = readerDao.findById(id);
            if (r == null) {
                throw new IllegalArgumentException("读者不存在，ID=" + id);
            }
            return r;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("查询读者失败：" + e.getMessage(), e);
        }
    }

    // ============ 写 ============

    public void addReader(Reader reader) {
        validate(reader);
        // 借书证号唯一性校验
        try {
            Reader existed = readerDao.findByCardNo(reader.getCardNo());
            if (existed != null) {
                throw new IllegalArgumentException("借书证号已存在：" + reader.getCardNo());
            }
            readerDao.insert(reader);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("新增读者失败：" + e.getMessage(), e);
        }
    }

    public void updateReader(Reader reader) {
        if (reader.getId() == null) {
            throw new IllegalArgumentException("缺少读者 ID");
        }
        validate(reader);
        try {
            int rows = readerDao.update(reader);
            if (rows == 0) {
                throw new IllegalArgumentException("读者不存在，ID=" + reader.getId());
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("修改读者失败：" + e.getMessage(), e);
        }
    }

    /**
     * 删除读者 —— 有未归还借阅记录时禁止删除
     */
    public void deleteReader(Integer id) {
        if (id == null) throw new IllegalArgumentException("缺少读者 ID");
        try {
            if (borrowRecordDao.hasActiveByReaderId(id)) {
                throw new IllegalStateException("该读者仍有未归还图书，无法删除");
            }
            int rows = readerDao.deleteById(id);
            if (rows == 0) {
                throw new IllegalArgumentException("读者不存在，ID=" + id);
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("删除读者失败：" + e.getMessage(), e);
        }
    }

    private void validate(Reader reader) {
        if (reader.getName() == null || reader.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (reader.getCardNo() == null || reader.getCardNo().trim().isEmpty()) {
            throw new IllegalArgumentException("借书证号不能为空");
        }
        if (reader.getStatus() == null) reader.setStatus(1);
    }
}
