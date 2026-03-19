package cn.iocoder.yudao.module.cms.fixed.config;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.system.fixed.FixedConfig;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.StringUtils;


/**
 * @author Lilia
 * @Description 允许上传的文件大小限制
 * @date 2025/4/16 21:29
 **/
@Component(FixedConfig.BEAN_PREFIX + ResourceUploadAcceptSize.ID)
public class ResourceUploadAcceptSize extends FixedConfig {

	public static final String ID = "cms.upload.accept.size";

	private static final ConfigApi configApi = SpringUtils.getBean(ConfigApi.class);

	/**
	 * 默认允许上传大小：2G，单位：byte
	 */
	public static final Long DEFAULT_ACCEPT_SIZE = 2 * 1024 * 1024 * 1024L;

	public ResourceUploadAcceptSize() {
		super(ID, "素材库资源上传大小限制", DEFAULT_ACCEPT_SIZE.toString(), null);
	}

	public static Long getValue() {
		String configValue = configApi.getConfigValueByKey(ID);
		if (StringUtils.isBlank(configValue)) {
			return DEFAULT_ACCEPT_SIZE;
		}
		return Long.valueOf(configValue);
	}
}
