package com.Hospital.Management.System.dto;

public class DoctorStatsDTO {
	  private long totalPatients;
	    private long todayAppointments;
	    private long completedAppointments;
	    private long pendingPrescriptions;

	    // Getter and Setter Methods 

	    public long getTotalPatients() {
	        return totalPatients;
	    }

	    public void setTotalPatients(long totalPatients) {
	        this.totalPatients = totalPatients;
	    }

	    public long getTodayAppointments() {
	        return todayAppointments;
	    }

	    public void setTodayAppointments(long todayAppointments) {
	        this.todayAppointments = todayAppointments;
	    }

	    public long getCompletedAppointments() {
	        return completedAppointments;
	    }

	    public void setCompletedAppointments(long completedAppointments) {
	        this.completedAppointments = completedAppointments;
	    }

	    public long getPendingPrescriptions() {
	        return pendingPrescriptions;
	    }

	    public void setPendingPrescriptions(long pendingPrescriptions) {
	        this.pendingPrescriptions = pendingPrescriptions;
	    }

	    public DoctorStatsDTO() {
	    }

	    public DoctorStatsDTO(long totalPatients, long todayAppointments, long completedAppointments, long pendingPrescriptions) {
	        this.totalPatients = totalPatients;
	        this.todayAppointments = todayAppointments;
	        this.completedAppointments = completedAppointments;
	        this.pendingPrescriptions = pendingPrescriptions;
	    }

	    //  Optional: toString() for debugging 
	    @Override
	    public String toString() {
	        return "DoctorStatsDTO{" +
	                "totalPatients=" + totalPatients +
	                ", todayAppointments=" + todayAppointments +
	                ", completedAppointments=" + completedAppointments +
	                ", pendingPrescriptions=" + pendingPrescriptions +
	                '}';
	    }
	}
