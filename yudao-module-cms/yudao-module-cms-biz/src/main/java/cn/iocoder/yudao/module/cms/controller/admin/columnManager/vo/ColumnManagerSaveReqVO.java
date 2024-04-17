package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;


/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:24
 *
 *  代码说明：
 *      1.用户操作的 新增/修改 数据返回
 *      2.
 */


@Schema(description = "管理后台 - 栏目管理新增/修改 Request VO")
@Data
public class ColumnManagerSaveReqVO {
    @Schema(description = "栏目ID")
    private Long id;

    @Schema(description = "栏目父ID")
    private Long parentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目名称不能为空")
    private String className;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目别名不能为空")
    private String classAliasName;

//    @Schema(description = "栏目缩略图")
//    private String classImage;

    @Schema(description = "栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    private String classPageKey;

    @Schema(description = "所属系统模型ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer modelId;

    @Schema(description = "栏目绑定域名")
    private String classUrl;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer myOrder;

    @Schema(description = "是否需要审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否需要审核不能为空")
    private Boolean isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启评论不能为空")
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开放投稿不能为空")
    private Boolean isOpenContribute;

    @Schema(description = "状态")
    private Integer status;

}