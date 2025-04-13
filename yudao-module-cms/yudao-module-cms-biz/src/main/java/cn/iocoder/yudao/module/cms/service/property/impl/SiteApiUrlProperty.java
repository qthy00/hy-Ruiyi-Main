package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.system.fixed.SiteApiUrl;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/17 23:46
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + SiteApiUrlProperty.ID)
public class SiteApiUrlProperty implements CmsPropertyService {
    public final static String ID = "SiteApiUrl";

    static UseType[] UseTypes = new UseType[] { UseType.Site };

    @Override
    public UseType[] getUseTypes() {
        return UseTypes;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return "站点API域名地址";
    }

    @Override
    public String defaultValue() {
        return SiteApiUrl.getValue();
    }

    @Override
    public String getPropValue(Map<String, String> configProps) {
        String propValue = MapUtils.getString(configProps, getId());
        if (StringUtils.isNotEmpty(propValue)) {
            return propValue;
        }
        return defaultValue();
    }

    public static String getValue(CmsSiteDO site, String publishPipeCode) {
        String apiUrl = ConfigPropertyUtils.getStringValue(ID, site.getConfigProps());
        if (StringUtils.isEmpty(apiUrl)) {
            apiUrl = SiteApiUrl.getValue();
        }
        if (StringUtils.isEmpty(apiUrl)) {
            apiUrl = site.getUrl(publishPipeCode);
        }
        if (StringUtils.isNotEmpty(apiUrl)) {
            apiUrl = StringUtils.appendIfMissing(apiUrl, "/");
        }
        return apiUrl;
    }
}
