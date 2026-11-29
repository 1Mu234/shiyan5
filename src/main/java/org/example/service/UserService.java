package org.example.service;

import org.example.dao.UserDao;
import org.example.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 用户 Service —— Phase5 登录鉴权用
 *
 * 密码存储：MD5 摘要（简化版教学项目，生产应 BCrypt）
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    /**
     * 登录验证
     * @return User 对象（不含明文密码），或 null 表示失败
     */
    public User login(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            throw new IllegalArgumentException("账号或密码不能为空");
        }
        try {
            User u = userDao.findByUsername(username.trim());
            if (u == null) return null;
            String inputHash = md5(rawPassword);
            if (!inputHash.equals(u.getPassword())) return null;
            // 把密码清掉再返回，避免页面意外显示
            u.setPassword(null);
            return u;
        } catch (Exception e) {
            throw new RuntimeException("登录校验失败：" + e.getMessage(), e);
        }
    }

    /** 明文 MD5（小写） */
    public static String md5(String src) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(src.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 计算失败：" + e.getMessage(), e);
        }
    }
}
