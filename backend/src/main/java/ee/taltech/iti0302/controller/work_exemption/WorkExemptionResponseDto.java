package ee.taltech.iti0302.controller.work_exemption;

import java.time.LocalTime;

import lombok.Data;

@Data
public class WorkExemptionResponseDto {
    private Integer id;
    private Integer employeeId;
    private LocalTime StartTime;
    private LocalTime EndTime;
}