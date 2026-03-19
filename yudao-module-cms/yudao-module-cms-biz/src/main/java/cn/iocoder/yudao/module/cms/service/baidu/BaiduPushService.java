package cn.iocoder.yudao.module.cms.service.baidu;

import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.app.seo.vo.AppSeoReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.property.impl.BaiduPushAccessSecretProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.BAIDU_NOT_CONFIGURED;

/**
 * @author Lilia
 * @Description BaiduUrlPusher
 * @date 2025/3/24 16:08
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class BaiduPushService {

    private final CmsContentService contentService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private static final String API = "http://data.zz.baidu.com/urls?site={0}&token={1}";

    public List<BaiduPushResult> pushContents(CmsSiteDO site, List<Long> contentIds) {
        String secret = BaiduPushAccessSecretProperty.getValue(site.getConfigProps());
        if(secret.isEmpty()){
            throw exception(BAIDU_NOT_CONFIGURED);
        }

        List<CmsPublishPipeDO> publishPipes = publishPipeService.getPublishPipeList(site.getId());
        List<BaiduPushResult> results = new ArrayList<>(publishPipes.size());
        publishPipes.forEach(pp -> {
            String domain = site.getUrl(pp.getCode());
            if (StrUtils.isEmpty(domain)) {
                return;
            }
            if (domain.contains("://")) {
                domain = StringUtils.substringAfter(domain, "://");
            }
            List<CmsContentDO> list = contentService.dao().lambdaQuery().in(CmsContentDO::getId, contentIds).list();
            List<String> urls = list.stream().map(content -> {
                List<Long> categoryIds = cmsContentAssignMapper.getCategoryIdsByContentId(content.getId());
                if(categoryIds.isEmpty()){
                    return "";
                }
                return contentService.getContentLink(content, 1, pp.getCode(), false, categoryIds.getFirst());
            }).toList();

            String apiUrl = StrUtils.messageFormat(API, domain, secret);
            String body = StringUtils.join(urls, "\n");
            try {
                String response = HttpUtils.post(URI.create(apiUrl), body, Map.of("Content-Type", "text/plain"));
                BaiduPushResult r = JsonUtils.parseObject(response, BaiduPushResult.class);
                if (r != null) {
                    r.setPublishPipeCode(pp.getCode());
                }
                results.add(r);
            } catch (Exception e) {
                log.error("Publish content to baidu failed!", e);
            }
        });
        return results;
    }

    public BaiduPushResult pushUrl(AppSeoReqVO reqVO) {
        String apiUrl = StrUtils.messageFormat(API, reqVO.getDomain(), reqVO.getToken());
        String body = reqVO.getDomain() + reqVO.getPath();
        try {
            String response = HttpUtils.post(URI.create(apiUrl), body, Map.of("Content-Type", "text/plain"));
            return JsonUtils.parseObject(response, BaiduPushResult.class);

        } catch (Exception e) {
            log.error("Publish content to baidu failed!", e);
        }
        return null;
    }

    @Getter
    @Setter
    public static class BaiduPushResult {

        private String publishPipeCode;

        private Integer remain;

        private Integer success;

        private List<String> not_same_site;

        private List<String> not_valid;
    }
}
