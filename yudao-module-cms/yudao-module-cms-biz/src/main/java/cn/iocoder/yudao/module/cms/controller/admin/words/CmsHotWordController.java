package cn.iocoder.yudao.module.cms.controller.admin.words;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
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
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.service.words.CmsHotWordService;

@Tag(name = "管理后台 - 热词")
@RestController
@RequestMapping("/cms/hot-word")
@Validated
public class CmsHotWordController {

    @Resource
    private CmsHotWordService hotWordService;

    @PostMapping("/create")
    @Operation(summary = "创建热词")
    @PreAuthorize("@ss.hasPermission('cms:hot-word:create')")
    public CommonResult<Long> createHotWord(@Valid @RequestBody CmsHotWordSaveReqVO createReqVO) {
        return success(hotWordService.createHotWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新热词")
    @PreAuthorize("@ss.hasPermission('cms:hot-word:update')")
    public CommonResult<Boolean> updateHotWord(@Valid @RequestBody CmsHotWordSaveReqVO updateReqVO) {
        hotWordService.updateHotWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除热词")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:hot-word:delete')")
    public CommonResult<Boolean> deleteHotWord(@RequestParam("ids") List<Long> ids) {
        hotWordService.deleteHotWord(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得热词")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:hot-word:query')")
    public CommonResult<CmsHotWordRespVO> getHotWord(@RequestParam("id") Long id) {
        CmsHotWordDO hotWord = hotWordService.getHotWord(id);
        return success(BeanUtils.toBean(hotWord, CmsHotWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得热词分页")
    @PreAuthorize("@ss.hasPermission('cms:hot-word:query')")
    public CommonResult<PageResult<CmsHotWordRespVO>> getHotWordPage(@Valid CmsHotWordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            pageReqVO.setOwner(siteId.toString());
        }
        PageResult<CmsHotWordDO> pageResult = hotWordService.getHotWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsHotWordRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出热词 Excel")
    @PreAuthorize("@ss.hasPermission('cms:hot-word:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportHotWordExcel(@Valid CmsHotWordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CmsHotWordDO> list = hotWordService.getHotWordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "热词.xls", "数据", CmsHotWordRespVO.class,
                        BeanUtils.toBean(list, CmsHotWordRespVO.class));
    }

}