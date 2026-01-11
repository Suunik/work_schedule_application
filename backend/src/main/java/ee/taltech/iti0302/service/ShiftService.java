package ee.taltech.iti0302.service;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.shift.ShiftResponseDto;
import ee.taltech.iti0302.exception.EntityExistsException;
import ee.taltech.iti0302.exception.TimeException;
import ee.taltech.iti0302.mapper.ShiftMapper;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import ee.taltech.iti0302.repository.shift.Shift;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import ee.taltech.iti0302.repository.shift.ShiftSpecifications;
import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftService {
    private final ShiftRepository shiftRepository;
    private final ShiftMapper shiftMapper;
    private final ScheduleRepository scheduleRepository;
    private final AuthenticationCheck authenticationCheck;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Shift not found";

    public List<ShiftResponseDto> getShiftsByEmployeeId(Integer employeeId) {
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(employeeId);
        List<Shift> shifts = shiftRepository.findByEmployeeId(employeeId);
        return shiftMapper.mapToDto(shifts);
    }

    public List<ShiftResponseDto> getShiftsByScheduleId(Integer scheduleId) {
        List<Shift> shifts = shiftRepository.findByScheduleId(scheduleId);

        if (shifts.isEmpty()) {
            return Collections.emptyList();
        }

        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(shifts.get(0).getEmployeeId());

        return shiftMapper.mapToDto(shifts);
    }

    public boolean postShift(ShiftResponseDto shiftResponseDto) {
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(shiftResponseDto.getEmployeeId());

        Schedule schedule = scheduleRepository.findById(shiftResponseDto.getScheduleId())
        .orElseThrow(() -> new EntityExistsException("Schedule not found"));

        LocalDateTime shiftStart = shiftResponseDto.getStartTime();
        LocalDateTime shiftEnd = shiftResponseDto.getEndTime();
        LocalDateTime scheduleStart = schedule.getStartTime();
        LocalDateTime scheduleEnd = schedule.getEndTime();

        if (shiftStart.isBefore(scheduleStart) || shiftEnd.isAfter(scheduleEnd)) {
            throw new TimeException("Shift time must be within the schedule's time range");
        }

        if (!shiftEnd.isAfter(shiftStart)) {
            throw new TimeException("Shift end time must be after start time");
        }

        Specification<Shift> spec = ShiftSpecifications.hasEmployeeId(shiftResponseDto.getEmployeeId())
            .and(ShiftSpecifications.overlaps(shiftStart, shiftEnd));


        boolean overlapExists = shiftRepository.count(spec) > 0;

        if (overlapExists) {
            throw new TimeException("Employee already has a shift during this time");
        }

        shiftRepository.save(shiftMapper.toEntity(shiftResponseDto));
        return true;
    }

    public void deleteShift(Integer shiftId) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(shift.getEmployeeId());
        shiftRepository.delete(shift);
    }

    public void updateShift(Integer shiftId, ShiftResponseDto request) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(shift.getEmployeeId());
        shiftMapper.updateEntityFromDto(request, shift);
        shiftRepository.save(shift);
    }

    public List<ShiftResponseDto> getFutureShiftsByEmployeeId(Integer employeeId) {
        List<Shift> shifts = shiftRepository.findAll(ShiftSpecifications.hasEmployeeId(employeeId)
                .and(ShiftSpecifications.hasFutureDate()));
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(shifts.getFirst().getEmployeeId());
        return shiftMapper.mapToDto(shifts);
    }
}
