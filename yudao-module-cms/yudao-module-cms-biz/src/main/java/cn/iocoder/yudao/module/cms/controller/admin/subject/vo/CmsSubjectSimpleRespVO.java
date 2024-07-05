package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterNodeVO;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 科目 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSubjectSimpleRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "科目名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("科目名")
    private String name;

}