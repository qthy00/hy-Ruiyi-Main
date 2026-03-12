package cn.iocoder.yudao.module.cms.controller.app.category;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsCateSpuReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnListReqVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsCatalogListReqVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnRespVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsColumnTreeRespVO;
import cn.iocoder.yudao.module.cms.controller.app.category.vo.AppCmsSpuRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.member.api.level.MemberLevelApi;
import cn.iocoder.yudao.module.member.api.level.dto.MemberLevelRespDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.product.api.spu.dto.ProductSpuPageRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * @author Lilia
 * @Description Cms栏目分类
 * @date 2024-06-15 19:19
 **/
@Tag(name = "用户 APP - Cms栏目分类")
@RestController
@RequestMapping("/cms/category")
@Validated
public class AppCmsColumnController {

    @Resource
    private CmsColumnService cmsColumnService;

    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MemberLevelApi memberLevelApi;

    @GetMapping("/list")
    @Operation(summary = "获得Cms栏目列表")
    @PermitAll
    public CommonResult<List<AppCmsColumnRespVO>> getCmsCategoryList(@Valid CmsColumnListReqVO listReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        listReqVO.setSiteId(siteId);
        listReqVO.setVisibleFlag(true);
        List<CmsColumnDO> list = cmsColumnService.getColumnManagerList(listReqVO);
        return success(BeanUtils.toBean(list, AppCmsColumnRespVO.class));
    }

    @GetMapping("/custom_list")
    @Operation(summary = "获得Cms栏目列表")
    @PermitAll
    public CommonResult<List<AppCmsColumnRespVO>> getCmsCatalogList(@Valid AppCmsCatalogListReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        List<CmsColumnDO> list = cmsColumnService.getCmsCatalogListByApp(reqVO);
        return success(BeanUtils.toBean(list, AppCmsColumnRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得Cms栏目列表树")
    @PermitAll
    public CommonResult<List<AppCmsColumnTreeRespVO>> getCmsCatalogTree(@Valid AppCmsCatalogListReqVO reqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        reqVO.setSiteId(siteId);
        List<AppCmsColumnTreeRespVO> list = cmsColumnService.getCmsCatalogTreeByApp(reqVO);
        return success(list);
    }


    @GetMapping("/get")
    @Operation(summary = "查询栏目详情数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PermitAll
    public CommonResult<AppCmsColumnRespVO> getColumnManager(@RequestParam("id") Long id) {
        CmsColumnDO catalog = cmsColumnService.getCatalog(id);
        AppCmsColumnRespVO respVO = BeanUtils.toBean(catalog, AppCmsColumnRespVO.class);
        return success(respVO);
    }



    @GetMapping("/spu-page")
    @Operation(summary = "获得栏目下商品 SPU 分页")
    public CommonResult<PageResult<AppCmsSpuRespVO>> getSpuPage(@Valid CmsCateSpuReqVO pageReqVO) {
        PageResult<ProductSpuPageRespVO> pageResult = cmsColumnService.getSpuPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 拼接返回
        pageResult.getList().forEach(spu -> spu.setSalesCount(spu.getSalesCount() + spu.getVirtualSalesCount()));
        PageResult<AppCmsSpuRespVO> voPageResult = BeanUtils.toBean(pageResult, AppCmsSpuRespVO.class);
        // 处理 vip 价格
        MemberLevelRespDTO memberLevel = getMemberLevel();
        voPageResult.getList().forEach(vo -> vo.setVipPrice(calculateVipPrice(vo.getPrice(), memberLevel)));
        return success(voPageResult);
    }

    private MemberLevelRespDTO getMemberLevel() {
        Long userId = getLoginUserId();
        if (userId == null) {
            return null;
        }
        MemberUserRespDTO user = memberUserApi.getUser(userId);
        if (user.getLevelId() == null || user.getLevelId() <= 0) {
            return null;
        }
        return memberLevelApi.getMemberLevel(user.getLevelId());
    }

    /**
     * 计算会员 VIP 优惠价格
     *
     * @param price 原价
     * @param memberLevel 会员等级
     * @return 优惠价格
     */
    public Integer calculateVipPrice(Integer price, MemberLevelRespDTO memberLevel) {
        if (memberLevel == null || memberLevel.getDiscountPercent() == null) {
            return 0;
        }
        Integer newPrice = price * memberLevel.getDiscountPercent() / 100;
        return price - newPrice;
    }
}
