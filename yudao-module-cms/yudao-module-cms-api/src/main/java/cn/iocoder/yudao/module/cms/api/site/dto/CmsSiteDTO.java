package cn.iocoder.yudao.module.cms.api.site.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 19:58
 **/
@Data
public class CmsSiteDTO {
    private Long id;
    /**
     * 父站点ID
     */
    private Long parentId;
    /**
     * 网站名称
     */
    private String name;
    /**
     * 描述
     */
    private String description;
    /**
     * 站点LOGO
     */
    private String logo;
    /**
     * 网站链接
     */
    private String url;
    /**
     * 网站路径
     */
    private String path;

    /**
     * 续费日期
     */
    private LocalDateTime overdueTime;
    /**
     * icp信息
     */
    private String icp;
    /**
     * 排序
     */
    private Integer myOrder;
    /**
     * 状态
     */
    private Integer status;

    /**
     * 站点资源访问域名
     */
    private String resourceUrl;

    /**
     * 所属部门编码
     */
    private String deptCode;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * SEO标题
     */
    private String seoTitle;


    /**
     * 发布通道配置
     */
    private Map<String, Map<String, Object>> publishPipeProps;


    private Map<String, String> configProps;
}
