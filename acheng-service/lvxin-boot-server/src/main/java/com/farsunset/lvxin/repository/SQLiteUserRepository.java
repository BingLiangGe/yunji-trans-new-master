package com.farsunset.lvxin.repository;///*
// * Copyright 2013-2019 Xia Jun(3979434@qq.com).
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// *      http://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// *
// ***************************************************************************************
// *                                                                                     *
// *                        Website : http://www.farsunset.com                           *
// *                                                                                     *
// ***************************************************************************************
// */
//package com.farsunset.lvxin.repository;
//
//import com.farsunset.lvxin.model.User;
//import org.springframework.stereotype.Component;
//import org.sqlite.JDBC;
//
//import java.io.File;
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//import java.util.List;
//
//@Component
//public class SQLiteUserRepository {
//
//    private static final String USER_DBNAME = "user.db";
//    private File databaseFile;
//    private Connection connection;
//    private static final String USER_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + User.TABLE_NAME + "(account varchar(64) PRIMARY KEY,name varchar(64), telephone varchar(20), code varchar(64), email varchar(64), grade INTEGE, gender varchar(1),online varchar(1) , motto TEXT,feature varchar(32)  )";
//    private static final String USER_INSERT_SQL = "insert into " + User.TABLE_NAME + "(account,name,telephone,code,email,grade,gender,motto,feature) values(?,?,?,?,?,?,?,?,?)";
//    private static final String USER_UPDATE_SQL = "update  " + User.TABLE_NAME + " set name = ?,telephone = ?,code = ?,email = ?,grade = ?,gender = ?,motto = ?,feature = ? where account = ?";
//    private static final String USER_DELETE_SQL = "delete from " + User.TABLE_NAME + " where account = ?";
//    private static final String USER_CLEAR_SQL = "delete from " + User.TABLE_NAME;
//
//
//    /**
//     * 初始化用户数据sqlite文件，并创建用户表
//     *
//     * @param bucket sqlite文件目录
//     */
//    public void initDatabase(File bucket) {
//        try {
//            Class.forName(JDBC.class.getName());
//            databaseFile = new File(bucket, USER_DBNAME);
//            connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile);
//            executeSQL(USER_CREATE_TABLE);
//        } catch (Exception ignore) {
//        }
//    }
//
//    /**
//     * 获取存储用户数据的sqlite文件
//     */
//    public File getDatabaseFile() {
//        return databaseFile;
//    }
//
//    /**
//     * 添加一条用户数据到sqlite文件中
//     */
//    public void add(User user) {
//        try {
//            PreparedStatement statement = connection.prepareStatement(USER_INSERT_SQL);
//            connection.setAutoCommit(true);
//            statement.setString(9, user.getFeature());
//            statement.setString(8, user.getMotto());
//            statement.setString(7, user.getGender());
//            statement.setInt(6, user.getGrade() == null ? 0 : user.getGrade());
//            statement.setString(5, user.getEmail());
//            statement.setString(4, user.getCode().toString());
//            statement.setString(3, user.getTelephone());
//            statement.setString(2, user.getName());
//            statement.setString(1, user.getAccount());
//            statement.execute();
//        } catch (SQLException ignore) {
//        }
//    }
//
//    /**
//     * 删除一条用户数据到sqlite文件中
//     */
//    public void delete(String account) {
//        try {
//            PreparedStatement statement = connection.prepareStatement(USER_DELETE_SQL);
//            connection.setAutoCommit(true);
//            statement.setString(1, account);
//            statement.execute();
//        } catch (SQLException ignore) {
//        }
//    }
//
//    /**
//     * 修改一条用户数据到sqlite文件中
//     */
//    public void update(User user) {
//        try {
//            PreparedStatement statement = connection.prepareStatement(USER_UPDATE_SQL);
//            connection.setAutoCommit(true);
//            statement.setString(1, user.getName());
//            statement.setString(2, user.getTelephone());
//            statement.setString(3, user.getCode().toString());
//            statement.setString(4, user.getEmail());
//            statement.setInt(5, user.getGrade() == null ? 0 : user.getGrade());
//            statement.setString(6, user.getGender());
//            statement.setString(7, user.getMotto());
//            statement.setString(8, user.getFeature());
//            statement.setString(9, user.getAccount());
//            statement.execute();
//        } catch (SQLException ignore) {
//        }
//    }
//
//    /**
//     * 添加多条用户数据到sqlite文件中
//     */
//    public void save(List<User> list) {
//        try {
//            executeSQL(USER_CLEAR_SQL);
//            PreparedStatement statement = connection.prepareStatement(USER_INSERT_SQL);
//            connection.setAutoCommit(false);
//            for (User user : list) {
//                statement.setString(1, user.getAccount());
//                statement.setString(2, user.getName());
//                statement.setString(3, user.getTelephone());
//                statement.setString(4, user.getCode().toString());
//                statement.setString(5, user.getEmail());
//                statement.setInt(6, user.getGrade() == null ? 0 : user.getGrade());
//                statement.setString(7, user.getGender());
//                statement.setString(8, user.getMotto());
//                statement.setString(9, user.getFeature());
//                statement.addBatch();
//            }
//            statement.executeBatch();
//            connection.commit();
//            connection.setAutoCommit(true);
//        } catch (SQLException e) {
//            try {
//                connection.rollback();
//            } catch (SQLException ignore) {
//            }
//        }
//    }
//
//    private void executeSQL(String sql) {
//        try {
//            connection.createStatement().execute(sql);
//        } catch (SQLException ignore) {
//        }
//    }
//}
