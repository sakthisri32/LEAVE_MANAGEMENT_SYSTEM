package com.softnix.leavemanagement.repository;

import com.softnix.leavemanagement.entity.LeaveRequest;
import com.softnix.leavemanagement.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    /**
     * Retrieve all leave requests for a given employee ordered by fromDate descending.
     * Fulfills Innovation 5 (Useful Leave History).
     */
    List<LeaveRequest> findByEmployee_EmployeeIdOrderByFromDateDesc(Long employeeId);

    /**
     * Finds overlapping leaves for an employee with specified statuses (PENDING or APPROVED).
     * Overlap condition: (existingFromDate <= newToDate) AND (existingToDate >= newFromDate).
     * Fulfills Innovation 1 (Overlapping Leave Prevention).
     */
    @Query("SELECT lr FROM LeaveRequest lr " +
           "WHERE lr.employee.employeeId = :employeeId " +
           "AND lr.status IN :statuses " +
           "AND lr.fromDate <= :toDate " +
           "AND lr.toDate >= :fromDate")
    List<LeaveRequest> findOverlappingLeaves(
            @Param("employeeId") Long employeeId,
            @Param("statuses") Collection<LeaveStatus> statuses,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
