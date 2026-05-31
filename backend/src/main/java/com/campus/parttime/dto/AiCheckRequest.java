package com.campus.parttime.dto;

import lombok.Data;

@Data
public class AiCheckRequest {

    /** 公司名称 */
    private String companyName;

    /** 统一社会信用代码 */
    private String creditCode;

    /** 岗位描述 */
    private String jobDescription;
}
