package cn.iocoder.yudao.module.cms.dynamic.listener;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.mysql.CmsDynamicPageMapper;
import cn.iocoder.yudao.module.cms.listener.event.AfterWebAddEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.cms.service.BtApiService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SITE_ADD_ERROR;

@Slf4j
@Component
@RequiredArgsConstructor
public class DynamicListener {

	private final CmsDynamicPageMapper dynamicPageMapper;

	private final BtApiService btApiService;

	@Value("${server.port}")
	private String serverPort;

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


	@EventListener
	public void afterWebSiteAdd(AfterWebAddEvent event) {
		Long siteId = event.getSiteId();
		String appName = event.getAppName();
		String path = event.getPath();
		String pipeCode = event.getPipeCode();
		Long appId = event.getAppId();

		// 设置默认文档
		btApiService.setSiteIndex("index.shtml,index.html,index.htm", appId);
		// 设置配置文件
		handleWebConfig(appName, path, siteId, pipeCode);
	}

	private void handleWebConfig(String appName, String path, Long siteId, String pipeCode) {
		try {
			String data;
			Map<String, String> values = new HashMap<>();
			values.put("serverName", appName);
			values.put("rootPath", path);
			values.put("siteId", siteId.toString());
			values.put("pipeCode", pipeCode);
			values.put("port", serverPort);

			List<CmsDynamicPageDO> dynamicPages = dynamicPageMapper.selectList(CmsDynamicPageDO::getSiteId, siteId);
			if(dynamicPages.isEmpty()){
				data = SiteUtils.readResFile("config/nginx.txt");
			}else{
				List<String> paths = new ArrayList<>();
				for (CmsDynamicPageDO dynamicPage : dynamicPages) {
					paths.add(dynamicPage.getPath());
				}
				String p = String.join("|", paths);
				values.put("paths", p);
				data = SiteUtils.readResFile("config/nginx_dynamic.txt");
			}


			for (Map.Entry<String, String> entry : values.entrySet()) {
				data = data.replace("[!--" + entry.getKey() + "--]", entry.getValue());
			}
			btApiService.setNginxConfig(appName, data);
			btApiService.restartService();

		} catch (Exception e) {
			throw exception(SITE_ADD_ERROR, "同步服务器站点配置失败: " + e.getMessage());
		}
	}
}
