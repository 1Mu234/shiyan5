package org.example.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统用户（管理员账号）—— Phase5 登录鉴权用
 * 传统做法：密码加盐 MD5，这里先上简单版（MD5 明文对比）
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private Date createTime;

    public User() {}

    public Integer getId()         { return id; }
    public void setId(Integer id)  { this.id = id; }

    public String getUsername()    { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword()    { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRealName()    { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getRole()        { return role; }
    public void setRole(String role) { this.role = role; }

    public Date getCreateTime()    { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
