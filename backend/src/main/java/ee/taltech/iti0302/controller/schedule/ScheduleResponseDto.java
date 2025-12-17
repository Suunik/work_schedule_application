package ee.taltech.iti0302.controller.schedule;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for Schedule information")
public class ScheduleResponseDto {
    @Schema(description = "Id of the schedule", example = "1")
    private Integer id;
    @Schema(description = "Start time of the schedule", example = "09:00:00")
    private LocalDateTime startTime;
    @Schema(description = "End time of the schedule", example = "12:00:00")
    private LocalDateTime endTime;
    @Schema(description = "Id of the organization the schedule belongs to", example = "1")
    private Integer organizationId;
    @Schema(description = "Name of the schedule", example = "1")
    private String name;
}
