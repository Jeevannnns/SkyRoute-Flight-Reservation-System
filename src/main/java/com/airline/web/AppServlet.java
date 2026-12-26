package com.airline.web;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import com.airline.dao.*;
import com.airline.dto.*;
@WebServlet("/app")
public class AppServlet extends HttpServlet {
 private final UserDao users=new UserDaoImp();
 private final FlightDao flights=new FlightDaoImp();
 private final BookingDao bookings=new BookingDaoImp();
 private String param(HttpServletRequest r,String k){String v=r.getParameter(k);return v==null?"":v.trim();}
 private String secret(HttpServletRequest r,String k){String v=r.getParameter(k);return v==null?"":v;}
 private boolean size(String s,int max){return !s.isBlank()&&s.length()<=max;}
 private boolean email(String s){return size(s,80)&&s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");}
 private boolean password(String p){return p.length()>=8&&p.length()<=128;}
 private void flash(HttpServletRequest r,String message){r.getSession().setAttribute("flash",message);}
 private void go(HttpServletRequest r,HttpServletResponse s,String page)throws IOException{s.sendRedirect(r.getContextPath()+"/app?page="+page);}
 private User current(HttpServletRequest r){return (User)r.getSession().getAttribute("user");}
 private boolean admin(User u){return u!=null&&"ADMIN".equals(u.getRole());}
 private String csrf(HttpSession s){String c=(String)s.getAttribute("csrf");if(c==null){c=UUID.randomUUID().toString();s.setAttribute("csrf",c);}return c;}
 @Override protected void doGet(HttpServletRequest r,HttpServletResponse s)throws ServletException,IOException{
  s.setHeader("Cache-Control","no-store");s.setHeader("X-Content-Type-Options","nosniff");
  User u=current(r);String page=param(r,"page");if(page.isEmpty())page="flights";
  if(!Set.of("flights","signup","login","bookings","profile","admin").contains(page))page="flights";
  if(Set.of("bookings","profile","admin").contains(page)&&u==null){go(r,s,"login");return;}
  if("admin".equals(page)&&!admin(u)){s.sendError(403);return;}
  try{
   if("flights".equals(page)){String from=param(r,"source"),to=param(r,"destination");r.setAttribute("flights",from.isEmpty()||to.isEmpty()?flights.getFlights().stream().filter(f->!LocalDate.parse(f.getTravelDate()).isBefore(LocalDate.now())).collect(java.util.stream.Collectors.toList()):flights.searchFlights(from,to));}
   if("bookings".equals(page)){r.setAttribute("bookings",bookings.getBookings(u.getUid()));}
   if("admin".equals(page))r.setAttribute("flights",flights.getFlights());
  }catch(RuntimeException e){log("Database error",e);r.setAttribute("error","Unable to load database records. Check MySQL connection.");}
  r.setAttribute("page",page);r.setAttribute("csrf",csrf(r.getSession()));
  r.setAttribute("flash",r.getSession().getAttribute("flash"));r.getSession().removeAttribute("flash");
  r.getRequestDispatcher("/WEB-INF/views/app.jsp").forward(r,s);
 }
 @Override protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{
  r.setCharacterEncoding("UTF-8");HttpSession session=r.getSession();
  if(!csrf(session).equals(param(r,"csrf"))){s.sendError(403,"Invalid form token");return;}
  String action=param(r,"action");User u=current(r);String back="flights";
  if(!Set.of("signup","login").contains(action)&&u==null){go(r,s,"login");return;}
  if(Set.of("add","delete").contains(action)&&!admin(u)){s.sendError(403);return;}
  try{
   switch(action){
    case "signup":{
     back="signup";String name=param(r,"name"),phone=param(r,"phone"),mail=param(r,"email"),pw=secret(r,"password");
     if(!size(name,50)||!phone.matches("[0-9]{10}")||!email(mail)||!password(pw)||!pw.equals(secret(r,"confirm"))){flash(r,"Enter valid details and matching passwords (8–128 characters).");break;}
     User n=new User();n.setName(name);n.setPhone(Long.parseLong(phone));n.setEmail(mail);n.setPassword(pw);
     if(users.insertUser(n)){back="login";flash(r,"Account created. Sign in to continue.");}else flash(r,"That phone number is already registered.");break;
    }
    case "login":{
     back="login";String phone=param(r,"phone"),pw=secret(r,"password");
     User n=phone.matches("[0-9]{10}")&&password(pw)?users.getUser(Long.parseLong(phone),pw):null;
     if(n==null){flash(r,"Incorrect phone number or password.");break;}
     r.changeSessionId();session.removeAttribute("csrf");session.setAttribute("user",n);back="flights";flash(r,"Welcome, "+n.getName());break;
    }
    case "logout":session.invalidate();go(r,s,"flights");return;
    case "book":{
     Booking b=new Booking();b.setUid(u.getUid());b.setFid(Integer.parseInt(param(r,"fid")));b.setSeatsBooked(Integer.parseInt(param(r,"seats")));
     if(bookings.bookTicket(b)){back="bookings";flash(r,"Reservation confirmed. PNR: "+b.getPnr());}else flash(r,"Booking unavailable. Check seat quantity and availability.");break;
    }
    case "cancel":back="bookings";flash(r,bookings.cancelBooking(param(r,"pnr"),u.getUid())?"Reservation cancelled. Seats released.":"Booking is unavailable for cancellation.");break;
    case "profile":{
     back="profile";String name=param(r,"name"),mail=param(r,"email"),pw=secret(r,"password");
     if(!size(name,50)||!email(mail)||(!pw.isEmpty()&&!password(pw))){flash(r,"Enter valid profile details.");break;}
     if(users.getUser(u.getPhone(),secret(r,"currentPassword"))==null){flash(r,"Current password is incorrect.");break;}
     User n=new User();n.setUid(u.getUid());n.setName(name);n.setEmail(mail);n.setPassword(pw);
     if(users.updateUser(n)){u.setName(name);u.setEmail(mail);flash(r,"Profile updated.");}else flash(r,"Profile update failed.");break;
    }
    case "add":{
     back="admin";Flight f=new Flight();f.setFlightNo(param(r,"flightNo").toUpperCase(Locale.ROOT));f.setSource(param(r,"source"));f.setDestination(param(r,"destination"));f.setTravelDate(param(r,"date"));f.setPrice(Double.parseDouble(param(r,"price")));f.setTotalSeats(Integer.parseInt(param(r,"seats")));
     if(!size(f.getFlightNo(),10)||!size(f.getSource(),30)||!size(f.getDestination(),30)||f.getSource().equalsIgnoreCase(f.getDestination())||LocalDate.parse(f.getTravelDate()).isBefore(LocalDate.now())||!Double.isFinite(f.getPrice())||f.getPrice()<=0||f.getPrice()>99999999||f.getTotalSeats()<1||f.getTotalSeats()>1000){flash(r,"Enter valid flight details.");break;}
     flash(r,flights.insertFlight(f)?"Flight added.":"Flight could not be added.");break;
    }
    case "delete":back="admin";flash(r,flights.deleteFlight(Integer.parseInt(param(r,"fid")))?"Flight removed.":"Cannot remove a flight with bookings.");break;
    default:s.sendError(400);return;
   }
  }catch(IllegalArgumentException|java.time.DateTimeException e){flash(r,"Please check your input.");}
  catch(RuntimeException e){log("Request failed",e);flash(r,"Operation failed. Check MySQL connection or server console.");}
  go(r,s,back);
 }
}
