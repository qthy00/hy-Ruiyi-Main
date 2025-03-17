package cn.iocoder.yudao.module.cms.controller.admin.customForm.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/17 05:53
 **/
@Schema(description = "管理后台 - 自定义表单数据分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsCustomFormDataPageReqVO extends PageParam {

    @Schema(description = "ID")
    private Long formId;

    @Schema(description = "IP地址")
    private String ip;

}
