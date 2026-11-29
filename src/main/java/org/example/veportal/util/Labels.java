package org.example.veportal.util;

import org.example.veportal.entity.AccountStatus;
import org.example.veportal.entity.ActivityKind;
import org.example.veportal.entity.AttendanceStatus;
import org.example.veportal.entity.MaterialType;
import org.example.veportal.entity.ParticipationLevel;
import org.example.veportal.entity.Role;
import org.example.veportal.entity.SessionStatus;
import org.example.veportal.exception.BusinessException;

public final class Labels {

    private Labels() {
    }

    public static String of(SessionStatus status) {
        return switch (status) {
            case UPCOMING, SCHEDULED -> "Scheduled";
            case OVERDUE -> "Overdue";
            case ONGOING -> "Ongoing";
            case COMPLETED -> "Completed";
            case CLOSED -> "Closed";
            case DRAFT -> "Draft";
        };
    }

    public static SessionStatus toSessionStatus(String label) {
        return switch (label) {
            case "Upcoming", "Scheduled" -> SessionStatus.SCHEDULED;
            case "Overdue" -> SessionStatus.OVERDUE;
            case "Ongoing" -> SessionStatus.ONGOING;
            case "Completed" -> SessionStatus.COMPLETED;
            case "Closed" -> SessionStatus.CLOSED;
            case "Draft" -> SessionStatus.DRAFT;
            default -> throw new BusinessException("Unknown session status: " + label);
        };
    }

    public static String of(AccountStatus status) {
        return switch (status) {
            case ACTIVE -> "Active";
            case INACTIVE -> "Inactive";
        };
    }

    public static AccountStatus toAccountStatus(String label) {
        return switch (label) {
            case "Active" -> AccountStatus.ACTIVE;
            case "Inactive" -> AccountStatus.INACTIVE;
            default -> throw new BusinessException("Unknown status: " + label);
        };
    }

    public static String of(AttendanceStatus status) {
        return switch (status) {
            case PRESENT -> "Present";
            case ABSENT -> "Absent";
        };
    }

    public static AttendanceStatus toAttendanceStatus(String label) {
        return switch (label) {
            case "Present" -> AttendanceStatus.PRESENT;
            case "Absent" -> AttendanceStatus.ABSENT;
            default -> throw new BusinessException("Unknown attendance status: " + label);
        };
    }

    public static String of(ParticipationLevel level) {
        return switch (level) {
            case NOT_RECORDED -> "Not Recorded";
            case LOW -> "Low";
            case MODERATE -> "Moderate";
            case HIGH -> "High";
        };
    }

    public static ParticipationLevel toParticipationLevel(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessException("Unknown participation level: " + label);
        }
        return switch (label.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "NOT RECORDED", "NOT_RECORDED" -> ParticipationLevel.NOT_RECORDED;
            case "LOW" -> ParticipationLevel.LOW;
            case "MODERATE" -> ParticipationLevel.MODERATE;
            case "HIGH" -> ParticipationLevel.HIGH;
            default -> throw new BusinessException("Unknown participation level: " + label);
        };
    }

    public static String of(MaterialType type) {
        return switch (type) {
            case LECTURE_NOTES -> "Lecture Notes";
            case SLIDES -> "Slides";
            case ASSIGNMENT_BRIEF -> "Assignment Brief";
            case READING_MATERIAL -> "Reading Material";
            case REFERENCE_PDF -> "Reference PDF";
        };
    }

    public static MaterialType toMaterialType(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessException("Unknown material type: " + label);
        }
        return switch (label.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "LECTURE NOTES", "LECTURE_NOTES" -> MaterialType.LECTURE_NOTES;
            case "SLIDES" -> MaterialType.SLIDES;
            case "ASSIGNMENT BRIEF", "ASSIGNMENT_BRIEF" -> MaterialType.ASSIGNMENT_BRIEF;
            case "READING MATERIAL", "READING_MATERIAL" -> MaterialType.READING_MATERIAL;
            case "REFERENCE PDF", "REFERENCE_PDF" -> MaterialType.REFERENCE_PDF;
            default -> throw new BusinessException("Unknown material type: " + label);
        };
    }

    public static String of(Role role) {
        return switch (role) {
            case GROUP_MENTOR, FACULTY -> "Group Mentor";
            case FACULTY_COORDINATOR, ADMIN -> "Faculty Coordinator";
            case TA -> "Teaching Assistant";
        };
    }

    public static String of(ActivityKind kind) {
        return switch (kind) {
            case ATTENDANCE -> "attendance";
            case LOG -> "log";
            case MATERIAL -> "material";
            case PARTICIPATION -> "participation";
            case TASK -> "task";
            case SESSION -> "session";
            case GROUP_MAPPING -> "group mapping";
        };
    }
}
