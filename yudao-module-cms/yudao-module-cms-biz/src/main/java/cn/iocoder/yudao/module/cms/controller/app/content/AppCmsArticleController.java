package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.article.ArticleApiVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsCatalogTag;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsContentTag;
import cn.iocoder.yudao.module.cms.utils.CatalogUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/25 06:53
 **/
@Tag(name = "用户 APP - 内容数据API接口")
@RestController
@RequestMapping("/cms/article")
@Validated
@RequiredArgsConstructor
public class AppCmsArticleController {

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsArticleService articleService;

    @GetMapping("/list")
    public CommonResult<List<ArticleApiVO>> getContentList(
            @RequestParam("sid") Long siteId,
            @RequestParam(value = "cid", required = false, defaultValue = "0") Long catalogId,
            @RequestParam(value = "lv", required = false, defaultValue = "Root") String level,
            @RequestParam(value = "attrs", required = false) String hasAttributes,
            @RequestParam(value = "no_attrs", required = false) String noAttributes,
            @RequestParam(value = "st", required = false, defaultValue = "Recent") String sortType,
            @RequestParam(value = "ps", required = false, defaultValue = "16") Integer pageSize,
            @RequestParam(value = "pn", required = false, defaultValue = "1") Long pageNumber,
            @RequestParam(value = "pp") String publishPipeCode,
            @RequestParam(value = "preview", required = false, defaultValue = "false") Boolean preview,
            @RequestParam(value = "text", required = false, defaultValue = "false") Boolean text
    ) {
        if (!CmsCatalogTag.CatalogTagLevel.isRoot(level) && !IdUtils.validate(catalogId)) {
            return error(1_030_404_010,"The parameter cid is required where lv is `Root`.");
        }
        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<>();
        q.eq(CmsContentDO::getSiteId, siteId).eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED);
        if (!CmsCatalogTag.CatalogTagLevel.isRoot(level)) {
            CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
            if (Objects.isNull(catalog)) {
                return error(1_030_404_011,"Catalog not found: " + catalogId);
            }
            if (CmsCatalogTag.CatalogTagLevel.isCurrent(level)) {
                q.eq(CmsContentDO::getCatalogId, catalog.getId());
            } else if (CmsCatalogTag.CatalogTagLevel.isChild(level)) {
                q.likeRight(CmsContentDO::getCatalogAncestors, catalog.getParentList() + CatalogUtils.ANCESTORS_SPLITTER);
            } else if (CmsCatalogTag.CatalogTagLevel.isCurrentAndChild(level)) {
                q.likeRight(CmsContentDO::getCatalogAncestors, catalog.getParentList());
            }
        }
        if (StrUtils.isNotEmpty(hasAttributes)) {
            int attrTotal = ContentAttribute.convertInt(hasAttributes.split(","));
            q.apply(attrTotal > 0, "attributes&{0}={1}", attrTotal, attrTotal);
        }
        if (StrUtils.isNotEmpty(noAttributes)) {
            String[] contentAttrs = noAttributes.split(",");
            int attrTotal = ContentAttribute.convertInt(contentAttrs);
            for (String attr : contentAttrs) {
                int bit = ContentAttribute.bit(attr);
                q.apply(bit > 0, "attributes&{0}<>{1}", attrTotal, bit);
            }
        }
        if (CmsContentTag.SortTagAttr.isRecent(sortType)) {
            q.orderByDesc(CmsContentDO::getPublishDate);
        } else {
            q.orderByDesc(Arrays.asList(CmsContentDO::getTopFlag, CmsContentDO::getSortFlag));
        }

        Page<CmsContentDO> pageResult = this.contentService.dao().page(new Page<>(pageNumber, pageSize, false), q);
        if (pageResult.getRecords().isEmpty()) {
            return success(List.of());
        }
        List<Long> contentIds = pageResult.getRecords().stream().map(CmsContentDO::getId).toList();
        Map<Long, CmsArticleDO> articleDetails = new HashMap<>();
        if (text) {
            articleDetails.putAll(this.articleService.dao().listByIds(contentIds)
                    .stream().collect(Collectors.toMap(CmsArticleDO::getContentId, c -> c)));
        }

        List<ArticleApiVO> list = new ArrayList<>();
        pageResult.getRecords().forEach(c -> {
            ArticleApiVO vo = ArticleApiVO.newInstance(c, null);
            CmsColumnDO catalog = this.catalogService.getCatalog(c.getCatalogId());
            vo.setCatalogName(catalog.getName());
            vo.setCatalogLink(catalogService.getCatalogLink(catalog, 1, publishPipeCode, preview));
            vo.setLink(this.contentService.getContentLink(c, 1, publishPipeCode, preview));
            vo.setLogoSrc(InternalUrlUtils.getActualUrl(c.getLogo(), publishPipeCode, preview));
            if (text && articleDetails.containsKey(c.getId())) {
                vo.setContentHtml(articleDetails.get(c.getId()).getContentHtml());
            }
            list.add(vo);
        });
        return success(list);
    }
}
