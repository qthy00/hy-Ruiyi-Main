package cn.iocoder.yudao.module.cms.controller.admin.resource.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - CMS资源分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsResourcePageReqVO extends PageParam {

    @Schema(description = "站点id", example = "15758")
    private Long siteId;

    @Schema(description = "资源类型", example = "1")
    private String resourceType;

    @Schema(description = "存储类型（本地=local，阿里SSO=sso）", example = "2")
    private String storageType;

    @Schema(description = "资源名称", example = "芋艿")
    private String name;

    @Schema(description = "文件保存路径")
    private String path;

    @Schema(description = "后缀名，不带.")
    private String suffix;

    @Schema(description = "宽")
    private Integer width;

    @Schema(description = "高")
    private Integer height;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "来源地址", example = "https://www.qthy.cc")
    private String sourceUrl;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "引用关系")
    private String usageInfo;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}