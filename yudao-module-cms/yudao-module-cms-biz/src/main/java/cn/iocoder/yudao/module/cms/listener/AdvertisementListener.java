package cn.iocoder.yudao.module.cms.listener;

import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsAdvertisementMapper;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdvertisementListener {

	private final CmsAdvertisementMapper advertisementMapper;

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		Long siteId = event.getSite().getId();
		int pageSize = 500;
		// 删除广告数据
		try {
			long total = this.advertisementMapper.selectCount(CmsAdvertisementDO::getSiteId, siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除广告数据：" + (i * pageSize) + "/" + total);
				this.advertisementMapper.delete(new LambdaQueryWrapper<CmsAdvertisementDO>()
						.eq(CmsAdvertisementDO::getSiteId, siteId)
						.last("limit " + pageSize));
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除广告数据错误：" + e.getMessage());
			log.error("Delete advertisements failed on site[{}] delete.", siteId, e);
		}
	}
}
