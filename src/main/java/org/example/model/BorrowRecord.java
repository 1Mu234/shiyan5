package org.example.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 借阅记录 —— Phase3 新增
 * 字段说明：
 *   borrow_date  借出日期
 *   due_date     应还日期
 *   return_date  实际归还日期（归还后才填）
 *   status       BORROWED / RETURNED / OVERDUE
 *
 * 关联：
 *   book_id   → Book.id
 *   reader_id → Reader.id
 *
 * 注意：实体里放 bookTitle / readerName 这样的"冗余展示字段"，方便列表页直接显示，
 * 不必再做二次查询。这是传统 JDBC 项目常用手法，类似 MyBatis 的 VO 或 DTO 展平。
 */
public class BorrowRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer bookId;
    private Integer readerId;
    private Date    borrowDate;
    private Date    dueDate;
    private Date    returnDate;
    private String  status;
    private String  note;

    // ========== 冗余展示字段（查询时 JOIN 填充，Bean 映射不到，需手动 set） ==========
    private String bookTitle;
    private String readerName;

    public BorrowRecord() {}

    // ========== Getter / Setter ==========
    public Integer getId()         { return id; }
    public void setId(Integer id)  { this.id = id; }

    public Integer getBookId()     { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }

    public Integer getReaderId()   { return readerId; }
    public void setReaderId(Integer readerId) { this.readerId = readerId; }

    public Date getBorrowDate()    { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }

    public Date getDueDate()       { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate()    { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public String getStatus()      { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote()        { return note; }
    public void setNote(String note) { this.note = note; }

    public String getBookTitle()   { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getReaderName()  { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }

    /** 状态中文 */
    public String getStatusText() {
        if (status == null) return "";
        switch (status) {
            case "BORROWED":  return "借阅中";
            case "RETURNED":  return "已归还";
            case "OVERDUE":   return "逾期未还";
            default:          return status;
        }
    }

    /** 是否借阅中（未归还） */
    public boolean isActive() {
        return !"RETURNED".equals(status);
    }
}
