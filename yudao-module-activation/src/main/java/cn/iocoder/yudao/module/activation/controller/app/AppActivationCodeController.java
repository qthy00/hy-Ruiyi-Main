package cn.iocoder.yudao.module.activation.controller.app;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.activation.controller.app.vo.ActivationCodeActivateReqVO;
import cn.iocoder.yudao.module.activation.controller.app.vo.AppActivationCodeRespVO;
import cn.iocoder.yudao.module.activation.controller.app.vo.AppActivationGoodsRespVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import cn.iocoder.yudao.module.activation.service.code.ActivationCodeService;
import cn.iocoder.yudao.module.activation.service.rule.ActivationRuleService;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户APP - 激活码管理")
@RestController
@RequestMapping("/activation/code")
@Validated
public class AppActivationCodeController {

    @Resource
    private ActivationCodeService codeService;

    @Resource
    private CmsToolsService toolsService;

    @Resource
    private ActivationRuleService ruleService;

    @GetMapping("/check")
    @Operation(summary = "校验激活码")
    @Parameter(name = "code", description = "激活码")
    public CommonResult<List<AppActivationGoodsRespVO>> checkCodeValid(@RequestParam("code") @NotEmpty String code) {
        // 1. 校验激活码是否有效
        ActivationCodeDO codeDO = codeService.checkCodeValid( code);
        if(codeDO == null){
            return success(null);
        }
        List<AppActivationGoodsRespVO> respVOS = handleDataInfos(codeDO.getDataIds(), codeDO.getPurpose());
        if(CollUtil.isEmpty(respVOS)){
            return success(null);
        }
        return success(respVOS);
    }

    @PostMapping("/activate")
    @Operation(summary = "激活码激活使用")
    public CommonResult<Boolean> activateCode(@Valid @RequestBody ActivationCodeActivateReqVO reqVO) {
        Long userId = getLoginUserId();
        reqVO.setUserId(userId);
        codeService.activate(reqVO);
        return success(true);
    }


    @GetMapping("/list")
    @Operation(summary = "获得激活码分页")
    public CommonResult<List<AppActivationCodeRespVO>> getActivationRecord() {
        List<ActivationCodeDO> list = codeService.getCodeListByActivatedUser(getLoginUserId());
        if(CollUtil.isEmpty(list)){
            return success(Collections.emptyList());
        }
        Map<Long, AppActivationGoodsRespVO> goodsMap = new HashMap<>();
        Map<String, Set<Long>> purposeMap = list.stream()
                .collect(Collectors.groupingBy(
                        ActivationCodeDO::getPurpose,
                        Collectors.mapping(ActivationCodeDO::getActivatedDataId, Collectors.toSet())));

        purposeMap.forEach((purpose, dataIds) -> {
//            Map<Long, String> map = ruleService.handleDataNames(new ArrayList<>(dataIds), purpose);
            List<AppActivationGoodsRespVO> vos = handleDataInfos(new ArrayList<>(dataIds), purpose);
            Map<Long, AppActivationGoodsRespVO> map = vos.stream()
                    .collect(Collectors.toMap(AppActivationGoodsRespVO::getId, Function.identity()));
            goodsMap.putAll(map);
        });

        List<AppActivationCodeRespVO> listVO = list.stream().map(item -> {
            AppActivationCodeRespVO respVO = BeanUtils.toBean(item, AppActivationCodeRespVO.class);
            respVO.setCodeStatus(ActivationCodeStatusEnum.getName(item.getStatus()));
            respVO.setDataId(item.getActivatedDataId());
            AppActivationGoodsRespVO vo = goodsMap.get(item.getActivatedDataId());
            respVO.setDataName(vo.getName());
            respVO.setDataInfo(vo.getInfo());
            respVO.setDataLogo(vo.getIcon());
            return respVO;
        }).toList();

        return success(listVO);
    }


    public List<AppActivationGoodsRespVO> handleDataInfos(List<Long> dataIds, String purpose) {
        switch (purpose) {
            case "tools":
                List<CmsToolsDO> list = toolsService.getToolsByIds(dataIds);
                return list.stream().map(item -> {
                    AppActivationGoodsRespVO respVO = new AppActivationGoodsRespVO();
                    BeanUtils.copyProperties(item, respVO);
                    respVO.setId(item.getContentId());
                    respVO.setIcon(StrUtils.isNotEmpty(item.getLogo()) ? item.getLogo() : item.getIcon());
                    respVO.setInfo(item.getSeries().toString());
                    return respVO;
                }).toList();
            case "download", "coupon", "point":
            default:
                break;
        }
        return null;
    }
}