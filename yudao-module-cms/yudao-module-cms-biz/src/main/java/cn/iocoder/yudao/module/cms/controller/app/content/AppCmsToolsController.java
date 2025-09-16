package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.tools.ToolsVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.redis.UsageCountMonitoredDAO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.search.api.SearchLogApi;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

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

    private final UsageCountMonitoredDAO usageCountMonitoredDAO;

    private final SearchLogApi searchLogApi;

    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<CmsToolsRespVO>> getToolsPage(@Valid CmsToolsReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        // 1. 获取分页数据
        PageResult<CmsToolsDO> toolsPage = toolsService.getToolsPage(pageReqVO);
        List<CmsToolsDO> toolsList = toolsPage.getList();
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
                    if (content == null || ContentStatus.OFFLINE.equals(content.getStatus())) {
                        return null;
                    }
                    CmsToolsRespVO vo = BeanUtils.toBean(tools, CmsToolsRespVO.class);
                    vo.setId(tools.getContentId());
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

        if("search".equals(pageReqVO.getQueryType()) && StringUtils.isNotBlank(pageReqVO.getName())){
            // 记录搜索日志
            this.searchLogApi.addSearchLog("cms:"+siteId, pageReqVO.getName());
        }

        return success(new PageResult<>(respList, toolsPage.getTotal()));
    }


    @GetMapping("/get")
    @PermitAll
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<CmsToolsRespVO> getTools(@RequestParam("id") Long id) {
        CmsContentDO content = this.contentService.dao().getById(id);
        if (content == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", id);
        }
        CmsToolsDO extendEntity = this.toolsService.dao().getById(id);
        ToolsVO vo = ToolsVO.newInstance(content, extendEntity);
        CmsToolsRespVO respVO = BeanUtils.toBean(vo, CmsToolsRespVO.class);
        respVO.setUpdateTime(content.getUpdateTime());
        respVO.setRelationCategoryId(extendEntity.getRelationCategory());
        Long usage = usageCountMonitoredDAO.getMonthlyUsage(id);
        respVO.setMonthlyUsage(usage);

        return success(respVO);
    }

    @GetMapping("/series")
    @PermitAll
    @Parameter(name = "series", description = "工具序列号", required = true, example = "1024")
    public CommonResult<CmsToolsRespVO> getToolsBySeries(@RequestParam("series") Long series) {
        CmsToolsDO tool = this.toolsService.getToolsBySeries(series);
        if (tool == null){
            throw exception(DATA_NOT_FOUND_BY_ID, "series", series);
        }

        CmsContentDO content = this.contentService.dao().getById(tool.getContentId());
        if (content == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", tool.getContentId());
        }

        ToolsVO vo = ToolsVO.newInstance(content, tool);
        CmsToolsRespVO respVO = BeanUtils.toBean(vo, CmsToolsRespVO.class);
        respVO.setUpdateTime(content.getUpdateTime());
        Long usage = usageCountMonitoredDAO.getMonthlyUsage(tool.getContentId());
        respVO.setMonthlyUsage(usage);

        return success(respVO);
    }



    @PermitAll
    @GetMapping("/test")
    public CommonResult<Boolean> getMyTest(){
        List<CmsToolsDO> list = toolsService.dao().lambdaQuery().list();
        List<Long> contentIds = list.stream().map(CmsToolsDO::getContentId).toList();
        List<CmsContentDO> contents = contentService.dao().lambdaQuery().in(CmsContentDO::getId, contentIds).list();

        //Map<Long, CmsToolsDO> toolsMap = list.stream().collect(Collectors.toMap(CmsToolsDO::getContentId, v -> v));
        Map<Long, CmsContentDO> toolsMap = contents.stream().collect(Collectors.toMap(CmsContentDO::getId, v -> v));

        for (CmsToolsDO tool : list){
            CmsContentDO content = toolsMap.get(tool.getContentId());
            tool.setLogo(CollUtil.getFirst(content.getImages()));
        }
        toolsService.dao().updateBatchById(list);

        //return error(401, "用户未登录");
        return CommonResult.success(true);
    }
}
