package cn.iocoder.yudao.module.cms.controller.admin.content.vo.question;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 软件类资讯表 - 正常信息 Response VO")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CmsQuestionVO extends ContentVO {

    private List<CmsQuestionDO> questionList;

    @Schema(description = "栏目科目信息")
    private List<CmsClassificationsRespVO> classifications;

    public static CmsQuestionVO newInstance(CmsContentDO content, List<CmsQuestionDO> questionList) {
        CmsQuestionVO vo = new CmsQuestionVO();
        vo.initByContent(content, true);
        vo.setQuestionList(questionList);
        return vo;
    }
}