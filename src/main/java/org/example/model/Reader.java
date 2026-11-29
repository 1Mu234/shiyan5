package org.example.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 读者（借阅人）—— Phase3 新增
 * 纯 POJO / JavaBean，不依赖 javax.*
 */
public class Reader implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;          // 主键
    private String name;         // 姓名
    private String cardNo;       // 借书证号（唯一）
    private String gender;       // 性别
    private String phone;        // 电话
    private String email;        // 邮箱
    private String address;      // 住址
    private Integer status;      // 1=正常 0=停用
    private Date createTime;     // 登记时间

    public Reader() {}

    // ========== Getter / Setter ==========
    public Integer getId()          { return id; }
    public void setId(Integer id)   { this.id = id; }

    public String getName()         { return name; }
    public void setName(String name){ this.name = name; }

    public String getCardNo()       { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }

    public String getGender()       { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone()        { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail()        { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress()      { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getStatus()      { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Date getCreateTime()     { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    /** 便捷：状态中文 */
    public String getStatusText() {
        return (status != null && status == 1) ? "正常" : "停用";
    }
}
