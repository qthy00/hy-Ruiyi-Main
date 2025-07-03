package cn.iocoder.yudao.module.cms.api.content.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/4 03:31
 **/
@Data
public class CmsToolsDTO {

    /**
     * 信息ID
     */
    private Long contentId;

    /**
     * 工具编号
     */
    private Integer series;

    /**
     * 工具名称
     */
    private String name;
    /**
     * 工具描述
     */
    private String description;

    /**
     * 图标
     */
    private String icon;
    /**
     * 路由路径
     */
    private String path;
    /**
     * 组件
     */
    private String component;
}
