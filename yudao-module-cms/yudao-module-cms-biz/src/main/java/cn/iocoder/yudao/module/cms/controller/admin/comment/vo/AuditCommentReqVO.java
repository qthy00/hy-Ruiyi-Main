package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description 
 * @date 2025/5/27 03:50
 **/
@Data
public class AuditCommentReqVO {

     private Long userId;

     private Integer auditStatus;
}
