package cn.iocoder.yudao.module.cms.controller.admin.words;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import io.swagger.v3.oas.annotations.Parameters;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;

@Tag(name = "管理后台 - 标签词")
@RestController
@RequestMapping("/cms/tag-word")
@Validated
public class CmsTagWordController {

    @Resource
    private CmsTagWordService tagWordService;

    @PostMapping("/create")
    @Operation(summary = "创建标签词")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:create')")
    public CommonResult<Long> createTagWord(@Valid @RequestBody CmsTagWordSaveReqVO createReqVO) {
        return success(tagWordService.createTagWord(createReqVO));
    }

    @PostMapping("/batch-create")
    @Operation(summary = "批量创建标签词")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:create')")
    public CommonResult<List<String>> createTagWordBatch(@Valid @RequestBody CmsTagWordBatchSaveReqVO createReqVO) {
        List<String> respVO = tagWordService.batchAddTagWord(createReqVO);
        return success(respVO);
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签词")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:update')")
    public CommonResult<Boolean> updateTagWord(@Valid @RequestBody CmsTagWordSaveReqVO updateReqVO) {
        tagWordService.updateTagWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签词")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:tag-word:delete')")
    public CommonResult<Boolean> deleteTagWord(@RequestParam("ids") List<Long> ids) {
        tagWordService.deleteTagWord(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签词")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<CmsTagWordRespVO> getTagWord(@RequestParam("id") Long id) {
        CmsTagWordDO tagWord = tagWordService.getTagWord(id);
        return success(BeanUtils.toBean(tagWord, CmsTagWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得标签词分页")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<PageResult<CmsTagWordRespVO>> getTagWordPage(@Valid CmsTagWordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            pageReqVO.setOwner(siteId.toString());
        }
        PageResult<CmsTagWordDO> pageResult = tagWordService.getTagWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsTagWordRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得标签词列表")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    @Parameters({
            @Parameter(name = "groupId", description = "分组编号", required = true, example = "1"),
            @Parameter(name = "query", description = "查询", required = false, example = "1")
    })
    public CommonResult<List<CmsTagWordRespVO>> getTagWordList(@RequestParam("groupId") @Min(1) Long groupId,
                                                               @RequestParam(value = "query", required = false) String query) {
        List<CmsTagWordDO> result = tagWordService.getTagWordList(groupId, query);
        return success(BeanUtils.toBean(result, CmsTagWordRespVO.class));
    }


    @GetMapping("/map")
    @Operation(summary = "获得标签词列表")
    @PreAuthorize("@ss.hasPermission('cms:tag-word:query')")
    public CommonResult<Map<String , List<CmsTagWordRespVO>>> getContentTypeTagMap() {
        Long siteId = ServletUtils.getCurrentSite();
        if (!IdUtils.validate(siteId)) {
            return error(1_030_004_053, "系统异常错误：无站点ID");
        }

        Map<String , List<CmsTagWordRespVO>> result = tagWordService.getContentTypeTagMap(siteId);


        return success(result);
    }


}