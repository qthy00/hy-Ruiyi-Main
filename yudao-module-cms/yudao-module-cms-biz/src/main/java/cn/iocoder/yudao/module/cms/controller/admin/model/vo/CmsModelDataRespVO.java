package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import cn.iocoder.yudao.module.cms.dal.dto.MetaModelField;
import cn.iocoder.yudao.module.cms.service.model.IMetaModelType;
import cn.iocoder.yudao.module.cms.utils.ModelUtils;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 02:26
 **/
@Schema(description = "管理后台 - 内容模型数据 Response VO")
@Data
public class CmsModelDataRespVO {

    @Schema(description = "标签", requiredMode = Schema.RequiredMode.REQUIRED)
    private String label;

    @Schema(description = "字段名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldName;

    @Schema(description = "字段类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldType;

    @Schema(description = "控件类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String controlType;

    @Schema(description = "校验规则")
    private List<Map<String, Object>> validations;

    @Schema(description = "选项")
    private List<Map<String, String>> options;

    private Object value;

    private Object valueObj;

}
