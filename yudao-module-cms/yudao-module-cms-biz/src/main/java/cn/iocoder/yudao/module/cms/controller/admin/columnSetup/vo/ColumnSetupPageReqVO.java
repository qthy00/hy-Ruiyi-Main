package cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 栏目设置 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ColumnSetupPageReqVO extends PageParam {

    @Schema(description = "栏目名称", example = "信息管理")
    private String className;

    @Schema(description = "栏目缩略图")
    private String classImage;

    @Schema(description = "栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    private String classPageKey;

    @Schema(description = "所属系统模型ID", example = "31491")
    private Integer modelId;

    @Schema(description = "列表模板ID", example = "16615")
    private Integer listTempId;

    @Schema(description = "内容模板ID", example = "29611")
    private Integer contentTempId;

    @Schema(description = "栏目点击数")
    private Integer onclick;

    @Schema(description = "栏目绑定域名", example = "https://www.iocoder.cn")
    private String classUrl;

    @Schema(description = "显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "是否开启评论")
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿")
    private Boolean isOpenContribute;

    @Schema(description = "状态（0正常 1停用）", example = "2")
    private Boolean status;

    @Schema(description = "创建者")
    private String creator;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "更新者")
    private String updater;

    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] updateTime;

    @Schema(description = "父栏目id", example = "3442")
    private Integer parentId;

    @Schema(description = "父栏目id合集【逗号分割】")
    private String parentList;

    @Schema(description = "子栏目id合集【逗号分割】")
    private String sonList;

    @Schema(description = "信息默认是否审核")
    private Boolean isChecked;

    @Schema(description = "栏目别名", example = "信息")
    private String classAliasName;

}