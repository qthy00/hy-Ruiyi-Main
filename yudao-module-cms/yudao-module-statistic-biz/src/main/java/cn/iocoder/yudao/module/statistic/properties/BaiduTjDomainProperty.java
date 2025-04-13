package cn.iocoder.yudao.module.statistic.properties;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 百度统计域名
 * @date 2025/4/12 05:59
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + BaiduTjDomainProperty.ID)
public class BaiduTjDomainProperty implements CmsPropertyService {

	public final static String ID = "BaiduTjDomain";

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
		return "百度统计域名";
	}

	public static String[] getValue(Map<String, String> siteConfigProps) {
		String value = ConfigPropertyUtils.getStringValue(ID, siteConfigProps);
		return Objects.isNull(value) ? ArrayUtils.EMPTY_STRING_ARRAY : StringUtils.split(value, ",");
	}
}
