package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectSimpleRespVO;
import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:23
 *
 *  代码说明：
 *      1.响应数据返回
 *      2.
 */


@Schema(description = "管理后台 - 栏目管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsColumnRespVO {

    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目id")
    private Long id;

    @Schema(description = "父栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("父栏目id")
    private Long parentId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目名称")
    private String name;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目别名")
    private String aliasName;

    @Schema(description = "所属数据表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属数据表")
    private String tableName;

    @Schema(description = "父栏目id合集【逗号分割】")
    @ExcelProperty("父栏目id合集【逗号分割】")
    private String parentList;

    @Schema(description = "子栏目id合集【逗号分割】")
    @ExcelProperty("子栏目id合集【逗号分割】")
    private String sonList;

    @Schema(description = "科目")
    @ExcelProperty("科目")
    private List<CmsSubjectSimpleRespVO> subjects;

    @Schema(description = "栏目简介")
    @ExcelProperty("栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    @ExcelProperty("栏目页关键字")
    private String classPageKey;

    @Schema(description = "栏目点击数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目点击数")
    private Long onclick;

    @Schema(description = "栏目绑定域名")
    @ExcelProperty("栏目绑定域名")
    private String classUrl;

    @Schema(description = "显示总记录数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer myOrder;


    @Schema(description = "是否为终极栏目", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否为终极栏目", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isLast;

    @Schema(description = "是否需要审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否需要审核", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启评论", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开放投稿", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenContribute;

    @Schema(description = "状态")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}