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
//import com.farsunset.lvxin.model.Organization;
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
//public class SQLiteOrgRepository {
//	private static final String ORG_DBNAME = "org.db";
//	private File databaseFile;
//	private Connection connection;
//	private static final String ORG_CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + Organization.TABLE_NAME + "(code TEXT PRIMARY KEY,name TEXT, parentCode TEXT, sort INTEGE)";
//	private static final String ORG_INSERT_SQL = "insert into " + Organization.TABLE_NAME + "(code,name,parentCode,sort) values(?,?,?,?)";
//	private static final String ORG_UPDATE_SQL = "update " + Organization.TABLE_NAME + " set name = ?,parentCode = ?,sort = ? where code = ?";
//	private static final String ORG_DELETE_SQL = "delete from " + Organization.TABLE_NAME + " where code = ?";
//	private static final String ORG_CLEAR_SQL = "delete from " + Organization.TABLE_NAME;
//
//
//	/**
//	 * 初始化组织数据sqlite文件，并创建组织表
//	 * @param bucket sqlite文件目录
//	 */
//	public void initDatabase(File bucket) {
//		try {
//			Class.forName(JDBC.class.getName());
//			databaseFile = new File(bucket,ORG_DBNAME);
//			connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile);
//			executeSQL(ORG_CREATE_TABLE);
//		} catch (Exception ignore) {}
//
//
//	}
//
//
//	/**
//	 * 获取存储组织数据的sqlite文件
//	 */
//	public File getDatabaseFile(){
//		return databaseFile;
//	}
//
//
//	/**
//	 * 添加一条组织数据到sqlite文件中
//	 */
//	public void add(Organization org) {
//		try {
//			PreparedStatement statement = connection.prepareStatement(ORG_INSERT_SQL);
//			connection.setAutoCommit(true);
//			statement.setString(1, org.getCode());
//			statement.setString(2, org.getName());
//			statement.setString(3, org.getParentCode());
//			statement.setInt(4, org.getSort());
//			statement.execute();
//		} catch (SQLException ignore) {}
//	}
//
//	/**
//	 * 修改一条组织数据到sqlite文件中
//	 */
//	public void update(Organization org) {
//		try {
//			PreparedStatement statement = connection.prepareStatement(ORG_UPDATE_SQL);
//			connection.setAutoCommit(true);
//			int i = 1;
//			statement.setString(i++, org.getName());
//			statement.setString(i++, org.getParentCode());
//			statement.setInt(i++, org.getSort());
//			statement.setString(i, org.getCode());
//			statement.execute();
//		} catch (SQLException ignore) {}
//	}
//
//	/**
//	 * 从sqlite文件中删除一条组织数据
//	 */
//	public void delete(String code) {
//		try {
//			PreparedStatement statement = connection.prepareStatement(ORG_DELETE_SQL);
//			connection.setAutoCommit(true);
//			statement.setString(1,code);
//			statement.execute();
//		} catch (SQLException ignore) {}
//	}
//
//	/**
//	 * 添加多条组织数据到sqlite文件中
//	 */
//	public void add(List<Organization> list) {
//		try {
//			executeSQL(ORG_CLEAR_SQL);
//			PreparedStatement statement = connection.prepareStatement(ORG_INSERT_SQL);
//			connection.setAutoCommit(false);
//			for (Organization org : list) {
//				statement.setInt(4, org.getSort());
//				statement.setString(3, org.getParentCode());
//				statement.setString(2, org.getName());
//				statement.setString(1, org.getCode());
//				statement.addBatch();
//			}
//			statement.executeBatch();
//			connection.commit();
//			connection.setAutoCommit(true);
//		} catch (SQLException e) {
//			try {
//				connection.rollback();} catch (SQLException ignore) {}
//		}
//	}
//
//	private void executeSQL(String  sql) {
//		try {
//			connection.createStatement().execute(sql);
//		} catch (SQLException ignore) {}
//	}
//}
