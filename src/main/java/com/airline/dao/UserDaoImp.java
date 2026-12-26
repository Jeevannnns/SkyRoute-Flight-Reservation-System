package com.airline.dao;
import java.sql.*;
import com.airline.dto.User;
public class UserDaoImp implements UserDao {
 public boolean insertUser(User u) {
  String sql="INSERT INTO users(name,phone,email,password) VALUES(?,?,?,?)";
  try(Connection c=Db.open(); PreparedStatement p=c.prepareStatement(sql)){
   p.setString(1,u.getName());p.setLong(2,u.getPhone());p.setString(3,u.getEmail());p.setString(4,Passwords.hash(u.getPassword()));
   return p.executeUpdate()==1;
  }catch(SQLIntegrityConstraintViolationException e){return false;}catch(SQLException e){throw Db.error(e);}
 }
 public User getUser(long phone,String password) {
  try(Connection c=Db.open(); PreparedStatement p=c.prepareStatement("SELECT * FROM users WHERE phone=?")){
   p.setLong(1,phone);
   try(ResultSet r=p.executeQuery()){
    if(!r.next()||!Passwords.verify(password,r.getString("password"))) return null;
    User u=new User();u.setUid(r.getInt("uid"));u.setName(r.getString("name"));u.setPhone(r.getLong("phone"));
    u.setEmail(r.getString("email"));u.setRole(r.getString("role"));u.setDate(r.getString("date"));return u;
   }
  }catch(SQLException e){throw Db.error(e);}
 }
 public boolean updateUser(User u) {
  boolean change=u.getPassword()!=null&&!u.getPassword().isEmpty();
  String sql=change?"UPDATE users SET name=?,email=?,password=? WHERE uid=?":"UPDATE users SET name=?,email=? WHERE uid=?";
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement(sql)){
   p.setString(1,u.getName());p.setString(2,u.getEmail());
   if(change){p.setString(3,Passwords.hash(u.getPassword()));p.setInt(4,u.getUid());}else p.setInt(3,u.getUid());
   return p.executeUpdate()==1;
  }catch(SQLException e){throw Db.error(e);}
 }
}
