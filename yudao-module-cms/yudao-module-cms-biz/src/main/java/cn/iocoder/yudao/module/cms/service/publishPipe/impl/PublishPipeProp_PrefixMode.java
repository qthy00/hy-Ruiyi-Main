package cn.iocoder.yudao.module.cms.service.publishPipe.impl;

import cn.iocoder.yudao.module.cms.enums.SitePrefixMode;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @author Lilia
 * @Description 发布通道属性：站点路径模式
 * @date 2025/4/12 05:57
 **/
@Component(CmsPublishPipeProp.BEAN_PREFIX + PublishPipeProp_PrefixMode.KEY)
public class PublishPipeProp_PrefixMode implements CmsPublishPipeProp {
	
	public static final String KEY = "PrefixMode";

	@Override
	public String getKey() {
		return KEY;
	}

	@Override
	public String getName() {
		return "站点路径模式";
	}

	@Override
	public List<PublishPipePropUseType> getUseTypes() {
		return List.of(PublishPipePropUseType.Site);
	}

	@Override
	public String getDefaultValue() {
		return SitePrefixMode.Absolute;
	}

	public static String getValue(String publishPipeCode, Map<String, Map<String, Object>> publishPipeProps) {
		if (Objects.nonNull(publishPipeProps)) {
			return MapUtils.getString(publishPipeProps.get(publishPipeCode), KEY);
		}
		return SitePrefixMode.Absolute;
	}
}
