package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectSimpleRespVO;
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


@Schema(description = "管理后台 - 栏目新增 Request VO")
@Data
public class CmsColumnSaveReqVO {
    @Schema(description = "栏目ID")
    private Long id;

    @Schema(description = "栏目父ID")
    private Long parentId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "绑定数据表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "所属数据表不能为空")
    private String tableName;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目名称不能为空")
    private String name;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目别名不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "栏目别名只能使用大小写字母、数字、下划线组合")
    private String alias;

    @Schema(description = "栏目简称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String aliasName;

    @Schema(description = "栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    private String classPageKey;

    @Schema(description = "栏目目录")
    @NotEmpty(message = "栏目目录不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "栏目别名只能使用大小写字母、数字、下划线组合")
    private String classUrl;

    @Schema(description = "栏目类型")
    @NotEmpty
    private String catalogType;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long myOrder;

    @Schema(description = "是否为终极栏目", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为终极栏目不能为空")
    private Boolean isLast;

    @Schema(description = "是否需要审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否需要审核不能为空")
    private Boolean isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启评论不能为空")
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开放投稿不能为空")
    private Boolean isOpenContribute;

    private List<CmsSubjectSimpleRespVO> subjects;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    private Boolean isSubjectsUpdated;
}