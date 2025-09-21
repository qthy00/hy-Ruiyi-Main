package cn.iocoder.yudao.module.cms.controller.app.content;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.utils.SafeConditionParser;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.AppCmsArticleRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.AppCmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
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
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Arrays;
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
    @Parameters({
            @Parameter(name = "condition", description = "扩展Sql语句", required = false),
            @Parameter(name = "catalogId", description = "栏目ID", required = true),
            @Parameter(name = "contentType", description = "内容类型", required = false),
            @Parameter(name = "sort", description = "排序方式", required = false),
            @Parameter(name = "hasAttr", description = "包含内容属性", required = false),
            @Parameter(name = "noAttr", description = "不包含内容属性", required = false),
            @Parameter(name = "tags", description = "标签", required = false),
    })
    public CommonResult<ContentVO> getContent(@RequestParam("catalogId") Long catalogId,
                                                     @RequestParam(value = "tableName", required = false) String condition,
                                                     @RequestParam(value = "contentType", required = false) String contentType,
                                                     @RequestParam(value = "sort", required = false) String sort,
                                                     @RequestParam(value = "hasAttr", required = false) String hasAttr,
                                                     @RequestParam(value = "noAttr", required = false) String noAttr,
                                                     @RequestParam(value = "tags", required = false) String tags) {

        MPJLambdaWrapper<CmsContentDO> q= new MPJLambdaWrapper<CmsContentDO>()
                .select(CmsContentDO::getId);

        buildQuery(catalogId, condition, contentType, sort, hasAttr, noAttr, tags, q);
        CmsContentDO content = contentService.getContentByQuery(q);
        if(content == null) return success(null);
        Long contentId = content.getId();

        IContentType ct = ContentCoreUtils.getContentType(contentType);
        // 获取初始化数据
        ContentVO vo = ct.initEditor(catalogId, contentId);
        return success(vo);
    }

    private void buildQuery(Long catalogId, String condition, String contentType, String sort, String hasAttr, String noAttr, String tags, MPJLambdaWrapper<CmsContentDO> q) {
        q.leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId);
        q.eq(CmsContentAssignDO::getCategoryId, catalogId);
        if (StringUtils.isNotEmpty(contentType)) {
            q.eq(CmsContentDO::getContentType, contentType);
        }
        if (StringUtils.isNotEmpty(hasAttr)) {
            int attrTotal = ContentAttribute.convertInt(hasAttr.split(","));
            q.apply(attrTotal > 0, "attributes&{0}={1}", attrTotal, attrTotal);
        }
        if (StringUtils.isNotEmpty(noAttr)) {
            String[] contentAttrs = noAttr.split(",");
            int attrTotal = ContentAttribute.convertInt(contentAttrs);
            for (String attr : contentAttrs) {
                int bit = ContentAttribute.bit(attr);
                q.apply(bit > 0, "attributes&{0}<>{1}", attrTotal, bit);
            }
        }
        if (StringUtils.isNotEmpty(tags)) {
            List<String> tagList = Arrays.stream(tags.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .toList();

            if(CollUtil.isNotEmpty(tagList)){
                Set<Long> tagIds = tagService.getTagIds(tagList);
                if(CollUtil.isNotEmpty(tagIds)){
                    q.and(wrapper -> {
                        for (Long tagId : tagIds) {
                            wrapper.or().like(CmsContentDO::getTags, tagId.toString());
                        }
                    });
                }
            }
        }
        q.apply(SafeConditionParser.isSafe(condition), condition);
        if (CmsContentTag.SortTagAttr.isRecent(sort)) {
            q.orderByDesc(CmsContentDO::getPublishDate);
        } else if(CmsContentTag.SortTagAttr.isViews(sort)) {
            q.orderByDesc(CmsContentDO::getViewCount);
        } else {
            q.orderByDesc(CmsContentDO::getSortFlag);
        }
    }


    @GetMapping("/list")
    @Operation(summary = "获得指定条件的内容列表")
    @PermitAll
    @Parameters({
            @Parameter(name = "condition", description = "扩展Sql语句", required = false),
            @Parameter(name = "catalogId", description = "栏目ID", required = true),
            @Parameter(name = "contentType", description = "内容类型", required = false),
            @Parameter(name = "sort", description = "排序方式", required = false),
            @Parameter(name = "hasAttr", description = "包含内容属性", required = false),
            @Parameter(name = "noAttr", description = "不包含内容属性", required = false),
            @Parameter(name = "tags", description = "标签", required = false),
    })
    public CommonResult<List<AppCmsContentRespVO>> getContentList(@RequestParam("catalogId") Long catalogId,
                                                                  @RequestParam(value = "tableName", required = false) String condition,
                                                                  @RequestParam(value = "contentType", required = false) String contentType,
                                                                  @RequestParam(value = "sort", required = false) String sort,
                                                                  @RequestParam(value = "hasAttr", required = false) String hasAttr,
                                                                  @RequestParam(value = "noAttr", required = false) String noAttr,
                                                                  @RequestParam(value = "tags", required = false) String tags) {

        MPJLambdaWrapper<CmsContentDO> q= new MPJLambdaWrapper<CmsContentDO>()
                .select(CmsContentDO::getId,
                        CmsContentDO::getTitle,
                        CmsContentDO::getPublishDate);

        buildQuery(catalogId, condition, contentType, sort, hasAttr, noAttr, tags, q);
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