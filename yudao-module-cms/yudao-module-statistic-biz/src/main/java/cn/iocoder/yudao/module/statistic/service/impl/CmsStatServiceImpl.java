
package cn.iocoder.yudao.module.statistic.service.impl;

import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTongjiConfig;
import cn.iocoder.yudao.module.statistic.baidu.BaiduTongjiUtils;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjAccessTokenProperty;
import cn.iocoder.yudao.module.statistic.properties.BaiduTjRefreshTokenProperty;
import cn.iocoder.yudao.module.statistic.service.ICmsStatService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.BAIDU_TONGJI_CONFIG_EMPTY;

@Service
@RequiredArgsConstructor
public class CmsStatServiceImpl implements ICmsStatService {

	private final CmsSiteService siteService;

	/**
	 * 刷新百度统计AccessToken
	 * 
	 * @param siteId 站点数据
	 */
	@Override
	public void refreshBaiduAccessToken(Long siteId) {
		CmsSiteDO site = siteService.getSite(siteId);
		BaiduTongjiConfig config = BaiduTongjiConfig.read(site.getConfigProps());
		if(!config.validate()){
			throw exception(BAIDU_TONGJI_CONFIG_EMPTY);
		}

		Map<String, Object> result = BaiduTongjiUtils.refreshAccessToken(config);
		String accessToken = MapUtils.getString(result, "access_token");
		String _refreshToken = MapUtils.getString(result, "refresh_token");
		site.getConfigProps().put(BaiduTjAccessTokenProperty.ID, accessToken);
		site.getConfigProps().put(BaiduTjRefreshTokenProperty.ID, _refreshToken);
		this.siteService.updateById(site);
		this.siteService.clearCache(site.getId());
	}
}
