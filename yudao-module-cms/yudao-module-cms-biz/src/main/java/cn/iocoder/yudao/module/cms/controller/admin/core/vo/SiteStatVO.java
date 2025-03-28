package cn.iocoder.yudao.module.cms.controller.admin.core.vo;

import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/23 11:18
 **/
@Data
public class SiteStatVO {


    private Long siteId;

    private Long catalogCount;

    private Long contentCount;

    private Map<String, Long> contentDetails;

    private Long resourceCount;

    private Map<String, Long> resourceDetails;

    private Long templateCount;
}
