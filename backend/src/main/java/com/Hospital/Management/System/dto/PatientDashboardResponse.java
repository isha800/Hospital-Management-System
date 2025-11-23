package com.Hospital.Management.System.dto;
import java.util.List;
import java.util.Map;

public class PatientDashboardResponse {

    private Map<String, Object> nextAppointment;
    private int totalAppointments;
    private Map<String, Object> assignedDoctor;
    private List<Map<String, Object>> notifications; //  FIXED TYPE
    private int unreadCount;

    // Getters and Setters

    public Map<String, Object> getNextAppointment() {
        return nextAppointment;
    }

    public void setNextAppointment(Map<String, Object> nextAppointment) {
        this.nextAppointment = nextAppointment;
    }

    public int getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(int totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public Map<String, Object> getAssignedDoctor() {
        return assignedDoctor;
    }

    public void setAssignedDoctor(Map<String, Object> assignedDoctor) {
        this.assignedDoctor = assignedDoctor;
    }

    public List<Map<String, Object>> getNotifications() { return notifications; }  // FIXED TYPE
    public void setNotifications(List<Map<String, Object>> notifications) { this.notifications = notifications; }  // ✅ FIXED TYPE

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
}