package com.system.entity.Work;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单完成凭证实体类
 * 对应数据库表：work_order_evidence
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("work_order_evidence")
public class WorkOrderEvidence implements Serializable {

    /**
     * 凭证ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long evidenceId;

    /**
     * 关联工单ID
     */
    @TableField("work_order_id")
    private Long workOrderId;

    /**
     * 提交人ID
     */
    @TableField("submitter_user_id")
    private Long submitterUserId;

    /**
     * 凭证文字内容/反馈说明
     */
    @TableField("evidence_content")
    private String evidenceContent;

    /**
     * 图片/文件凭证URL列表 (JSON格式)
     * 示例：["url1.jpg", "url2.pdf"]
     */
    @TableField("file_urls")
    private String fileUrls;

    /**
     * 提交时间
     */
    @TableField("submit_time")
    private LocalDateTime submitTime;
}