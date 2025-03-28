package cn.iocoder.yudao.module.cms.controller.admin.staticize.vo;

import cn.iocoder.yudao.module.staticize.tag.TagAttr;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 16:16
 **/
@Schema(description = "管理后台 - 模板标签 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTemplateTagVO {

    @Schema(description = "标签名", example = "文章正文数据标签")
    private String name;

    @Schema(description = "标签", example = "<@cms_article>")
    private String tagName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "属性")
    private List<TagAttr> tagAttrs;

    @Schema(description = "示例地址")
    private String demoLink;
}
