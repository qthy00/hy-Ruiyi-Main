package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/14 16:26
 **/
@Data
public class SiteExportDTO {

    /**
     * 所属站点ID
     */
    private Long siteId;

    /**
     * 导出目录
     */
    private List<String> directories;
}
