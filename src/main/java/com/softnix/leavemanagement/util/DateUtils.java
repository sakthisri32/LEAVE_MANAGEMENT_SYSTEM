package com.softnix.leavemanagement.util;

import com.softnix.leavemanagement.exception.InvalidLeaveRequestException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private DateUtils() {
        // Utility class
    }

    /**
     * Calculates the inclusive number of days between fromDate and toDate.
     * Throws InvalidLeaveRequestException if fromDate is after toDate or if dates are null.
     */
    public static int calculateRequestedDays(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null) {
            throw new InvalidLeaveRequestException("Both fromDate and toDate must be provided");
        }

        if (fromDate.isAfter(toDate)) {
            throw new InvalidLeaveRequestException(
                    String.format("fromDate (%s) cannot be after toDate (%s)", fromDate, toDate));
        }

        long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        if (days <= 0) {
            throw new InvalidLeaveRequestException("Calculated requestedDays must be greater than 0");
        }

        return (int) days;
    }
}
