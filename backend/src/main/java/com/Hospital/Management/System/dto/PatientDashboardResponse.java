package com.Hospital.Management.System.dto;
import java.util.List;
import java.util.Map;

public class PatientDashboardResponse {
    private Map<String, Object> nextAppointment;
    private int totalAppointments;
    private Map<String, Object> assignedDoctor;
    private List<Map<String, String>> notifications;

    public Map<String, Object> getNextAppointment() { return nextAppointment; }
    public void setNextAppointment(Map<String, Object> nextAppointment) { this.nextAppointment = nextAppointment; }

    public int getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(int totalAppointments) { this.totalAppointments = totalAppointments; }

    public Map<String, Object> getAssignedDoctor() { return assignedDoctor; }
    public void setAssignedDoctor(Map<String, Object> assignedDoctor) { this.assignedDoctor = assignedDoctor; }

    public List<Map<String, String>> getNotifications() { return notifications; }
    public void setNotifications(List<Map<String, String>> notifications) { this.notifications = notifications; }
}