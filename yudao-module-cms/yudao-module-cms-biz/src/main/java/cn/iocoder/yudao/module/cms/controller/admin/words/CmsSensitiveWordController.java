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
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import cn.iocoder.yudao.module.cms.service.words.CmsSensitiveWordService;

@Tag(name = "管理后台 - 敏感词")
@RestController
@RequestMapping("/cms/sensitive-word")
@Validated
public class CmsSensitiveWordController {

    @Resource
    private CmsSensitiveWordService sensitiveWordService;

    @PostMapping("/create")
    @Operation(summary = "创建敏感词")
    @PreAuthorize("@ss.hasPermission('cms:sensitive-word:create')")
    public CommonResult<Long> createSensitiveWord(@Valid @RequestBody CmsSensitiveWordSaveReqVO createReqVO) {
        return success(sensitiveWordService.createSensitiveWord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新敏感词")
    @PreAuthorize("@ss.hasPermission('cms:sensitive-word:update')")
    public CommonResult<Boolean> updateSensitiveWord(@Valid @RequestBody CmsSensitiveWordSaveReqVO updateReqVO) {
        sensitiveWordService.updateSensitiveWord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除敏感词")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:sensitive-word:delete')")
    public CommonResult<Boolean> deleteSensitiveWord(@RequestParam("ids") List<Long> ids) {
        sensitiveWordService.deleteSensitiveWord(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得敏感词")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:sensitive-word:query')")
    public CommonResult<CmsSensitiveWordRespVO> getSensitiveWord(@RequestParam("id") Long id) {
        CmsSensitiveWordDO sensitiveWord = sensitiveWordService.getSensitiveWord(id);
        return success(BeanUtils.toBean(sensitiveWord, CmsSensitiveWordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得敏感词分页")
    @PreAuthorize("@ss.hasPermission('cms:sensitive-word:query')")
    public CommonResult<PageResult<CmsSensitiveWordRespVO>> getSensitiveWordPage(@Valid CmsSensitiveWordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            pageReqVO.setOwner(siteId.toString());
        }
        PageResult<CmsSensitiveWordDO> pageResult = sensitiveWordService.getSensitiveWordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsSensitiveWordRespVO.class));
    }

    @GetMapping("/check")
    @Operation(summary = "查找指定内容中的敏感词")
    public CommonResult<Set<String>> exportSensitiveWordExcel(@RequestBody String text) {
        Set<String> words = sensitiveWordService.check(text);
        return success(words);
    }

}