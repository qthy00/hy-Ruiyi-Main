package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-25 16:57
 **/
@Schema(description = "CMS - 科目章节树 Response VO")
@Data
public class CmsSubjectTreeVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "名字", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 子节点
     */
    private List<CmsSubjectTreeVO> children;
}
