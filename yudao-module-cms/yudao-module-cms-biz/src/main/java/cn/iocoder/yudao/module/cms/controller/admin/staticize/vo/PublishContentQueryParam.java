package cn.iocoder.yudao.module.cms.controller.admin.staticize.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/15 15:02
 **/
@Data
@Builder
public class PublishContentQueryParam {

    private Set<Long> catalogIds;
    private List<String> contentTypes;
    private Long siteId;
    private String status;
}
