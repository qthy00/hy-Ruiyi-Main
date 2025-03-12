package cn.iocoder.yudao.module.cms.controller.admin.contentRela;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Parameters;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.service.contentRela.CmsContentRelaService;

@Tag(name = "管理后台 - 相关内容")
@RestController
@RequestMapping("/cms/content-rela")
@Validated
@RequiredArgsConstructor
public class CmsContentRelaController {

    private final CmsContentRelaService contentRelaService;

    private final CmsContentService contentService;

    @PostMapping("/create")
    @Operation(summary = "创建相关内容")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:create')")
    public CommonResult<Boolean> createContentRela(@Valid @RequestBody CmsContentRelaSaveReqVO reqVO) {
        this.contentRelaService.createContentRela(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除相关内容")
    @Parameters({
            @Parameter(name = "contentId", description = "编号", required = true),
            @Parameter(name = "relaContentIds", description = "编号", required = true)
    })
    @PreAuthorize("@ss.hasPermission('cms:content-rela:delete')")
    public CommonResult<Boolean> deleteContentRela(@RequestParam("contentId") Long contentId,
                                                   @RequestBody @NotEmpty List<Long> relaContentIds) {
        contentRelaService.deleteContentRela(contentId, relaContentIds);
        return success(true);
    }


    @GetMapping("/page")
    @Operation(summary = "获得相关内容分页")
    @PreAuthorize("@ss.hasPermission('cms:content-rela:query')")
    public CommonResult<PageResult<CmsContentRelaRespVO>> getContentRelaPage(@Valid CmsContentRelaPageReqVO pageReqVO) {
        PageResult<CmsContentRelaDO> pageResult = contentRelaService.getContentRelaPage(pageReqVO);
        if(pageResult.getList().isEmpty()){
            return success(PageResult.empty());
        }else{
            List<Long> contentIds = pageResult.getList().stream().map(CmsContentRelaDO::getRelaContentId).toList();
            List<CmsContentDO> contents = this.contentService.dao()
                    .lambdaQuery()
                    .in(CmsContentDO::getId, contentIds)
                    .list();

            List<CmsContentRelaRespVO> respVO = BeanUtils.toBean(contents, CmsContentRelaRespVO.class);
            PageResult<CmsContentRelaRespVO> result = new PageResult<>(respVO, pageResult.getTotal());
            return success(result);

        }
    }

}