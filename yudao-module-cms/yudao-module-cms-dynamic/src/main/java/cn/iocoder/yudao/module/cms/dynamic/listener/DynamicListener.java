package cn.iocoder.yudao.module.cms.dynamic.listener;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.mysql.CmsDynamicPageMapper;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicListener {

	private final CmsDynamicPageMapper dynamicPageMapper;

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		Long siteId = event.getSite().getId();
		int pageSize = 500;
		try{
			// 删除友链数据
			long total = dynamicPageMapper.selectCount(new LambdaQueryWrapperX<CmsDynamicPageDO>()
					.eq(CmsDynamicPageDO::getSiteId, siteId));

			for(long i = 0; i * pageSize < total; i++){
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删除自定义动态模板页面数据：" + (i * pageSize) + "/" + total);

				dynamicPageMapper.delete(new LambdaQueryWrapperX<CmsDynamicPageDO>()
						.eq(CmsDynamicPageDO::getSiteId, siteId)
						.last("limit " + pageSize));
			}
		}catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除自定义动态模板页面数据错误：" + e.getMessage());
			log.error("Delete dynamic page failed on site[{}] delete.", siteId);
		}
	}
}
