package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 发布通道属性：通用错误页面地址
 * @date 2025/4/12 18:19
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_ErrPageLink.KEY)
public class PublishPipeProp_ErrPageLink implements CmsPublishPipeProp {

	public static final String KEY = "errPageLink";
	
	@Override
	public String getKey() {
		return KEY;
	}

	@Override
	public String getName() {
		return "通用错误页面链接";
	}

	@Override
	public List<PublishPipePropUseType> getUseTypes() {
		return List.of(PublishPipePropUseType.Site);
	}

	@Override
	public String getDefaultValue() {
		return StrUtils.SLASH;
	}

	public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
		if (Objects.nonNull(publishPipeProps)) {
			return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY, StrUtils.SLASH);
		}
		return StrUtils.SLASH;
	}
}
