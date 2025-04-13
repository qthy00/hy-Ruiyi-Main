
package cn.iocoder.yudao.module.cms.service.property.impl;

import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;


/**
 * @author Lilia
 * @Description 内容短标题Label自定义配置
 * @date 2025/4/12 04:39
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + ShortTitleLabelProperty.ID)
public class ShortTitleLabelProperty implements CmsPropertyService {

	public final static String ID = "ShortTitleLabel";

	static UseType[] UseTypes = new UseType[] { UseType.Site, UseType.Catalog };
	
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
		return "内容短标题Label自定义配置";
	}

	public static String getValue(Map<String, String> catalogProps, Map<String, String> siteProps) {
		String label = ConfigPropertyUtils.getStringValue(ID, catalogProps);
		if (StringUtils.isBlank(label)) {
			label = ConfigPropertyUtils.getStringValue(ID, siteProps);
		}
		return label;
	}
}