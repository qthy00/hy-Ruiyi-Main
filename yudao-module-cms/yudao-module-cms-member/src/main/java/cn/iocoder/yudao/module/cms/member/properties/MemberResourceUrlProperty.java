package cn.iocoder.yudao.module.cms.member.properties;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.property.CmsPropertyService;
import cn.iocoder.yudao.module.cms.utils.ConfigPropertyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;


/**
 * @author Lilia
 * @Description 会员资源访问域名
 * @date 2025/4/12 03:31
 **/
@Component(CmsPropertyService.BEAN_NAME_PREFIX + MemberResourceUrlProperty.ID)
public class MemberResourceUrlProperty implements CmsPropertyService {

	public final static String ID = "MemberResourceUrl";
	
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
		return "会员资源访问域名";
	}

	public static String getValue(CmsSiteDO site) {
		String value = ConfigPropertyUtils.getStringValue(ID, site.getConfigProps());
		if (StringUtils.isNotEmpty(value)) {
			return StringUtils.appendIfMissing(value, "/");
		}
		return StringUtils.EMPTY;
	}
}
