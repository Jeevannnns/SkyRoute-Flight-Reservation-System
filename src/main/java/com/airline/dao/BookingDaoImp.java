package com.airline.dao;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import com.airline.dto.Booking;
public class BookingDaoImp implements BookingDao {
 private String pnr(){String a="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";StringBuilder s=new StringBuilder();SecureRandom r=new SecureRandom();for(int i=0;i<6;i++)s.append(a.charAt(r.nextInt(a.length())));return s.toString();}
 public boolean bookTicket(Booking b){
  if(b.getSeatsBooked()<1||b.getSeatsBooked()>9)return false;
  try(Connection c=Db.open()){
   c.setAutoCommit(false);
   try{
    BigDecimal price;
    try(PreparedStatement p=c.prepareStatement("SELECT price,available_seats FROM flights WHERE fid=? AND travel_date>=CURRENT_DATE FOR UPDATE")){
     p.setInt(1,b.getFid());try(ResultSet r=p.executeQuery()){
      if(!r.next()||r.getInt("available_seats")<b.getSeatsBooked()){c.rollback();return false;}price=r.getBigDecimal("price");
     }
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE flights SET available_seats=available_seats-? WHERE fid=?")){
     p.setInt(1,b.getSeatsBooked());p.setInt(2,b.getFid());if(p.executeUpdate()!=1){c.rollback();return false;}
    }
    BigDecimal total=price.multiply(BigDecimal.valueOf(b.getSeatsBooked()));b.setPnr(pnr());b.setTotalAmount(total.doubleValue());
    try(PreparedStatement p=c.prepareStatement("INSERT INTO bookings(pnr,uid,fid,seats_booked,total_amount,status) VALUES(?,?,?,?,?,'CONFIRMED')")){
     p.setString(1,b.getPnr());p.setInt(2,b.getUid());p.setInt(3,b.getFid());p.setInt(4,b.getSeatsBooked());p.setBigDecimal(5,total);
     if(p.executeUpdate()!=1){c.rollback();return false;}
    }
    c.commit();return true;
   }catch(SQLException e){c.rollback();if(e instanceof SQLIntegrityConstraintViolationException)return false;throw e;}
  }catch(SQLException e){throw Db.error(e);}
 }
 public boolean cancelBooking(String pnr,int uid){
  try(Connection c=Db.open()){
   c.setAutoCommit(false);
   try{
    int fid,seats;
    try(PreparedStatement p=c.prepareStatement("SELECT fid,seats_booked FROM bookings WHERE pnr=? AND uid=? AND status='CONFIRMED' FOR UPDATE")){
     p.setString(1,pnr);p.setInt(2,uid);try(ResultSet r=p.executeQuery()){if(!r.next()){c.rollback();return false;}fid=r.getInt("fid");seats=r.getInt("seats_booked");}
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE bookings SET status='CANCELLED' WHERE pnr=? AND uid=? AND status='CONFIRMED'")){
     p.setString(1,pnr);p.setInt(2,uid);if(p.executeUpdate()!=1){c.rollback();return false;}
    }
    try(PreparedStatement p=c.prepareStatement("UPDATE flights SET available_seats=available_seats+? WHERE fid=?")){
     p.setInt(1,seats);p.setInt(2,fid);if(p.executeUpdate()!=1){c.rollback();return false;}
    }
    c.commit();return true;
   }catch(SQLException e){c.rollback();throw e;}
  }catch(SQLException e){throw Db.error(e);}
 }
 public List<Booking> getBookings(int uid){
  List<Booking> list=new ArrayList<>();
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement("SELECT * FROM bookings WHERE uid=? ORDER BY bid DESC")){
   p.setInt(1,uid);try(ResultSet r=p.executeQuery()){while(r.next()){
    Booking b=new Booking();b.setBid(r.getInt("bid"));b.setUid(uid);b.setFid(r.getInt("fid"));b.setPnr(r.getString("pnr"));b.setSeatsBooked(r.getInt("seats_booked"));
    b.setTotalAmount(r.getDouble("total_amount"));b.setStatus(r.getString("status"));b.setBookedOn(r.getString("booked_on"));list.add(b);
   }}return list;
  }catch(SQLException e){throw Db.error(e);}
 }
}
