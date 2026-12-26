package com.airline.dao;

import java.util.List;
import com.airline.dto.Booking;

public interface BookingDao {

	public boolean bookTicket(Booking b);

	public boolean cancelBooking(String pnr, int uid);

	public List<Booking> getBookings(int uid);
}
