package com.hrms.repository;

import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveStatus;
import com.hrms.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveStatus status);

    List<LeaveRequest> findByStatusAndEmployeeManagerIdOrderByCreatedAtAsc(LeaveStatus status, Long managerId);

    long countByStatus(LeaveStatus status);

    long countByStatusAndEmployeeManagerId(LeaveStatus status, Long managerId);

    long countByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LeaveStatus status, LocalDate today, LocalDate sameDay);

    /** Aynı çalışanın tarihleri çakışan aktif (bekleyen/onaylı) talebi var mı? */
    @Query("""
            select count(l) > 0 from LeaveRequest l
            where l.employee.id = :employeeId
              and l.status in :statuses
              and l.startDate <= :endDate
              and l.endDate >= :startDate
            """)
    boolean existsOverlap(@Param("employeeId") Long employeeId,
                          @Param("statuses") Collection<LeaveStatus> statuses,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate);

    @Query("""
            select coalesce(sum(l.days), 0) from LeaveRequest l
            where l.employee.id = :employeeId
              and l.type = :type
              and l.status = :status
              and l.startDate >= :from
              and l.endDate <= :to
            """)
    Long sumDays(@Param("employeeId") Long employeeId,
                 @Param("type") LeaveType type,
                 @Param("status") LeaveStatus status,
                 @Param("from") LocalDate from,
                 @Param("to") LocalDate to);
}
