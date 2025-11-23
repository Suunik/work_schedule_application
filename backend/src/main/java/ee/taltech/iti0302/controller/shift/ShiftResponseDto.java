package ee.taltech.iti0302.controller.shift;

import lombok.Data;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Data Transfer Object for shift information")
public class ShiftResponseDto {
    @Schema(description = "Id of the shift", example = "1")
    private Integer id;
    @Schema(description = "Employee id that the shift belongs to", example = "1")
    private Integer employeeId;
    @Schema(description = "Schedule that the shift belongs to", example = "1")
    private Integer scheduleId;
    @Schema(description = "Start time of the shift", example = "09:00:00")
    private LocalDateTime startTime;
    @Schema(description = "End time of the shift", example = "12:00:00")
    private LocalDateTime endTime;
}
