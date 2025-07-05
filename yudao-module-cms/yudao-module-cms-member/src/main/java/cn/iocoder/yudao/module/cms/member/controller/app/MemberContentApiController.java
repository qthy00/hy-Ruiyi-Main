package cn.iocoder.yudao.module.cms.member.controller.app;


import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentDynamicDataVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.TagQuestionVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.tools.ToolsVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.fixed.dict.QuestionCreateType;
import cn.iocoder.yudao.module.cms.fixed.dict.QuestionType;
import cn.iocoder.yudao.module.cms.member.CmsMemberConstants;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContentType;
import cn.iocoder.yudao.module.cms.service.content.impl.ToolsContent;
import cn.iocoder.yudao.module.cms.service.content.impl.ToolsContentType;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.MemberFavoritePageReqVO;
import cn.iocoder.yudao.module.cms.member.domain.vo.ContentDynamicDataWithContributorVO;
import cn.iocoder.yudao.module.cms.member.domain.vo.ContributorVO;
import cn.iocoder.yudao.module.cms.member.domain.vo.FavoriteContentVO;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeDataTypeEnum;
import cn.iocoder.yudao.module.member.listener.event.AfterMemberCancelFavoriteEvent;
import cn.iocoder.yudao.module.member.listener.event.BeforeMemberFavoriteEvent;
import cn.iocoder.yudao.module.member.service.favorite.FavoriteService;
import cn.iocoder.yudao.module.member.service.like.MemberLikeService;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.N;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;


@Tag(name = "用户APP - 会员收藏内容API接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/cms/member")
public class MemberContentApiController {

    private final FavoriteService memberFavoritesService;

    private final MemberLikeService memberLikeService;

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsQuestionService questionService;

    private final MemberStatDataService memberStatDataService;

    private final ContentDynamicDataService contentDynamicDataService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private final CmsToolsService toolsService;

    /**
     * 内容动态数据，评论数、点赞数、收藏数、浏览数
     */
    @GetMapping("/content/data")
    @Operation(summary = "内容动态数据")
    public CommonResult<List<ContentDynamicDataWithContributorVO>> getContentDynamicData(@RequestParam("ids") String contentIdsStr) {
        if (StrUtils.isEmpty(contentIdsStr)) {
            return success(List.of());
        }
        List<String> contentIds = Stream.of(contentIdsStr.split(",")).toList();
        if (contentIds.isEmpty()) {
            return success(List.of());
        }
        List<ContentDynamicDataVO> list = this.contentDynamicDataService.getContentDynamicDataList(contentIds);
        List<ContentDynamicDataWithContributorVO> values = list.stream().map(data -> {
            ContentDynamicDataWithContributorVO vo = new ContentDynamicDataWithContributorVO(data);
            if (IdUtils.validate(vo.getContributorId())) {
                MemberCacheVO memberCache = this.memberStatDataService.getMemberCache(vo.getContributorId());
                ContributorVO contributor = new ContributorVO();
                contributor.setUid(memberCache.getMemberId());
                contributor.setDisplayName(memberCache.getDisplayName());
                contributor.setAvatar(memberCache.getAvatar());
                contributor.setSlogan(memberCache.getSlogan());
                contributor.setStat(memberCache.getStat());
                vo.setContributor(contributor);
            }
            return vo;
        }).toList();
        return success(values);
    }

    /**
     * 内容作者信息
     */
    @GetMapping("/{uid}/data")
    @Operation(summary = "内容作者信息")
    public CommonResult<MemberCacheVO> getMemberData(@PathVariable("uid") Long memberId) {
        MemberCacheVO memberCache = this.memberStatDataService.getMemberCache(memberId);
        return success(memberCache);
    }

    /**
     * 收藏内容列表
     */
    @GetMapping("/{uid}/favorites")
    @Operation(summary = "收藏内容列表")
    public CommonResult<PageResult<FavoriteContentVO>> getMemberFavorites(
            @RequestParam(required = false, defaultValue = "16") @Min(1) Integer limit,
            @RequestParam(required = false, defaultValue = "0") @Min(0) Long offset) {
        Long memberId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        List<FavoriteDO> memberFavorites = this.memberFavoritesService
                .getMemberFavorites(memberId, siteId, CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE, offset, limit);
        List<Long> contentIds = memberFavorites.stream().map(FavoriteDO::getDataId).toList();
        List<FavoriteContentVO> contents = this.contentService.dao().lambdaQuery()
                .in(CmsContentDO::getId, contentIds)
                .list()
                .stream()
                .map(FavoriteContentVO::newInstance)
                .toList();

        return success(new PageResult<>(contents, (long) contentIds.size()));
    }


    /**
     * 收藏内容列表
     */
    @GetMapping("/favorites/list")
    @Operation(summary = "收藏内容列表")
    public CommonResult<PageResult<?>> getMemberFavorites(@Valid MemberFavoritePageReqVO reqVO) {
        Long memberId = getLoginUserId();
        reqVO.setUserId(memberId);

        Long siteId = ServletUtils.getCurrentSite();
        // Step 1: 查询收藏记录
        List<FavoriteDO> memberFavorites = this.memberFavoritesService
                .getMemberFavorites(memberId, siteId, CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE, reqVO.getOffset(), null);

        if (CollUtil.isEmpty(memberFavorites)) {
            return success(PageResult.empty());
        }

        List<Long> contentIds = memberFavorites.stream().map(FavoriteDO::getDataId).toList();
        // Step 2: 查询内容
        List<CmsContentDO> contents = this.contentService.dao().lambdaQuery()
                .in(CmsContentDO::getId, contentIds)
                .like(StringUtils.isNoneEmpty(reqVO.getContent()), CmsContentDO::getTitle, reqVO.getContent())
                .eq(reqVO.getContentType() != null, CmsContentDO::getContentType, reqVO.getContentType())
                .list();

        if (CollUtil.isEmpty(contents)) {
            return success(PageResult.empty());
        }

        // Step 3: 题目内容处理
        if(QuestionContentType.ID.equals(reqVO.getContentType())){

            List<Long> filteredContentIds = contents.stream().map(CmsContentDO::getId).toList();

            CmsQuestionPageReqVO request = new CmsQuestionPageReqVO()
                .setContentIds(filteredContentIds)
                .setType(reqVO.getQuestionType())
                .setSourceType(reqVO.getSourceType());
            request.setPageSize(reqVO.getLimit());

            PageResult<CmsQuestionDO> questionPage = questionService.getQuestionList(request);
            List<CmsQuestionDO> questions = questionPage.getList();
            if(CollUtil.isEmpty(questions)){
                return success(PageResult.empty());
            }

            Map<Long, CmsQuestionDO> questionMap  = questions.stream()
                    .collect(Collectors.toMap(CmsQuestionDO::getContentId, q -> q));
            // Step 4: 获取题目对应的栏目名
            List<CmsContentAssignDO> list = cmsContentAssignMapper.selectList(CmsContentAssignDO::getInfoId, filteredContentIds);
            Map<Long, List<String>> contentToCatalogMap = list.stream()
                    .collect(Collectors.groupingBy(
                            CmsContentAssignDO::getInfoId,
                            Collectors.mapping(CmsContentAssignDO::getCategoryName, Collectors.toList())
                    ));

            // Step 5: 构造结果 VO
            List<TagQuestionVO> voList = BeanUtils.toBean(questions, TagQuestionVO.class);
            voList.forEach(q -> {
                CmsQuestionDO questionDO = questionMap.get(q.getContentId());
                q.setType(QuestionType.getLabel(questionDO.getType()));
                q.setSourceType(QuestionCreateType.getLabel(questionDO.getSourceType()));
                q.setCategoryNames(contentToCatalogMap.get(q.getContentId()));
            });

            return success(new PageResult<>(voList, questionPage.getTotal()));
        }

        if(ToolsContentType.ID.equals(reqVO.getContentType())){
            List<Long> filteredContentIds = contents.stream().map(CmsContentDO::getId).toList();
            LambdaQueryWrapper<CmsToolsDO> q = new LambdaQueryWrapper<CmsToolsDO>().in(CmsToolsDO::getContentId, filteredContentIds);
            Page<CmsToolsDO> page = toolsService.dao().page(new Page<>(1, reqVO.getLimit(), false), q);

            Map<Long, CmsContentDO> contentMap = contents
                    .stream()
                    .collect(Collectors.toMap(CmsContentDO::getId, c -> c));

            List<ToolsVO> voList = page.getRecords()
                    .stream()
                    .map(t -> ToolsVO.newInstance(contentMap.get(t.getContentId()), t))
                    .toList();
            return success(new PageResult<>(voList, page.getTotal()));
        }

        // Step 6: 非题目内容，直接返回内容
        return success(new PageResult<>(contents, (long) contentIds.size()));
    }

    /**
     * 收藏内容列表
     */
    @GetMapping("/favorites/ids")
    @Operation(summary = "收藏内容列表")
    public CommonResult<List<Long>> getMemberFavoritesDataIds(@Valid MemberFavoritePageReqVO reqVO) {
        Long memberId = getLoginUserId();
        reqVO.setUserId(memberId);

        Long siteId = ServletUtils.getCurrentSite();
        // Step 1: 查询收藏记录
        List<FavoriteDO> memberFavorites = this.memberFavoritesService
                .getMemberFavorites(memberId, siteId, CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE, reqVO.getOffset(), null);

        if (CollUtil.isEmpty(memberFavorites)) {
            return success(List.of());
        }
        List<Long> contentIds = memberFavorites.stream().map(FavoriteDO::getDataId).toList();
        return success(contentIds);
    }




    /**
     * 收藏内容
     */
    @GetMapping("/favorites")
    @Operation(summary = "是否已收藏")
    @Parameter(name = "dataId", description = "编号", required = true, example = "1024")
    @Parameter(name = "type", description = "类型", required = true)
    public CommonResult<Boolean> getMemberFavoritesStatus(@RequestParam("dataId") Long dataId,
                                                          @RequestParam("type") String type) {
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return error(404, "用户未登录");
        }
        return success(memberFavoritesService.getCollectStatus(dataId, type, userId));
    }

    /**
     * 收藏内容
     */
    @PostMapping("/favorites")
    @Operation(summary = "内容的收藏或移除")
    public CommonResult<Boolean> memberFavorites(@Valid @RequestBody FavoriteSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        if (!IdUtils.validate(userId)) {
            return error(401, "用户未登录");
        }
        reqVO.setUserId(userId);

        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);

        Boolean isFavorite = reqVO.getIsFavorite();

        // 如果是内容类型，检查数据是否存在
        if (CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE.equals(reqVO.getType())) {
            CmsContentDO content = this.contentService.dao().getById(reqVO.getDataId());
            if(Objects.isNull(content)){
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", reqVO.getDataId());
            }
        }
        // 执行收藏或取消收藏逻辑
        if (isFavorite) {
            memberFavoritesService.createFavorite(reqVO);
            updateFavoriteCount(reqVO.getDataId(), reqVO.getType(), true);
        } else {
            memberFavoritesService.deleteFavoriteByDataId(reqVO.getDataId(), reqVO.getType(), userId);
            updateFavoriteCount(reqVO.getDataId(), reqVO.getType(), false);
        }
        return success(true);
    }

    // 提取公共方法，更新收藏数
    private void updateFavoriteCount(Long dataId, String type, boolean increase) {
        if (!CmsMemberConstants.MEMBER_FAVORITES_DATA_TYPE.equals(type)) {
            return;
        }
        if (increase) {
            contentDynamicDataService.increaseFavoriteCount(dataId);
        } else {
            contentDynamicDataService.decreaseFavoriteCount(dataId);
        }
    }
    /**
     * 点赞内容列表
     */
    @GetMapping("/{uid}/likes")
    @Operation(summary = "点赞内容列表")
    public CommonResult<PageResult<FavoriteContentVO>> getMemberLikes(
            @PathVariable("uid") Long memberId,
            @RequestParam(required = false, defaultValue = "16") @Min(1) Integer limit,
            @RequestParam(required = false, defaultValue = "0") @Min(0) Long offset) {
        List<MemberLikeDO> memberLikes = this.memberLikeService
                .getMemberLikes(memberId, MemberLikeDataTypeEnum.CMS_CONTENT.getCode(), limit, offset);
        List<Long> contentIds = memberLikes.stream().map(MemberLikeDO::getDataId).toList();
        List<FavoriteContentVO> contents = this.contentService.dao().lambdaQuery().in(CmsContentDO::getId, contentIds)
                .list().stream().map(FavoriteContentVO::newInstance).toList();
        return success(new PageResult<>(contents, (long) contentIds.size()));
    }


}
