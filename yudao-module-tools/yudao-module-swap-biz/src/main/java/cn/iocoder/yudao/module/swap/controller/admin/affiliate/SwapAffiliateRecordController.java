package cn.iocoder.yudao.module.swap.controller.admin.affiliate;

import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record.SwapAffiliateRecordRespVO;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.*;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateRecordDO;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;

@Tag(name = "管理后台 - Swap佣金记录")
@RestController
@RequestMapping("/swap/affiliate-record")
@Validated
public class SwapAffiliateRecordController {

    @Resource
    private SwapAffiliateRecordService affiliateRecordService;

    @Resource
    private MemberUserApi memberUserApi;

    @GetMapping("/get")
    @Operation(summary = "获得佣金记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-record:query')")
    public CommonResult<SwapAffiliateRecordRespVO> getAffiliateRecord(@RequestParam("id") Integer id) {
        SwapAffiliateRecordDO affiliateRecord = affiliateRecordService.getAffiliateRecord(id);
        return success(BeanUtils.toBean(affiliateRecord, SwapAffiliateRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得佣金记录分页")
    @PreAuthorize("@ss.hasPermission('swap:affiliate-record:query')")
    public CommonResult<PageResult<SwapAffiliateRecordRespVO>> getAffiliateRecordPage(@Valid SwapAffiliateRecordPageReqVO pageReqVO) {
        Long siteId = ServletUtils.getCurrentSite();
        pageReqVO.setSiteId(siteId);
        PageResult<SwapAffiliateRecordDO> pageResult = affiliateRecordService.getAffiliateRecordPage(pageReqVO);
        // 查询用户信息
        Set<Long> userIds = convertSet(pageResult.getList(), SwapAffiliateRecordDO::getUserId);
        userIds.addAll(convertList(pageResult.getList(), SwapAffiliateRecordDO::getSourceUserId));
        Map<Long, MemberUserRespDTO> userMap = memberUserApi.getUserMap(userIds);
        // 拼接数据
        PageResult<SwapAffiliateRecordRespVO> result = BeanUtils.toBean(pageResult, SwapAffiliateRecordRespVO.class);
        for (SwapAffiliateRecordRespVO respVO : result.getList()) {
            Optional.ofNullable(userMap.get(respVO.getUserId())).ifPresent(user ->
                    respVO.setUserNickname(user.getNickname()).setUserAvatar(user.getAvatar()));
            Optional.ofNullable(userMap.get(respVO.getSourceUserId())).ifPresent(user ->
                    respVO.setSourceUserNickname(user.getNickname()).setSourceUserAvatar(user.getAvatar()));
        }
        return success(result);
    }


}