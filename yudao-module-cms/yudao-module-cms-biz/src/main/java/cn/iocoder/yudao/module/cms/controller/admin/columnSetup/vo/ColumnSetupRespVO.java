package cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 栏目设置  Response VO")
@Data
@ExcelIgnoreUnannotated
public class ColumnSetupRespVO {

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "信息管理")
    @ExcelProperty("栏目名称")
    private String className;

    @Schema(description = "栏目缩略图")
    @ExcelProperty("栏目缩略图")
    private String classImage;

    @Schema(description = "栏目简介")
    @ExcelProperty("栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    @ExcelProperty("栏目页关键字")
    private String classPageKey;

    @Schema(description = "所属系统模型ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31491")
    @ExcelProperty("所属系统模型ID")
    private Integer modelId;

    @Schema(description = "列表模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16615")
    @ExcelProperty("列表模板ID")
    private Integer listTempId;

    @Schema(description = "内容模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29611")
    @ExcelProperty("内容模板ID")
    private Integer contentTempId;

    @Schema(description = "栏目点击数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目点击数")
    private Integer onclick;

    @Schema(description = "栏目绑定域名", example = "https://www.iocoder.cn")
    @ExcelProperty("栏目绑定域名")
    private String classUrl;

    @Schema(description = "显示总记录数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序")
    @ExcelProperty("排序")
    private Integer myOrder;

    @Schema(description = "是否开启评论")
    @ExcelProperty(value = "是否开启评论", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿")
    @ExcelProperty(value = "是否开放投稿", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean isOpenContribute;

    @Schema(description = "状态（0正常 1停用）", example = "2")
    @ExcelProperty(value = "状态（0正常 1停用）", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean status;

    @Schema(description = "创建者")
    @ExcelProperty("创建者")
    private String creator;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新者")
    @ExcelProperty("更新者")
    private String updater;

    @Schema(description = "更新时间")
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "父栏目id", example = "3442")
    @ExcelProperty("父栏目id")
    private Integer parentId;

    @Schema(description = "父栏目id合集【逗号分割】")
    @ExcelProperty("父栏目id合集【逗号分割】")
    private String parentList;

    @Schema(description = "子栏目id合集【逗号分割】")
    @ExcelProperty("子栏目id合集【逗号分割】")
    private String sonList;

    @Schema(description = "信息默认是否审核")
    @ExcelProperty(value = "信息默认是否审核", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean isChecked;

    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22435")
    @ExcelProperty("栏目id")
    private Integer id;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED, example = "信息")
    @ExcelProperty("栏目别名")
    private String classAliasName;

}