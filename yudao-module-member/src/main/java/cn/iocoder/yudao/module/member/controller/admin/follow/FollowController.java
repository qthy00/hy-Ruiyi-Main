package cn.iocoder.yudao.module.member.controller.admin.follow;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowRespVO;
import cn.iocoder.yudao.module.member.controller.admin.follow.vo.FollowSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.follow.FollowDO;
import cn.iocoder.yudao.module.member.service.follow.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-16 15:44
 **/
@Tag(name = "管理后台 - 用户关注表")
@RestController
@RequestMapping("/member/follow")
@Validated
public class FollowController {

    @Resource
    private FollowService followService;

    @PostMapping("/create")
    @Operation(summary = "创建用户关注表")
    @PreAuthorize("@ss.hasPermission('member:follow:create')")
    public CommonResult<Long> createFollow(@Valid @RequestBody FollowSaveReqVO createReqVO) {
        return success(followService.createFollow(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户关注表")
    @PreAuthorize("@ss.hasPermission('member:follow:update')")
    public CommonResult<Boolean> updateFollow(@Valid @RequestBody FollowSaveReqVO updateReqVO) {
        followService.updateFollow(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户关注表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:follow:delete')")
    public CommonResult<Boolean> deleteFollow(@RequestParam("id") Long id) {
        followService.deleteFollow(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户关注表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:follow:query')")
    public CommonResult<FollowRespVO> getFollow(@RequestParam("id") Long id) {
        FollowDO follow = followService.getFollow(id);
        return success(BeanUtils.toBean(follow, FollowRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户关注表分页")
    @PreAuthorize("@ss.hasPermission('member:follow:query')")
    public CommonResult<PageResult<FollowRespVO>> getFollowPage(@Valid FollowPageReqVO pageReqVO) {
        PageResult<FollowDO> pageResult = followService.getFollowPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FollowRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户关注表 Excel")
    @PreAuthorize("@ss.hasPermission('member:follow:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFollowExcel(@Valid FollowPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FollowDO> list = followService.getFollowPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户关注表.xls", "数据", FollowRespVO.class,
                        BeanUtils.toBean(list, FollowRespVO.class));
    }

}