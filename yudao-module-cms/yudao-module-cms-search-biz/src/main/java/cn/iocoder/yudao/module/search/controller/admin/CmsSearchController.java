package cn.iocoder.yudao.module.search.controller.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.service.CmsSearchService;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.ES_CONNECT_FAIL;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 22:02
 **/
@Tag(name = "管理后台 - 全文检索")
@RestController
@RequestMapping("/cms/search")
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsSearchController {


    private final CmsSearchService searchService;

    private final CmsContentService contentService;

    private final ContentIndexService contentIndexService;

    private void checkElasticSearchEnabled() {
        boolean unavailable = this.contentIndexService.isElasticSearchUnavailable();
        if(unavailable){
            throw exception(ES_CONNECT_FAIL);
        }
    }

    @GetMapping("/question")
    @Operation(summary = "全文检索题目列表")
    public CommonResult<PageResult<CmsQuestionDoc>> searchQuestion(@Valid CmsSearchQuestionReqVO reqVO) {
        return success(searchService.queryDocument(reqVO));
    }

    @GetMapping("/fp")
    @Operation(summary = "给所有数据加上指纹")
    @Parameter(name = "size", description = "批量数",  required = true, example = "100")
    public CommonResult<Boolean> insertFingerprint(@RequestParam("size") int size) {
        searchService.updateFingerprint(size);
        return success(true);
    }

    @GetMapping("/duplicate")
    @Operation(summary = "查询重复数据")
    public CommonResult<PageResult<List<CmsQuestionDoc>>> groupDocuments(@Valid CmsSearchQuestionReqVO reqVO) throws IOException {
        return success(searchService.groupDuplicateDocuments(reqVO));
    }


    @PostMapping("/build/{contentId}")
    @Operation(summary = "重建内容索引")
    public CommonResult<Boolean> buildContentIndex(@PathVariable("contentId") Long contentId){
        this.checkElasticSearchEnabled();
        CmsContentDO content = this.contentService.dao().getById(contentId);
        if(content == null){
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
        }
        IContentType ct = ContentCoreUtils.getContentType(content.getContentType());
        IContent<?> icontent = ct.loadContent(content);
        this.contentIndexService.createContentDoc(icontent);
        return success(true);
    }

}
