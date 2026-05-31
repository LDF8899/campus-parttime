package com.campus.parttime.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobPublishDto {

    @NotBlank(message = "岗位标题不能为空")
    private String title;

    @NotBlank(message = "岗位描述不能为空")
    private String description;

    private String salary;

    private String location;

    private Double latitude;

    private Double longitude;

    private String requirements;
}
