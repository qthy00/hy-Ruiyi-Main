package cn.iocoder.yudao.module.cms.controller.admin.core.vo;

import cn.iocoder.yudao.module.cms.publish.IContentPathRule;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 04:09
 **/
@Schema(description = "管理后台 - 内容目录规则 Response VO")
@Data
public class ContentPathRuleVO {
    @Schema(description = "规则ID")
    private String id;
    @Schema(description = "规则名")
    private String name;

    public static ContentPathRuleVO newInstance(IContentPathRule contentPathRule) {
        ContentPathRuleVO vo = new ContentPathRuleVO();
        vo.setId(contentPathRule.getId());
        vo.setName(contentPathRule.getName());
        return vo;
    }
}
