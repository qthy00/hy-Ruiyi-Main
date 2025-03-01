package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 广告 Response VO")
@Data
@ExcelIgnoreUnannotated
@NoArgsConstructor
public class CmsAdvertisementRespVO {

    @Schema(description = "广告ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19593")
    @ExcelProperty("广告ID")
    private Long id;

    @Schema(description = "所属广告版本ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29807")
    @ExcelProperty("所属广告版本ID")
    private Long adSpaceId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("类型")
    private String type;

    @Schema(description = "类型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("类型名称")
    private String typeName;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "权重", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("权重")
    private Integer weight;

    @Schema(description = "关键词")
    @ExcelProperty("关键词")
    private String keywords;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "上线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("上线时间")
    private LocalDateTime onlineDate;

    @Schema(description = "下线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("下线时间")
    private LocalDateTime offlineDate;

    @Schema(description = "原始跳转链接", example = "https://www.qthy.cc")
    @ExcelProperty("原始跳转链接")
    private String redirectUrl;

    @Schema(description = "实际跳转链接", example = "https://www.qthy.cc")
    @ExcelProperty("实际跳转链接")
    private String link;

    @Schema(description = "素材路径")
    @ExcelProperty("素材路径")
    private String resourcePath;

    @Schema(description = "素材访问链接")
    @ExcelProperty("素材访问链接")
    private String resourceSrc;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    public CmsAdvertisementRespVO dealPreviewResourcePath() {
        return dealResourcePath(null, true);
    }

    public CmsAdvertisementRespVO dealResourcePath(String publishPipeCode, boolean isPreview) {
        if (StringUtils.isNotEmpty(this.getResourcePath())) {
            this.setResourceSrc(InternalUrlUtils.getActualUrl(this.getResourcePath(), publishPipeCode, isPreview));
        }
        return this;
    }
}