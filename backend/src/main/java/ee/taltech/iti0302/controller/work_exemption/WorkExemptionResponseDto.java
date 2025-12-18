package ee.taltech.iti0302.controller.work_exemption;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for work exemption information")
public class WorkExemptionResponseDto {
    @Schema(description = "Id of the work exemption", example = "1")
    private Integer id;
    @Schema(description = "Id of the employee that work exemption belongs to", example = "1")
    private Integer employeeId;
    @Schema(description = "Start time of the work exemption", example = "09:00:00")
    private LocalDateTime startTime;
    @Schema(description = "End time of the work exemption", example = "12:00:00")
    private LocalDateTime endTime;
    @Schema(description = "Reason for the exemption", example = "sick day")
    private String exemptionReason;
}