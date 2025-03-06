package cn.iocoder.yudao.module.cms.mq.dto;

import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 06:56
 **/
@Data
public class MqCatalogDTO {

    private Long id;

    private Long siteId;

    private String name;

    private String alias;

    private String ancestors;

    private String catalogType;

    private String deptCode;

    private Map<String, String> configProps;
}
