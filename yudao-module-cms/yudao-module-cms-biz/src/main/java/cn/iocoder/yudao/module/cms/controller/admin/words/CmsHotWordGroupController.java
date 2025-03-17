package cn.iocoder.yudao.module.cms.controller.admin.words;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import org.apache.poi.ss.formula.functions.T;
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
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.service.words.CmsHotWordGroupService;

@Tag(name = "管理后台 - 热词分组")
@RestController
@RequestMapping("/cms/hot-word-group")
@Validated
public class CmsHotWordGroupController {

    @Resource
    private CmsHotWordGroupService hotWordGroupService;

    @PostMapping("/create")
    @Operation(summary = "创建热词分组")
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:create')")
    public CommonResult<Long> createHotWordGroup(@Valid @RequestBody CmsHotWordGroupSaveReqVO createReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        if (siteId != null) {
            createReqVO.setOwner(siteId.toString());
        }
        return success(hotWordGroupService.createHotWordGroup(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新热词分组")
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:update')")
    public CommonResult<Boolean> updateHotWordGroup(@Valid @RequestBody CmsHotWordGroupSaveReqVO updateReqVO) {
        hotWordGroupService.updateHotWordGroup(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除热词分组")
    @Parameter(name = "ids", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:delete')")
    public CommonResult<Boolean> deleteHotWordGroup(@RequestParam("ids") List<Long> ids) {
        hotWordGroupService.deleteHotWordGroup(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得热词分组")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:query')")
    public CommonResult<CmsHotWordGroupRespVO> getHotWordGroup(@RequestParam("id") Long id) {
        CmsHotWordGroupDO hotWordGroup = hotWordGroupService.getHotWordGroup(id);
        return success(BeanUtils.toBean(hotWordGroup, CmsHotWordGroupRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得热词分组分页")
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:query')")
    public CommonResult<PageResult<CmsHotWordGroupRespVO>> getHotWordGroupPage(@Valid CmsHotWordGroupPageReqVO pageReqVO) {
        PageResult<CmsHotWordGroupDO> pageResult = hotWordGroupService.getHotWordGroupPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CmsHotWordGroupRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得热词组分页")
    @PreAuthorize("@ss.hasPermission('cms:tag-word-group:query')")
    public CommonResult<List<CmsTagWordGroupSimpleRespVO>> getHotWordGroupSimpleList() {
        Long siteId = ServletUtils.getCurrentSite();
        List<CmsHotWordGroupDO> pageResult = hotWordGroupService.getHotWordGroupList(siteId);
        return success(BeanUtils.toBean(pageResult, CmsTagWordGroupSimpleRespVO.class));
    }


    @GetMapping("/options")
    @Operation(summary = "获得热词分组选项")
    @PreAuthorize("@ss.hasPermission('cms:hot-word-group:query')")
    public CommonResult<List<Map<String, Object>>> getHotWordOptions() {
        Long siteId = ServletUtils.getCurrentSite();
        List<CmsHotWordGroupDO> list = hotWordGroupService.getHotWordGroupList(siteId);
        List<Map<String, Object>> options = new ArrayList<>();
        list.forEach(g -> {
            options.add(Map.of("code", g.getCode(), "name", g.getName()));
        });
        return success(options);
    }

}