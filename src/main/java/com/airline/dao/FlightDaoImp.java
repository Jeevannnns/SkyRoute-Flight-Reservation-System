package com.airline.dao;
import java.sql.*;
import java.util.*;
import com.airline.dto.Flight;
public class FlightDaoImp implements FlightDao {
 private Flight map(ResultSet r)throws SQLException{
  Flight f=new Flight();f.setFid(r.getInt("fid"));f.setFlightNo(r.getString("flight_no"));f.setSource(r.getString("source"));
  f.setDestination(r.getString("destination"));f.setTravelDate(r.getString("travel_date"));f.setPrice(r.getDouble("price"));
  f.setTotalSeats(r.getInt("total_seats"));f.setAvailableSeats(r.getInt("available_seats"));return f;
 }
 public boolean insertFlight(Flight f){
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement("INSERT INTO flights(flight_no,source,destination,travel_date,price,total_seats,available_seats) VALUES(?,?,?,?,?,?,?)")){
   p.setString(1,f.getFlightNo());p.setString(2,f.getSource());p.setString(3,f.getDestination());p.setString(4,f.getTravelDate());
   p.setDouble(5,f.getPrice());p.setInt(6,f.getTotalSeats());p.setInt(7,f.getTotalSeats());return p.executeUpdate()==1;
  }catch(SQLIntegrityConstraintViolationException e){return false;}catch(SQLException e){throw Db.error(e);}
 }
 public boolean deleteFlight(int fid){
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement("DELETE FROM flights WHERE fid=? AND NOT EXISTS(SELECT 1 FROM bookings WHERE bookings.fid=flights.fid)")){
   p.setInt(1,fid);return p.executeUpdate()==1;
  }catch(SQLIntegrityConstraintViolationException e){return false;}catch(SQLException e){throw Db.error(e);}
 }
 public Flight getFlight(int fid){
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement("SELECT * FROM flights WHERE fid=?")){
   p.setInt(1,fid);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}
  }catch(SQLException e){throw Db.error(e);}
 }
 public List<Flight> getFlights(){return list("SELECT * FROM flights ORDER BY travel_date",null,null);}
 public List<Flight> searchFlights(String source,String destination){
  return list("SELECT * FROM flights WHERE LOWER(source)=LOWER(?) AND LOWER(destination)=LOWER(?) AND travel_date>=CURRENT_DATE ORDER BY travel_date",source,destination);
 }
 private List<Flight> list(String sql,String s,String d){
  List<Flight> result=new ArrayList<>();
  try(Connection c=Db.open();PreparedStatement p=c.prepareStatement(sql)){
   if(s!=null){p.setString(1,s);p.setString(2,d);}
   try(ResultSet r=p.executeQuery()){while(r.next())result.add(map(r));}return result;
  }catch(SQLException e){throw Db.error(e);}
 }
}
