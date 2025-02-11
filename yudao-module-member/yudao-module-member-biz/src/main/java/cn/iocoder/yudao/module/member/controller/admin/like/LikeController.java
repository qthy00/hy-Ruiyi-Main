package cn.iocoder.yudao.module.member.controller.admin.like;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeRespVO;
import cn.iocoder.yudao.module.member.controller.admin.like.vo.LikeSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import cn.iocoder.yudao.module.member.service.like.LikeService;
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
 * @date 2024-12-19 0:51
 **/
@Tag(name = "管理后台 - 用户点赞表")
@RestController
@RequestMapping("/member/like")
@Validated
public class LikeController {

    @Resource
    private LikeService likeService;

    @PostMapping("/create")
    @Operation(summary = "创建用户点赞表")
    @PreAuthorize("@ss.hasPermission('member:like:create')")
    public CommonResult<Long> createLike(@Valid @RequestBody LikeSaveReqVO createReqVO) {
        return success(likeService.createLike(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户点赞表")
    @PreAuthorize("@ss.hasPermission('member:like:update')")
    public CommonResult<Boolean> updateLike(@Valid @RequestBody LikeSaveReqVO updateReqVO) {
        likeService.updateLike(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户点赞表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:like:delete')")
    public CommonResult<Boolean> deleteLike(@RequestParam("id") Long id) {
        likeService.deleteLike(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户点赞表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:like:query')")
    public CommonResult<LikeRespVO> getLike(@RequestParam("id") Long id) {
        LikeDO like = likeService.getLike(id);
        return success(BeanUtils.toBean(like, LikeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户点赞表分页")
    @PreAuthorize("@ss.hasPermission('member:like:query')")
    public CommonResult<PageResult<LikeRespVO>> getLikePage(@Valid LikePageReqVO pageReqVO) {
        PageResult<LikeDO> pageResult = likeService.getLikePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, LikeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户点赞表 Excel")
    @PreAuthorize("@ss.hasPermission('member:like:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportLikeExcel(@Valid LikePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<LikeDO> list = likeService.getLikePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户点赞表.xls", "数据", LikeRespVO.class,
                        BeanUtils.toBean(list, LikeRespVO.class));
    }

}