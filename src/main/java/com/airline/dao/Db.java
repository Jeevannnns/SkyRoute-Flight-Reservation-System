package com.airline.dao;
import java.sql.*;
import com.airline.connect.Connect;
final class Db {
 static Connection open() throws SQLException {
  Connection c = Connect.getConnect();
  if (c == null) throw new SQLException("Database connection unavailable");
  return c;
 }
 static RuntimeException error(SQLException e) { return new IllegalStateException("Database operation failed", e); }
}
