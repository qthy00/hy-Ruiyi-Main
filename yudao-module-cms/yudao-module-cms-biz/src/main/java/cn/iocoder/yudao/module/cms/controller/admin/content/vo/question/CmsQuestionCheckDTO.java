package cn.iocoder.yudao.module.cms.controller.admin.content.vo.question;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/10 07:33
 **/
@Schema(description = "管理后台 - 题库审核表批量审核 Request VO")
@Data
public class CmsQuestionCheckDTO {

   /**
    * 题目归属
    */
   @NotEmpty(message = "题目归属不能为空")
   private List<CmsClassificationsReqVO> classifications;

   /**
    * 题目类型[0单项,1多选,2不定项,3判断,4填空,5简答,6案例,7复合]
    */
   private Integer sourceType;
   /**
    * 待审核Id
    */
   private List<Long> ids;
   /**
    * 数据范围
    */
   private String range;

}
