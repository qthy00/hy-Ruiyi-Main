package cn.iocoder.yudao.module.statistic.properties;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component(CmsPropertyService.BEAN_NAME_PREFIX + BaiduTjRefreshTokenProperty.ID)
public class BaiduTjRefreshTokenProperty implements CmsPropertyService {

	public final static String ID = "BaiduTjRefreshToken";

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
		return "百度统计RefreshToken";
	}
	
	@Override
	public boolean isSensitive() {
		return true;
	}

	public static String getValue(Map<String, String> siteConfigProps) {
		return ConfigPropertyUtils.getStringValue(ID, siteConfigProps);
	}
}
