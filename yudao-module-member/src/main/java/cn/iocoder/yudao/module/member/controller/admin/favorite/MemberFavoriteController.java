package cn.iocoder.yudao.module.member.controller.admin.favorite;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoritePageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteRespVO;
import cn.iocoder.yudao.module.member.controller.admin.favorite.vo.FavoriteSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import cn.iocoder.yudao.module.member.service.favorite.FavoriteService;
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

@Tag(name = "管理后台 - 用户收藏表")
@RestController
@RequestMapping("/member/favorite")
@Validated
public class MemberFavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @PostMapping("/create")
    @Operation(summary = "创建用户收藏表")
    @PreAuthorize("@ss.hasPermission('member:favorite:create')")
    public CommonResult<Long> createFavorite(@Valid @RequestBody FavoriteSaveReqVO createReqVO) {
        return success(favoriteService.createFavorite(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户收藏表")
    @PreAuthorize("@ss.hasPermission('member:favorite:update')")
    public CommonResult<Boolean> updateFavorite(@Valid @RequestBody FavoriteSaveReqVO updateReqVO) {
        favoriteService.updateFavorite(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除用户收藏表")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('member:favorite:delete')")
    public CommonResult<Boolean> deleteFavorite(@RequestParam("id") Long id) {
        favoriteService.deleteFavorite(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得用户收藏表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('member:favorite:query')")
    public CommonResult<FavoriteRespVO> getFavorite(@RequestParam("id") Long id) {
        FavoriteDO favorite = favoriteService.getFavorite(id);
        return success(BeanUtils.toBean(favorite, FavoriteRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户收藏表分页")
    @PreAuthorize("@ss.hasPermission('member:favorite:query')")
    public CommonResult<PageResult<FavoriteRespVO>> getFavoritePage(@Valid FavoritePageReqVO pageReqVO) {
        PageResult<FavoriteDO> pageResult = favoriteService.getFavoritePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FavoriteRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户收藏表 Excel")
    @PreAuthorize("@ss.hasPermission('member:favorite:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFavoriteExcel(@Valid FavoritePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FavoriteDO> list = favoriteService.getFavoritePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户收藏表.xls", "数据", FavoriteRespVO.class,
                        BeanUtils.toBean(list, FavoriteRespVO.class));
    }

}