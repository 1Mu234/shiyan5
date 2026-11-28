package org.example.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 业务实体：Book（图书）
 *
 * 纯 POJO / JavaBean，实现 Serializable（Servlet 容器会话可能需要序列化）
 * 不依赖 javax.* / jakarta.* —— 保持模型层纯净
 */
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;           // 主键
    private String title;         // 书名
    private String author;        // 作者
    private String isbn;          // ISBN
    private String publisher;     // 出版社
    private Date publishDate;     // 出版日期
    private Double price;         // 价格
    private Integer stock;        // 库存
    private String description;   // 简介
    private Date createTime;      // 创建时间

    public Book() {}

    // ========== Getter / Setter ==========
    public Integer getId()          { return id; }
    public void setId(Integer id)   { this.id = id; }

    public String getTitle()        { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor()       { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn()         { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getPublisher()    { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public Date getPublishDate()    { return publishDate; }
    public void setPublishDate(Date publishDate) { this.publishDate = publishDate; }

    public Double getPrice()        { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStock()       { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getDescription()  { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getCreateTime()     { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', author='" + author + "'}";
    }
}
