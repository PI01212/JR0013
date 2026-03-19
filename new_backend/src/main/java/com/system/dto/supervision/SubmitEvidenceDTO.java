package com.system.dto.supervision;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交凭证 DTO (目标用户操作)
 */
@Data
public class SubmitEvidenceDTO {
    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    @NotBlank(message = "反馈内容不能为空")
    private String evidenceContent;

    @NotEmpty(message = "至少上传一个凭证文件")
    private List<String> fileUrls; // 前端上传后返回的URL列表
}