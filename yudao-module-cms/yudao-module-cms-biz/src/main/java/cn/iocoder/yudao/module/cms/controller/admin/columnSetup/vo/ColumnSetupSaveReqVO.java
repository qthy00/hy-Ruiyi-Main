package cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 栏目设置 新增/修改 Request VO")
@Data
public class ColumnSetupSaveReqVO {

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "信息管理")
    @NotEmpty(message = "栏目名称不能为空")
    private String className;

    @Schema(description = "栏目缩略图")
    private String classImage;

    @Schema(description = "栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    private String classPageKey;

    @Schema(description = "所属系统模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31491")
    @NotNull(message = "所属系统模型ID不能为空")
    private Integer modelId;

    @Schema(description = "列表模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16615")
    @NotNull(message = "列表模板ID不能为空")
    private Integer listTempId;

    @Schema(description = "内容模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29611")
    @NotNull(message = "内容模板ID不能为空")
    private Integer contentTempId;

    @Schema(description = "栏目点击数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "栏目点击数不能为空")
    private Integer onclick;

    @Schema(description = "栏目绑定域名", example = "https://www.iocoder.cn")
    private String classUrl;

    @Schema(description = "显示总记录数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示总记录数不能为空")
    private Integer maxNum;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "是否开启评论")
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿")
    private Boolean isOpenContribute;

    @Schema(description = "状态（0正常 1停用）", example = "2")
    private Boolean status;

    @Schema(description = "父栏目id", example = "3442")
    private Integer parentId;

    @Schema(description = "父栏目id合集【逗号分割】")
    private String parentList;

    @Schema(description = "子栏目id合集【逗号分割】")
    private String sonList;

    @Schema(description = "信息默认是否审核")
    private Boolean isChecked;

    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22435")
    private Integer id;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED, example = "信息")
    @NotEmpty(message = "栏目别名不能为空")
    private String classAliasName;

}