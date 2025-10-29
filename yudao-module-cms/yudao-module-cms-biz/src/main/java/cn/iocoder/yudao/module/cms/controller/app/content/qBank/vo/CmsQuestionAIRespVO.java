package cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/29 10:37
 **/
@Data
@Schema(description = "用户 APP - 在线工具库 Response VO")
public class CmsQuestionAIRespVO {

    @Schema(description = "题目信息")
    private AppQuestionAIVO questionData;

    @Schema(description = "归属信息")
    private Map<String, List<CmsSubjectTreeVO>> belong;



    @Data
    public static class AppQuestionAIVO extends BaseQuestionVO{

        @Schema(description = "题目归属")
        private List<CmsClassificationsReqVO> classifications;

        @Schema(description = "子问题")
        private List<BaseQuestionVO> subQuestions;
    }

}
