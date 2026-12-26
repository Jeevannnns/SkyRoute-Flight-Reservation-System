package com.airline.dto;

public class Booking {
	private int bid;
	private String pnr;
	private int uid;
	private int fid;
	private int seatsBooked;
	private double totalAmount;
	private String status;
	private String bookedOn;

	public int getBid() {
		return bid;
	}

	public void setBid(int bid) {
		this.bid = bid;
	}

	public String getPnr() {
		return pnr;
	}

	public void setPnr(String pnr) {
		this.pnr = pnr;
	}

	public int getUid() {
		return uid;
	}

	public void setUid(int uid) {
		this.uid = uid;
	}

	public int getFid() {
		return fid;
	}

	public void setFid(int fid) {
		this.fid = fid;
	}

	public int getSeatsBooked() {
		return seatsBooked;
	}

	public void setSeatsBooked(int seatsBooked) {
		this.seatsBooked = seatsBooked;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getBookedOn() {
		return bookedOn;
	}

	public void setBookedOn(String bookedOn) {
		this.bookedOn = bookedOn;
	}

	@Override
	public String toString() {
		return "Booking [PNR=" + pnr + ", flightId=" + fid + ", seats=" + seatsBooked + ", amount=" + totalAmount
				+ ", status=" + status + ", bookedOn=" + bookedOn + "]";
	}
}
