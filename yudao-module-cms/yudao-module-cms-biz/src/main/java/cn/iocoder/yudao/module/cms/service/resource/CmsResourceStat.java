package cn.iocoder.yudao.module.cms.service.resource;

import java.util.Map;


/**
 * @author Lilia
 * @Description 资源引用统计
 * @date 2025/4/12 05:36
 **/
public interface CmsResourceStat {

    String BEAN_PREFIX = "ResourceStat_";

    /**
     * 引用分类
     */
    String getType();

    /**
     * 统计资源引用次数
     */
    void statQuotedResource(Long siteId, Map<Long, Long> quotedResources) throws InterruptedException;
}
