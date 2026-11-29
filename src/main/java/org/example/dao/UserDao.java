package org.example.dao;

import org.apache.commons.dbutils.QueryRunner;
import org.example.common.DbBeanHandler;
import org.example.common.DbManager;
import org.example.model.User;

import java.sql.SQLException;

/**
 * 系统用户 DAO —— Phase5 登录鉴权用
 */
public class UserDao {

    private final QueryRunner runner = new QueryRunner(DbManager.getDataSource());

    public User findByUsername(String username) throws SQLException {
        return runner.query("SELECT * FROM user WHERE username=?", DbBeanHandler.one(User.class), username);
    }
}
