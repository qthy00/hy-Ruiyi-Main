package cn.iocoder.yudao.module.cms.service.baidu;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.fixed.dict.SitemapPageType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.column.impl.CatalogType_Common;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_EnableSitemap;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_SitemapPageType;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_SitemapUrlLimit;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description 站点管理
 * @date 2025/3/13 20:52
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class BaiduSitemapService {

    /**
     * 文件名前缀
     */
    static final String SitemapFileNamePrefix = "sitemap_";

    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsPublishPipeService publishPipeService;

    private final AsyncTaskManager asyncTaskManager;

    /**
     * 接口推送
     */
    public void pushUrlToBaidu() {

    }

    public AsyncTask asyncGenerateSitemapXml(final CmsSiteDO site) {
        AsyncTask asyncTask = new AsyncTask() {
            @Override
            public void run0() {
                generateSitemapXml(site);
            }
        };
        asyncTask.setTaskId("Sitemap-" + site.getId());
        asyncTask.setType("Sitemap");
        this.asyncTaskManager.execute(asyncTask);
        return asyncTask;
    }

    public void generateSitemapXml() {
        this.siteService.getSiteList().forEach(this::generateSitemapXml);
    }

    public void generateSitemapXml(CmsSiteDO site) {
        List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(site.getId())
                .stream().filter(pp ->
                        PublishPipeProp_EnableSitemap.getValue(pp.getCode(), site.getPublishPipeProps())
                ).toList();
        generateSitemapXml(site, publishPipes);
    }

    public void generateSitemapXml(CmsSiteDO site, List<CmsPublishPipeDO> publishPipes) {
        long s = System.currentTimeMillis();
        LambdaQueryWrapperX<CmsColumnDO> query = new LambdaQueryWrapperX<CmsColumnDO>()
                .eq(CmsColumnDO::getSiteId, site.getId())
                .eq(CmsColumnDO::getVisibleFlag, YesOrNo.YES)
                .eq(CmsColumnDO::getStaticFlag, YesOrNo.YES)
                .eq(CmsColumnDO::getCatalogType, CatalogType_Common.ID);
        List<CmsColumnDO> catalogs = this.catalogService.selectListByQuery(query);

        // 创建sitemap_?.xml，忽略复制内容和链接内容
        Map<String, SiteMapXmlCreator> creatorMap = publishPipes.stream()
                .collect(Collectors.toMap(CmsPublishPipeDO::getCode, pp -> {
                    String siteRoot = SiteUtils.getSiteRoot(site, pp.getCode());
                    int urlLimit = PublishPipeProp_SitemapUrlLimit.getValue(pp.getCode(), site.getPublishPipeProps());
                    String pageType = PublishPipeProp_SitemapPageType.getValue(pp.getCode(), site.getPublishPipeProps());
                    return new SiteMapXmlCreator(urlLimit, pageType, siteRoot);
                }));
        // 站点链接
        AsyncTaskManager.setTaskProgressInfo(5, site.getName());
        creatorMap.forEach((code, creator) -> {
            String url = site.getUrl(code);
            creator.append(url, "1", LocalDateTime.now().format(FORMAT));
        });
        // 栏目链接
        catalogs.forEach(catalog -> {
            creatorMap.forEach((code, creator) -> {
                String url = catalogService.getCatalogLink(catalog, 1, code, false);
                creator.append(url, "0.8", LocalDateTime.now().format(FORMAT));
                AsyncTaskManager.setTaskProgressInfo(10, catalog.getName());
            });
        });
        // 内容链接
        int count = 0; // 计数
        Long total = this.contentService.dao().lambdaQuery()
                .eq(CmsContentDO::getSiteId, site.getId())
                .eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED)
                .eq(CmsContentDO::getCopyType, 0)
                .ne(CmsContentDO::getLinkFlag, YesOrNo.YES)
                .count();
        int pageSize = 1000;
        for (CmsColumnDO catalog : catalogs) {
            long lastContentId = 0;
            while (true) {
                MPJLambdaWrapper<CmsContentDO> q = new MPJLambdaWrapper<CmsContentDO>()
                        .leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId)
                        .eq(CmsQuestionAssignDO::getCategoryId, catalog.getId())
                        .eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED)
                        .eq(CmsContentDO::getCopyType, 0)
                        .ne(CmsContentDO::getLinkFlag, YesOrNo.YES)
                        .gt(CmsContentDO::getId, lastContentId)
                        .orderByAsc(CmsContentDO::getId);
                PageParam pageParam = new PageParam().setPageNo(1).setPageSize(pageSize);
                PageResult<CmsContentDO> page = this.contentService.getContentPageByQuery(pageParam, q);
                for (CmsContentDO content : page.getList()) {
                    lastContentId = content.getId();
                    String lastmod = content.getPublishDate().format(FORMAT);
                    creatorMap.forEach((code, creator) -> {
                        String url = contentService.getContentLink(content, 1, code, false, catalog.getId());
                        creator.append(url, "0.8", lastmod);
                    });
                    count++;
                    AsyncTaskManager.setTaskProgressInfo(count * 90 / total.intValue(), content.getTitle());
                }
                if (page.getList().size() < pageSize) {
                    break;
                }
            }
        }
        // 剩余链接写入文件
        creatorMap.forEach((code, creator) -> creator.writeFile());
        // 创建sitemapindex.xml
        publishPipes.forEach(pp -> {
            try {
                generateSitemapIndexXml(site, pp.getCode());
            } catch (IOException e) {
                log.error("生成站点地图索引文件失败", e);
            }
        });
        AsyncTaskManager.setTaskProgressInfo(100, "Sitemap生成完成");
        log.info("站点地图生成完成，耗时：{}", System.currentTimeMillis() - s);
    }

    /**
     * 生成Sitemap索引文件
     */
    public void generateSitemapIndexXml(CmsSiteDO site, String publishPipeCode) throws IOException {
        String siteUrl = site.getUrl(publishPipeCode);
        //siteUrl = StringUtils.appendIfMissing(siteUrl, "/");
        String siteRoot = SiteUtils.getSiteRoot(site, publishPipeCode);
        File[] files = new File(siteRoot).listFiles(f -> f.getName().startsWith(SitemapFileNamePrefix));
        if (files != null)  {
            StringBuilder sb = new StringBuilder();
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>");
            sb.append("<sitemapindex>");
            for (File file : files) {
                sb.append("<sitemap>");
                sb.append("<loc>").append(siteUrl).append(file.getName()).append("</loc>");
                String lastmod = DateUtils.epochMilliToLocalDateTime(file.lastModified()).format(FORMAT);
                sb.append("<lastmod>").append(lastmod).append("</lastmod>");
                sb.append("</sitemap>");
            }
            sb.append("</sitemapindex>");
            String path = siteRoot + "sitemapindex.xml";
            FileUtils.writeStringToFile(new File(path), sb.toString(), StandardCharsets.UTF_8);
            log.info("站点地图索引文件：[{}]{}->{}", publishPipeCode, site.getName(), path);
        }
    }

    static class SiteMapXmlCreator {

        private final int urlLimit;

        private final String pageType;

        private final String dir;

        private int index = 1;

        private int count;

        private final StringBuilder sb = new StringBuilder();

        SiteMapXmlCreator(int urlLimit, String pageType, String dir) {
            this.urlLimit = urlLimit;
            this.pageType = pageType;
            this.dir = dir;
        }

        void append(String loc, String priority, String lastmod) {
            sb.append("<url>");
            sb.append("<loc>").append(loc).append("</loc>");
            if (StringUtils.isNotEmpty(pageType) && !SitemapPageType.PC.equals(pageType)) {
                sb.append("<mobile:mobile type=\"").append(pageType).append("\" />");
            }
            sb.append("<priority>").append(priority).append("</priority>");
            sb.append("<lastmod>").append(lastmod).append("</lastmod>");
            sb.append("</url>");
            count++;
            if (count >= urlLimit) {
                writeFile();
                count = 0;
                index++;
                sb.setLength(0);
            }
        }

        void writeFile() {
            sb.insert(0, "<?xml version=\"1.0\" encoding=\"UTF-8\" ?><urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\" xmlns:mobile=\"http://www.baidu.com/schemas/sitemap-mobile/1/\">");
            sb.append("</urlset>");
            String path = dir + SitemapFileNamePrefix + index + ".xml";
            try {
                File file = new File(path);
                FileUtils.writeStringToFile(file, sb.toString(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("生成站点地图文件失败：{}", path, e);
            }
        }
    }
}
