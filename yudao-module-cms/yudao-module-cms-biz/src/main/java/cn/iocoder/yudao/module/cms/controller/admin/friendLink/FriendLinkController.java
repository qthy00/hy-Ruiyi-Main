package cn.iocoder.yudao.module.cms.controller.admin.friendLink;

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

import cn.iocoder.yudao.framework.apilog.core.annotations.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.friendLink.FriendLinkDO;
import cn.iocoder.yudao.module.cms.service.friendLink.FriendLinkService;

/**
 * @author qthy-Lilia
 */
@Tag(name = "管理后台 - 网站友链配置")
@RestController
@RequestMapping("/cms/friend-link")
@Validated
public class FriendLinkController {

    @Resource
    private FriendLinkService friendLinkService;

    @PostMapping("/create")
    @Operation(summary = "创建网站友链配置")
    @PreAuthorize("@ss.hasPermission('cms:friend-link:create')")
    public CommonResult<Long> createFriendLink(@Valid @RequestBody FriendLinkSaveReqVO createReqVO) {
        return success(friendLinkService.createFriendLink(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新网站友链配置")
    @PreAuthorize("@ss.hasPermission('cms:friend-link:update')")
    public CommonResult<Boolean> updateFriendLink(@Valid @RequestBody FriendLinkSaveReqVO updateReqVO) {
        friendLinkService.updateFriendLink(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除网站友链配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('cms:friend-link:delete')")
    public CommonResult<Boolean> deleteFriendLink(@RequestParam("id") Long id) {
        friendLinkService.deleteFriendLink(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得网站友链配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('cms:friend-link:query')")
    public CommonResult<FriendLinkRespVO> getFriendLink(@RequestParam("id") Long id) {
        FriendLinkDO friendLink = friendLinkService.getFriendLink(id);
        return success(BeanUtils.toBean(friendLink, FriendLinkRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得网站友链配置分页")
    @PreAuthorize("@ss.hasPermission('cms:friend-link:query')")
    public CommonResult<PageResult<FriendLinkRespVO>> getFriendLinkPage(@Valid FriendLinkPageReqVO pageReqVO) {
        PageResult<FriendLinkDO> pageResult = friendLinkService.getFriendLinkPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FriendLinkRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出网站友链配置 Excel")
    @PreAuthorize("@ss.hasPermission('cms:friend-link:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFriendLinkExcel(@Valid FriendLinkPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FriendLinkDO> list = friendLinkService.getFriendLinkPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "网站友链配置.xls", "数据", FriendLinkRespVO.class,
                        BeanUtils.toBean(list, FriendLinkRespVO.class));
    }

}