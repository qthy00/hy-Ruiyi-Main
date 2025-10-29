package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/29 10:33
 **/
@Schema(description = "用户App - 题库 - 更新AI处理结果 Request VO")
@Data
@ToString(callSuper = true)
public class CmsQuestionAISaveReqVO {

    @Schema(description = "题目信息ID")
    private Long contentId;

    @Schema(description = "是否为新增题目")
    private Boolean isNewer;

    @Schema(description = "题目列表")
    private List<BaseQuestionVO> questions;

    @Schema(description = "题目归属")
    private List<CmsClassificationsReqVO> classifications;

}