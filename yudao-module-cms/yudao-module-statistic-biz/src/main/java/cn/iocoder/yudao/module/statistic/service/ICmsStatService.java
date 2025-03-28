
package cn.iocoder.yudao.module.statistic.service;


import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;

public interface ICmsStatService {

	/**
	 * 刷新百度统计AccessToken
	 * 
	 * @param siteId 站点
	 * @return
	 */
	void refreshBaiduAccessToken(Long siteId);
}
