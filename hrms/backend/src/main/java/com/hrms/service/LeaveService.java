package com.hrms.service;

import com.hrms.dto.LeaveBalanceResponse;
import com.hrms.dto.LeaveCreateRequest;
import com.hrms.dto.LeaveResponse;
import com.hrms.dto.LeaveReviewRequest;
import com.hrms.entity.Employee;
import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveStatus;
import com.hrms.entity.LeaveType;
import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;
import com.hrms.exception.BusinessException;
import com.hrms.exception.NotFoundException;
import com.hrms.repository.LeaveRequestRepository;
import com.hrms.security.CurrentUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

@Service
public class LeaveService {

    private static final EnumSet<LeaveStatus> ACTIVE = EnumSet.of(LeaveStatus.PENDING, LeaveStatus.APPROVED);

    private final LeaveRequestRepository leaveRepository;
    private final CurrentUser currentUser;

    public LeaveService(LeaveRequestRepository leaveRepository, CurrentUser currentUser) {
        this.leaveRepository = leaveRepository;
        this.currentUser = currentUser;
    }

    /** Başlangıç ve bitiş dahil, hafta sonları hariç iş günü sayısı (resmi tatiller dahil değildir). */
    static int businessDays(LocalDate start, LocalDate end) {
        int count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
    }

    @Transactional
    public LeaveResponse create(LeaveCreateRequest r) {
        Employee employee = requireEmployee(currentUser.get());

        if (r.endDate().isBefore(r.startDate())) {
            throw new BusinessException("Bitiş tarihi başlangıç tarihinden önce olamaz");
        }
        if (r.startDate().getYear() != r.endDate().getYear()) {
            throw new BusinessException("İzin talebi aynı takvim yılı içinde olmalıdır");
        }
        int days = businessDays(r.startDate(), r.endDate());
        if (days == 0) {
            throw new BusinessException("Seçilen aralık yalnızca hafta sonlarından oluşuyor");
        }
        if (leaveRepository.existsOverlap(employee.getId(), ACTIVE, r.startDate(), r.endDate())) {
            throw new BusinessException("Bu tarihlerde çakışan bir izin talebiniz zaten var");
        }
        if (r.type() == LeaveType.ANNUAL) {
            LeaveBalanceResponse balance = balance(employee, r.startDate().getYear());
            if (days > balance.remaining()) {
                throw new BusinessException("Yetersiz yıllık izin bakiyesi. Kalan: " + balance.remaining() + " gün");
            }
        }

        LeaveRequest l = new LeaveRequest();
        l.setEmployee(employee);
        l.setType(r.type());
        l.setStartDate(r.startDate());
        l.setEndDate(r.endDate());
        l.setDays(days);
        l.setReason(r.reason());
        return LeaveResponse.of(leaveRepository.save(l));
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> myRequests() {
        Employee employee = requireEmployee(currentUser.get());
        return leaveRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream().map(LeaveResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public LeaveBalanceResponse myBalance(Integer year) {
        Employee employee = requireEmployee(currentUser.get());
        return balance(employee, year != null ? year : LocalDate.now().getYear());
    }

    /** ADMIN/HR tüm bekleyen talepleri, MANAGER yalnızca ekibinin bekleyen taleplerini görür. */
    @Transactional(readOnly = true)
    public List<LeaveResponse> pending() {
        UserAccount user = currentUser.get();
        List<LeaveRequest> list;
        if (user.getRole() == Role.MANAGER) {
            Employee me = requireEmployee(user);
            list = leaveRepository.findByStatusAndEmployeeManagerIdOrderByCreatedAtAsc(LeaveStatus.PENDING, me.getId());
        } else {
            list = leaveRepository.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING);
        }
        return list.stream().map(LeaveResponse::of).toList();
    }

    @Transactional
    public LeaveResponse review(Long id, LeaveReviewRequest r) {
        UserAccount reviewer = currentUser.get();
        LeaveRequest l = leaveRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("İzin talebi bulunamadı: " + id));

        if (l.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Yalnızca bekleyen talepler sonuçlandırılabilir");
        }
        Employee requester = l.getEmployee();
        if (reviewer.getEmployee() != null && reviewer.getEmployee().getId().equals(requester.getId())) {
            throw new AccessDeniedException("Kendi talebinizi sonuçlandıramazsınız");
        }
        if (reviewer.getRole() == Role.MANAGER) {
            Employee manager = requester.getManager();
            boolean isTeamMember = manager != null && reviewer.getEmployee() != null
                    && manager.getId().equals(reviewer.getEmployee().getId());
            if (!isTeamMember) {
                throw new AccessDeniedException("Yalnızca kendi ekibinizin taleplerini sonuçlandırabilirsiniz");
            }
        } else if (reviewer.getRole() != Role.ADMIN && reviewer.getRole() != Role.HR) {
            throw new AccessDeniedException("Bu işlem için yetkiniz yok");
        }

        l.setStatus(Boolean.TRUE.equals(r.approve()) ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        l.setReviewedBy(reviewer.getUsername());
        l.setReviewNote(r.note());
        l.setReviewedAt(Instant.now());
        return LeaveResponse.of(l);
    }

    @Transactional
    public LeaveResponse cancel(Long id) {
        Employee me = requireEmployee(currentUser.get());
        LeaveRequest l = leaveRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("İzin talebi bulunamadı: " + id));
        if (!l.getEmployee().getId().equals(me.getId())) {
            throw new AccessDeniedException("Yalnızca kendi talebinizi iptal edebilirsiniz");
        }
        boolean cancellable = l.getStatus() == LeaveStatus.PENDING
                || (l.getStatus() == LeaveStatus.APPROVED && l.getStartDate().isAfter(LocalDate.now()));
        if (!cancellable) {
            throw new BusinessException("Bu talep iptal edilemez");
        }
        l.setStatus(LeaveStatus.CANCELLED);
        return LeaveResponse.of(l);
    }

    private LeaveBalanceResponse balance(Employee employee, int year) {
        LocalDate from = LocalDate.of(year, 1, 1);
        LocalDate to = LocalDate.of(year, 12, 31);
        int used = leaveRepository.sumDays(employee.getId(), LeaveType.ANNUAL, LeaveStatus.APPROVED, from, to).intValue();
        int pending = leaveRepository.sumDays(employee.getId(), LeaveType.ANNUAL, LeaveStatus.PENDING, from, to).intValue();
        int entitlement = employee.getAnnualLeaveDays();
        return new LeaveBalanceResponse(year, entitlement, used, pending, entitlement - used - pending);
    }

    private Employee requireEmployee(UserAccount user) {
        if (user.getEmployee() == null) {
            throw new BusinessException("Hesabınıza bağlı bir personel kaydı yok");
        }
        return user.getEmployee();
    }
}
