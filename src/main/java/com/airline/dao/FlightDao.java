package com.airline.dao;

import java.util.List;
import com.airline.dto.Flight;

public interface FlightDao {
    public boolean insertFlight(Flight f);

    public boolean deleteFlight(int fid);

    public Flight getFlight(int fid);

    public List<Flight> getFlights();

    public List<Flight> searchFlights(String source, String destination);
}
