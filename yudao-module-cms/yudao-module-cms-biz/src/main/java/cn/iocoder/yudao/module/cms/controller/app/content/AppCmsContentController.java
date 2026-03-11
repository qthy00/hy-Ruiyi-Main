package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.AppCmsArticleRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.AppCmsContentReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.AppCmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import cn.iocoder.yudao.module.cms.template.impl.tag.CmsContentTag;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户APP - 内容信息")
@RestController
@RequestMapping("/cms/content")
@Validated
@RequiredArgsConstructor
public class AppCmsContentController {

    private final CmsColumnService catalogService;

    private final CmsContentService contentService;

    private final CmsTagWordService tagService;

    private final CmsArticleMapper articleMapper;

    private final AdminUserApi adminUserApi;

    @GetMapping("/get")
    @Operation(summary = "获得指定条件的内容")
    @PermitAll
    public CommonResult<ContentVO> getContent(@Valid AppCmsContentReqVO reqVO) {

        if(!IdUtils.validate(reqVO.getSiteId()) && IdUtils.validate(reqVO.getCatalogId())){
            CmsColumnDO catalog = catalogService.getCatalog(reqVO.getCatalogId());
            reqVO.setSiteId(catalog.getSiteId());
        }

        MPJLambdaWrapper<CmsContentDO> q= new MPJLambdaWrapper<CmsContentDO>()
                .select(CmsContentDO::getId);

        buildQuery(reqVO, q);
        CmsContentDO content = contentService.getContentByQuery(q);
        if(content == null) return success(null);
        Long contentId = content.getId();

        IContentType ct = ContentCoreUtils.getContentType(reqVO.getContentType());
        // 获取初始化数据
        ContentVO vo = ct.initEditor(reqVO.getCatalogId(), contentId);
        return success(vo);
    }

    private void buildQuery(AppCmsContentReqVO reqVO,  MPJLambdaWrapper<CmsContentDO> q) {
        q.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                .select(CmsContentAssignDO::getCategoryId, CmsContentAssignDO::getCategoryName);
        if(IdUtils.validate(reqVO.getCatalogId())){
            q.eq(CmsContentAssignDO::getCategoryId, reqVO.getCatalogId());
        }

        if(CollUtil.isNotEmpty(reqVO.getCatalogIds())){
            q.in(CmsContentAssignDO::getCategoryId, reqVO.getCatalogIds());
        }

        if (StringUtils.isNotEmpty(reqVO.getContentType())) {
            q.eq(CmsContentDO::getSiteId, reqVO.getSiteId());
            q.eq(CmsContentDO::getContentType, reqVO.getContentType());
            q.eq(CmsContentDO::getStatus, ContentStatus.PUBLISHED);
        }
        if (ArrayUtil.isNotEmpty(reqVO.getHasAttr())) {
            String[] array = reqVO.getHasAttr().toArray(new String[0]);
            int attrTotal = ContentAttribute.convertInt(array);
            q.apply(attrTotal > 0, "attributes&{0}={1}", attrTotal, attrTotal);
        }
        if (ArrayUtil.isNotEmpty(reqVO.getNoAttr())) {
            String[] contentAttrs = reqVO.getNoAttr().toArray(new String[0]);
            int attrTotal = ContentAttribute.convertInt(contentAttrs);
            for (String attr : contentAttrs) {
                int bit = ContentAttribute.bit(attr);
                q.apply(bit > 0, "attributes&{0}<>{1}", attrTotal, bit);
            }
        }
        if (ArrayUtil.isNotEmpty(reqVO.getTags())) {
            List<String> tagList = reqVO.getTags().stream()
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .toList();

            if(CollUtil.isNotEmpty(tagList)){
                Set<Long> tagIds = tagService.getTagIds(tagList);
                if(CollUtil.isNotEmpty(tagIds)){
                    q.and(wrapper -> {
                        for (Long tagId : tagIds) {
                            wrapper.or().apply("FIND_IN_SET({0}, tags)", tagId.toString());
//                            wrapper.or().like(CmsContentDO::getTags, tagId.toString());
                        }
                    });
                }
            }
        }
        q.apply(SafeConditionParser.isSafe(reqVO.getCondition()), reqVO.getCondition());
        if (CmsContentTag.SortTagAttr.isRecent(reqVO.getSort())) {
            q.orderByDesc(CmsContentDO::getPublishDate);
        } else if(CmsContentTag.SortTagAttr.isViews(reqVO.getSort())) {
            q.orderByDesc(CmsContentDO::getViewCount);
        } else {
            q.orderByDesc(CmsContentDO::getSortFlag);
        }

        if(reqVO.getLimit() != null){
            q.last("limit " + reqVO.getLimit());
        }
    }


    @GetMapping("/list")
    @Operation(summary = "获得指定条件的内容列表")
    @PermitAll
    public CommonResult<List<AppCmsContentRespVO>> getContentList(@Valid AppCmsContentReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        MPJLambdaWrapper<CmsContentDO> q= new MPJLambdaWrapper<CmsContentDO>()
                .select(CmsContentDO::getId,
                        CmsContentDO::getTitle,
                        CmsContentDO::getPublishDate
                        );

        buildQuery(reqVO, q);
        List<CmsContentDO> list = contentService.getContentListByQuery(q);


        return success(BeanUtils.toBean(list, AppCmsContentRespVO.class));
    }


    @GetMapping("/article")
    @Operation(summary = "获得指定条件的内容")
    @PermitAll
    @Parameter(name = "id", description = "内容id", required = true)
    public CommonResult<AppCmsArticleRespVO> getArticle(@RequestParam("id") Long id) {

        String contentHtml;
        Long contentId = id;
        CmsContentDO content = contentService.getContent(id);
        AppCmsArticleRespVO vo = new AppCmsArticleRespVO()
                .setId(contentId)
                .setTitle(content.getTitle())
                .setPublishDate(content.getPublishDate());
        if (content.isLinkContent()) {
            return success(vo);
        }
        if (ContentCopyType.isMapping(content.getCopyType())) {
            contentId = content.getCopyId();
        }
        CmsArticleDO articleDetail = this.articleMapper.selectById(contentId);
        if (Objects.isNull(articleDetail)) {
            return error(1_030_004_404,"Article details not found: " + contentId);
        }
        contentHtml = articleDetail.getContentHtml();
        vo.setContentHtml(contentHtml);
        return success(vo);
    }




    @PostMapping
    @Operation(summary = "新增内容")
    @PermitAll
    @Parameters({
            @Parameter(name = "contentType", description = "内容类型", required = true),
            @Parameter(name = "userId", description = "用户编号", required = true)
    })
    public CommonResult<String> createContent(@RequestParam("contentType") String contentType,
                                              @RequestParam("userId") Long userId,
                                              HttpServletRequest request) throws IOException {

        AdminUserRespDTO user = adminUserApi.getUser(userId);
        IContentType ct = ContentCoreUtils.getContentType(contentType);
        IContent<?> content = ct.readFrom(request.getInputStream());
        content.setOperator(user);
        AsyncTask task = this.contentService.addContent(content);
        return success(task.getTaskId());
    }



    @PostMapping("/custom_delete")
    @Operation(summary = "归档待审核表信息")
    @PermitAll
    @TenantIgnore
    @Parameters({
            @Parameter(name = "tableName", description = "数据表名", required = true),
            @Parameter(name = "id", description = "数据ID", required = true)
    })
    public CommonResult<Boolean> customDeleteContent(@RequestParam("tableName") String tableName,
                                                     @RequestParam("id") Long id) {

        contentService.customDeleteContent(tableName, id);
        return success(true);
    }



}