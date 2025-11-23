package ee.taltech.iti0302.service;

import ee.taltech.iti0302.controller.shift.ShiftResponseDto;
import ee.taltech.iti0302.mapper.ShiftMapper;
import ee.taltech.iti0302.repository.shift.Shift;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import ee.taltech.iti0302.repository.shift.ShiftSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftService {
    private final ShiftRepository shiftRepository;
    private final ShiftMapper shiftMapper;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Shift not found";

    public List<ShiftResponseDto> getShiftsByEmployeeId(Integer employeeId) {
        List<Shift> shifts = shiftRepository.findByEmployeeId(employeeId);
        return shiftMapper.mapToDto(shifts);
    }

    public List<ShiftResponseDto> getShiftsByScheduleId(Integer scheduleId) {
        List<Shift> shifts = shiftRepository.findByScheduleId(scheduleId);
        return shiftMapper.mapToDto(shifts);
    }

    public boolean postShift(ShiftResponseDto shiftResponseDto) {
        shiftRepository.save(shiftMapper.toEntity(shiftResponseDto));
        return true;
    }

    public void deleteShift(Integer shiftId) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        shiftRepository.delete(shift);
    }

    public void updateShift(Integer shiftId, ShiftResponseDto request) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        shiftMapper.updateEntityFromDto(request, shift);
        shiftRepository.save(shift);
    }

    public List<ShiftResponseDto> getFutureShiftsByEmployeeId(Integer employeeId) {
        List<Shift> shifts = shiftRepository.findAll(ShiftSpecifications.hasEmployeeId(employeeId)
                .and(ShiftSpecifications.hasFutureDate()));
        return shiftMapper.mapToDto(shifts);
    }
}
