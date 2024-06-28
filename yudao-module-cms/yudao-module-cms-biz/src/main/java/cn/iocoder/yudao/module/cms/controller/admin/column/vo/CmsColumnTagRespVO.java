package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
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
public class CmsColumnTagRespVO {
    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目id")
    private Long id;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目名称")
    private String name;

    @Schema(description = "所属数据表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属数据表")
    private String tableName;


    @Schema(description = "标签", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标签")
    private List<CmsSubjectRespVO> tagList;
}
