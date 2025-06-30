package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.article.ArticleApiVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsRespVO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsToolsDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.cms.service.content.impl.ToolsContentType;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsContentTag;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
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
 * @date 2025/6/30 23:42
 **/
@Tag(name = "用户 APP - 在线工具库API接口")
@RestController
@RequestMapping("/cms/tools")
@Validated
@RequiredArgsConstructor
public class AppCmsToolsController {

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsToolsService toolsService;

    private final CmsTagWordService tagService;

    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<CmsToolsRespVO>> getToolsPage(@Valid CmsToolsReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        // 1. 获取分页数据
        PageResult<CmsToolsDO> toolsResult = toolsService.getToolsPage(pageReqVO);
        List<CmsToolsDO> toolsList = toolsResult.getList();
        if (CollUtil.isEmpty(toolsList)) {
            return success(PageResult.empty());
        }
        // 2. 批量获取内容信息
        List<Long> contentIds = toolsList.stream()
                .map(CmsToolsDO::getContentId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<CmsContentDO> contentList = contentService.dao().lambdaQuery()
                .in(CmsContentDO::getId, contentIds)
                .list();

        Map<Long, CmsContentDO> contentMap = contentList.stream()
                .collect(Collectors.toMap(CmsContentDO::getId, v -> v));

        // 3. 提取所有 tagId 并查询标签
        Set<Long> tagIds = contentList.stream()
                .flatMap(c -> Optional.ofNullable(c.getTags()).orElse(List.of()).stream())
                .collect(Collectors.toSet());

        Map<Long, CmsTagWordDO> tagMap = tagService.getTagWords(new ArrayList<>(tagIds))
                .stream()
                .collect(Collectors.toMap(CmsTagWordDO::getId, v -> v));


        // 4. 构建响应列表
        List<CmsToolsRespVO> respList = toolsList.stream()
                .map(tools -> {
                    CmsContentDO content = contentMap.get(tools.getContentId());
                    if (content == null) {
                        return null;
                    }
                    CmsToolsRespVO vo = BeanUtils.toBean(tools, CmsToolsRespVO.class);

                    vo.setLogo(CollUtil.getFirst(content.getImages()));
                    vo.setViewCount(content.getViewCount());
                    vo.setFavoriteCount(content.getFavoriteCount());
                    vo.setLikeCount(content.getLikeCount());
                    vo.setCommentCount(content.getCommentCount());
                    vo.setTitle(content.getTitle());

                    List<CmsTagsRespVO> tags = Optional.ofNullable(content.getTags()).orElse(List.of()).stream()
                            .map(tagMap::get)
                            .filter(Objects::nonNull)
                            .map(tag -> BeanUtils.toBean(tag, CmsTagsRespVO.class))
                            .toList();
                    vo.setTags(tags);

                    return vo;
                })
                .filter(Objects::nonNull)
                .toList();
        return success(new PageResult<>(respList, toolsResult.getTotal()));
    }
}
