package ee.taltech.iti0302.controller.schedule;

import java.time.LocalTime;

import lombok.Data;

@Data
public class ScheduleResponseDto {
    private Integer id;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer organizationId;
}
