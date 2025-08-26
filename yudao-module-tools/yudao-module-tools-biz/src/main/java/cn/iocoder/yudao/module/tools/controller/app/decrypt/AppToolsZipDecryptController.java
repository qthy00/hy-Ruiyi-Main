package cn.iocoder.yudao.module.tools.controller.app.decrypt;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.number.NumberUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsArchivePasswordRespVO;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipDecryptPasswordRespVO;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipDecryptSaveReqVO;
import cn.iocoder.yudao.module.tools.controller.app.decrypt.vo.ToolsZipMarkPasswordReqVO;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptPasswordDO;
import cn.iocoder.yudao.module.tools.service.decrypt.ToolsZipDecryptPasswordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - zip压缩包 - md5记录")
@RestController
@RequestMapping("/tools/zip-decrypt")
@Validated
public class AppToolsZipDecryptController {

    @Resource
    private ToolsZipDecryptPasswordService zipPasswordService;

    @Resource
    private MemberToolAccessService toolAccessService;

    @Resource
    private MemberUserApi memberUserApi;

    @PostMapping("/submit")
    @Operation(summary = "提交zip压缩包密码记录")
    public CommonResult<Boolean> submitZipDecrypt(@Valid @RequestBody ToolsZipDecryptSaveReqVO createReqVO) {
        zipPasswordService.submitZipDecrypt(createReqVO);
        return success(true);
    }


    @GetMapping("/list/{md5}")
    @Operation(summary = "查询zip压缩包的密码")
    @Parameter(name = "toolId", description = "工具ID", required = true)
    public CommonResult<ToolsArchivePasswordRespVO> getZipDecryptList(@PathVariable String md5,
                                                                      @RequestParam("toolId") Long toolId) {
        // 1. 查询用户权限
        Long userId = getLoginUserId();
        Long siteId = ServletUtils.getCurrentSite();
        MemberToolAccessRespVO toolAccess = toolAccessService.getToolAccess(toolId, userId, siteId);
        // 无权限时直接返回
        if(!toolAccess.isHasAccess()){
            return success(new ToolsArchivePasswordRespVO().setHasAccess(false));
        }
        // 2. 获取密码列表
        List<ToolsZipDecryptPasswordDO> passwordList = zipPasswordService.getPasswordsByMd5(md5);
        List<ToolsZipDecryptPasswordRespVO> resultVos = new ArrayList<>(passwordList.size());

        // 3. 提取并转换创建者ID
        Set<Long> creatorIds = passwordList.stream()
                .map(ToolsZipDecryptPasswordDO::getCreator)
                .filter(StrUtils::isNotEmpty)
                .map(NumberUtils::parseLong)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        // 4. 批量获取用户信息
        Map<Long, MemberUserRespDTO> userMap = creatorIds.isEmpty()
                ? Collections.emptyMap()
                : memberUserApi.getUserMap(creatorIds);

        // 5. 转换并组装结果
        for (ToolsZipDecryptPasswordDO password : passwordList) {
            resultVos.add(convertToVO(password, userMap));
        }

        return success(new ToolsArchivePasswordRespVO()
                .setHasAccess(true)
                .setPasswords(resultVos));
    }

    /**
     * 将DO对象转换为VO对象并填充用户信息
     */
    private ToolsZipDecryptPasswordRespVO convertToVO(ToolsZipDecryptPasswordDO password,
                                                      Map<Long, MemberUserRespDTO> userMap) {
        ToolsZipDecryptPasswordRespVO vo = BeanUtils.toBean(password, ToolsZipDecryptPasswordRespVO.class);

        // 解析创建者ID并获取用户名
        Long creatorId = NumberUtils.parseLong(password.getCreator());
        String authorName = "匿名";

        if (creatorId != null) {
            MemberUserRespDTO member = userMap.get(creatorId);
            if (member != null && StrUtils.isNotEmpty(member.getNickname())) {
                authorName = member.getNickname();
            }
        }
        vo.setSubmitBy(authorName);
        return vo;
    }

    @GetMapping("/query/{md5}")
    @Operation(summary = "查询zip压缩包的密码")
    public CommonResult<Boolean> queryZipDecrypt(@PathVariable String md5) {
        List<ToolsZipDecryptPasswordDO> list = zipPasswordService.getPasswordsByMd5(md5);
        return success(!list.isEmpty());
    }


    @PostMapping("/mark")
    @Operation(summary = "标记密码是否有效")
    public CommonResult<Boolean> markZipDecryptPassword(@Valid @RequestBody ToolsZipMarkPasswordReqVO reqVO) {
        zipPasswordService.markPassword(reqVO);
        return success(true);
    }

}