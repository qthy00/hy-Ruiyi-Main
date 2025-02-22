package cn.iocoder.yudao.module.cms.controller.admin.staticize.vo;

import cn.iocoder.yudao.module.staticize.func.IFunction.FuncArg;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 16:19
 **/
@Schema(description = "管理后台 - 模板函数 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTemplateFuncVO {

    @Schema(description = "函数方法名", example = "catalogUrl")
    private String funcName;

    @Schema(description = "函数别名")
    private List<String> aliases;

    @Schema(description = "描述")
    private String desc;

    @Schema(description = "参数")
    private List<FuncArg> funcArgs;

    @Schema(description = "示例地址")
    private String demoLink;
}
