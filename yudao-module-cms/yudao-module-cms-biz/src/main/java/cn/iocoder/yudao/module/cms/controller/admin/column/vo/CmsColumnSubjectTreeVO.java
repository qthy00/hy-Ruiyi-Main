package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/18 16:31
 **/
@Schema(description = "CMS - 栏目精简信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CmsColumnSubjectTreeVO {
    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目id")
    private Long id;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目名称")
    private String name;

    @Schema(description = "科目树", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("科目树")
    private List<CmsSubjectTreeVO> subjectTree;
}
