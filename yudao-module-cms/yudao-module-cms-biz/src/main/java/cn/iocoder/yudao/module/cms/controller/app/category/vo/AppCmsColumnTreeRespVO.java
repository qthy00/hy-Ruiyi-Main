package cn.iocoder.yudao.module.cms.controller.app.category.vo;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 00:12
 **/
@Data
@Schema(description = "用户 APP - CMS栏目分类树 Response VO")
public class AppCmsColumnTreeRespVO extends AppCmsColumnRespVO{

    @Schema(description = "子栏目")
    private List<CmsColumnDO> children;

}
