package cn.iocoder.yudao.module.cms.controller.admin.content.vo.question;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dto.content.ContentDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/22 03:54
 **/
@Schema(description = "管理后台 - 题库审核表审核 Request VO")
@Data
public class CmsQuestionSaveDTO extends ContentDTO {

   private List<Long> contentIds;

   private List<CmsQuestionDO> questionList;


}
