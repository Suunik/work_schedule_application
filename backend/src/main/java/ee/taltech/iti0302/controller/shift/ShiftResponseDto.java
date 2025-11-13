package ee.taltech.iti0302.controller.shift;

import lombok.Data;

import java.time.LocalTime;

@Data
public class ShiftResponseDto {
    private Integer id;
    private Integer employeeId;
    private Integer scheduleId;
    private LocalTime startTime;
    private LocalTime endTime;
}
