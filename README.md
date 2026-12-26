

\# SkyRoute - Flight Reservation System



A Java Full Stack web application for managing flight

reservations, user accounts and flight inventory.



\## Features



\- User registration and login

\- Flight search and ticket booking

\- Unique PNR generation

\- Booking history and cancellation

\- Automatic seat availability management

\- User profile management

\- Role-based admin dashboard

\- Password hashing and session management



\## Technology Stack



\- Frontend: HTML5, CSS3, JavaScript, JSP

\- Backend: Java, Jakarta Servlets

\- Database: MySQL

\- Connectivity: JDBC

\- Architecture: MVC, DAO, DTO

\- Server: Apache Tomcat 10.1

\- IDE: Eclipse



\## Architecture



Browser → Servlet → DAO → JDBC → MySQL



Servlets process user requests, DAO classes handle database

operations, DTOs transfer data, and JSP renders the interface.



\## Installation



1\. Install Java 11 or newer, Eclipse, MySQL and Tomcat 10.1.

2\. Execute setup.sql in MySQL.

3\. Create a Dynamic Web Project named FlightBookingWeb.

4\. Copy the repository's src folder into the project.

5\. Add MySQL Connector/J to WEB-INF/lib.

6\. Configure DB\_USER and DB\_PASSWORD environment variables

&#x20;  before launching Eclipse and Tomcat.

7\. Run the project on Tomcat.



Open: http://localhost:8080/FlightBookingWeb/app



\## Security



\- PBKDF2 password hashing with random salts

\- Prepared statements

\- Session-based authentication

\- Role-based authorization

\- CSRF token validation

\- JDBC transaction management



\## Project Note



This is an educational full stack project using demonstration

flight schedules. No real airline APIs or payments are involved.



\## Author



Jeevan S



