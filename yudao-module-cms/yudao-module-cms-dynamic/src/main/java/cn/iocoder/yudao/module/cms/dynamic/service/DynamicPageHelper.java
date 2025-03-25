package cn.iocoder.yudao.module.cms.dynamic.service;

import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.redis.DynamicPageDAO;
import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 19:19
 **/
@Slf4j
@Component
public class DynamicPageHelper {
    
    @Resource
    private DynamicPageDAO dynamicPageDAO;
    @Resource
    private Map<String, IDynamicPageInitData> dynamicPageInitDataMap;
    @Resource
    private Map<String, CmsDynamicPageTypeService> dynamicPageTypeMap;


    public IDynamicPageInitData getDynamicPageInitData(String type) {
        return dynamicPageInitDataMap.get(IDynamicPageInitData.BEAN_PREFIX + type);
    }

    public String getDynamicPagePath(Long siteId, String code) {
        CmsDynamicPageTypeService dynamicPageType = dynamicPageTypeMap.get(CmsDynamicPageTypeService.BEAN_PREFIX + code);
        if (Objects.nonNull(dynamicPageType)) {
            return dynamicPageType.getRequestPath();
        }
        CmsDynamicPageDO dynamicPage = getDynamicPageByCode(siteId, code);
        if (Objects.nonNull(dynamicPage)) {
            return dynamicPage.getPath();
        }
        return null;
    }

    public void clearCache(CmsDynamicPageDO dynamicPage) {
        dynamicPageDAO.clearCache(dynamicPage);
    }

    public void updateCache(CmsDynamicPageDO dynamicPage) {
        dynamicPageDAO.setCache(dynamicPage);
    }

    public CmsDynamicPageDO getDynamicPageByPath(Long siteId, String path) {
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        return dynamicPageDAO.getCacheByPath(siteId, path);
    }

    public CmsDynamicPageDO getDynamicPageByCode(Long siteId, String code) {
        return dynamicPageDAO.getCacheByCode(siteId, code);
    }
}
