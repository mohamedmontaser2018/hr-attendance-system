package com.hrattendance.notification;

public record NotificationEvent(Long userId, String subject, String message) {

    public static NotificationEvent leaveDecision(Long employeeUserId, boolean approved, String leaveTypeName) {
        String subject = approved ? "Leave request approved" : "Leave request rejected";
        String message = String.format("Your %s request has been %s.", leaveTypeName,
                approved ? "approved" : "rejected");
        return new NotificationEvent(employeeUserId, subject, message);
    }

    public static NotificationEvent overtimeDecision(Long employeeUserId, boolean approved) {
        String subject = approved ? "Overtime request approved" : "Overtime request rejected";
        String message = "Your overtime request has been " + (approved ? "approved." : "rejected.");
        return new NotificationEvent(employeeUserId, subject, message);
    }
}
