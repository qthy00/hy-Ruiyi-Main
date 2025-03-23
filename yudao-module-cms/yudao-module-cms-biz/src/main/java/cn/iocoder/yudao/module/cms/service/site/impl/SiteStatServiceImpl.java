package cn.iocoder.yudao.module.cms.service.site.impl;

import cn.iocoder.yudao.module.cms.controller.admin.core.vo.SiteStatVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.site.ISiteStatService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/23 11:21
 **/
@RequiredArgsConstructor
@Service
public class SiteStatServiceImpl implements ISiteStatService {

    private final CmsColumnService catalogService;

    private final CmsContentMapper contentMapper;

    private final CmsResourceMapper resourceMapper;

    private final CmsTemplateService templateService;


    @Override
    public SiteStatVO getSiteStat(Long siteId) {
        SiteStatVO vo = new SiteStatVO();
        vo.setSiteId(siteId);

        // 栏目数量
        long catalogCount = this.catalogService.selectCountBySiteId(siteId);
        vo.setCatalogCount(catalogCount);
        // 内容数量
        long contentCount = this.contentMapper
                .selectCount(new LambdaQueryWrapper<CmsContentDO>().eq(CmsContentDO::getSiteId, siteId));
        vo.setContentCount(contentCount);
        // 内容分类统计
        Map<String, Long> countContentMap = this.contentMapper.countContentGroupByType(siteId).stream()
                .collect(Collectors.toMap(SiteStatData::getDataKey, SiteStatData::getDataValue));
        ContentCoreUtils.getContentTypeMap().values().forEach(ct -> {
            if (!countContentMap.containsKey(ct.getId())) {
                countContentMap.put(ct.getId(), 0L);
            }
        });
        vo.setContentDetails(countContentMap);
        // 资源数量
        long resourceCount = this.resourceMapper
                .selectCount(new LambdaQueryWrapper<CmsResourceDO>().eq(CmsResourceDO::getSiteId, siteId));
        vo.setResourceCount(resourceCount);
        // 资源分类统计
        Map<String, Long> countResourceMap = this.resourceMapper.countResourceGroupByType(siteId).stream()
                .collect(Collectors.toMap(SiteStatData::getDataKey, SiteStatData::getDataValue));
        ContentCoreUtils.getResourceTypes().forEach(rt -> {
            if (!countResourceMap.containsKey(rt.getId())) {
                countResourceMap.put(rt.getId(), 0L);
            }
        });
        vo.setResourceDetails(countResourceMap);
        // 模板数量
        long templateCount = this.templateService.selectCountBySiteId(siteId);
        vo.setTemplateCount(templateCount);
        return vo;
    }

    @Getter
    @Setter
    public static class SiteStatData {

        private String dataKey;

        private Long dataValue;
    }
}

