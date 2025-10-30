package cn.iocoder.yudao.module.activation.service.code;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.exception.ErrorCode;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodeOpReqVO;
import cn.iocoder.yudao.module.activation.controller.admin.code.vo.ActivationCodePageReqVO;
import cn.iocoder.yudao.module.activation.controller.app.vo.ActivationCodeActivateReqVO;
import cn.iocoder.yudao.module.activation.dal.dataobject.code.ActivationCodeDO;
import cn.iocoder.yudao.module.activation.dal.mysql.code.ActivationCodeMapper;
import cn.iocoder.yudao.module.activation.enums.ActivationCodeStatusEnum;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.ACTIVATION_CODE_IS_INVALID;
import static cn.iocoder.yudao.module.activation.enums.ErrorCodeConstants.ACTIVATION_CODE_NOT_EXISTS;

/**
 * 激活码主 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class ActivationCodeServiceImpl implements ActivationCodeService {

    @Resource
    private ActivationCodeMapper codeMapper;

    @Resource
    private AdminUserService adminUserService;

    @Resource
    private MemberUserService memberUserService;

    @Resource
    private CmsContentService cmsContentService;

    @Resource
    private MemberToolAccessService memberToolAccessService;


    @Override
    public void updateCode(ActivationCodeOpReqVO updateReqVO) {
        // 更新
        ActivationCodeStatusEnum statusEnum = updateReqVO.getIsFrozen() ? ActivationCodeStatusEnum.FROZEN : ActivationCodeStatusEnum.ISSUED;
        codeMapper.updateStatus(updateReqVO.getIds(), statusEnum.getCode());
    }

    @Override
    public void deleteCodeListByIds(List<Long> ids) {
        // 删除
        codeMapper.deleteByIds(ids);
    }


    @Override
    public ActivationCodeDO getCode(Long id) {
        return codeMapper.selectById(id);
    }

    @Override
    public PageResult<ActivationCodeDO> getCodePage(ActivationCodePageReqVO pageReqVO) {
        return codeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ActivationCodeDO> getCodeListByActivatedUser(Long userId) {
        return codeMapper.selectList(
                new LambdaQueryWrapperX<ActivationCodeDO>()
                        .eq(ActivationCodeDO::getActivatedBy, userId)
                        .orderByDesc(ActivationCodeDO::getId));
    }


    @Override
    public ActivationCodeDO checkCodeValid(String code) {
        return codeMapper.selectOne(
                ActivationCodeDO::getCode, code,
                ActivationCodeDO::getStatus, ActivationCodeStatusEnum.ISSUED
        );
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activate(ActivationCodeActivateReqVO reqVO) {
        String code = reqVO.getCode();
        Long userId = reqVO.getUserId();
        // 1. 用户状态校验
        MemberUserDO user = memberUserService.getUser(userId);
        if (user == null || CommonStatusEnum.isDisable(user.getStatus())) {
            throw exception(new ErrorCode(1_040_400_404, "当前用户状态异常，无法激活"));
        }
        // 2. 查询激活码信息（带锁，防止并发激活）
        ActivationCodeDO codeEntity = codeMapper.selectOne(
                new LambdaQueryWrapperX<ActivationCodeDO>()
                        .eq(ActivationCodeDO::getCode, code)
                        .last("for update") // 悲观锁，避免同一激活码被同时激活
        );
        if (codeEntity == null) {
            throw exception(ACTIVATION_CODE_NOT_EXISTS);
        }
        // 3. 激活码状态校验
        if (!ActivationCodeStatusEnum.ISSUED.equals(codeEntity.getStatus())) {
            String msg = switch (codeEntity.getStatus().getCode()) {
                case 2 -> "该激活码已被使用";
                case 3 -> "该激活码已过期";
                case 4 -> "该激活码已作废";
                default -> "激活码状态异常，无法使用";
            };
            throw exception(new ErrorCode(1_040_400_404, msg));
        }
        // 4. 激活码有效期校验（未激活时的过期时间）
        if (codeEntity.getExpireTime().isBefore(LocalDateTime.now())) {
            throw exception(new ErrorCode(1_040_400_404, "该激活码已过期"));
        }

        // 5. 关联商户状态校验
        AdminUserDO merchant = adminUserService.getUser(codeEntity.getMerchantId());
        if (merchant == null || CommonStatusEnum.isDisable(merchant.getStatus())) {
            throw exception(new ErrorCode(1_040_400_404, "激活码关联的商户状态异常，无法激活"));
        }

        // 6. 商品状态校验（确保商品可激活）
        Boolean valid = handleGoodsValid(reqVO.getDataId(), codeEntity.getPurpose(), userId);
        if(!valid) {
            throw exception(new ErrorCode(1_040_400_404, "您已拥有该产品使用权限，无需激活"));
        }
        // 7. 校验通过：更新激活码状态为“已激活”
        codeEntity.setStatus(ActivationCodeStatusEnum.ACTIVATED);
        codeEntity.setActivatedBy(userId);
        codeEntity.setActivatedTime(LocalDateTime.now());
        codeEntity.setActivatedDataId(reqVO.getDataId());
        codeMapper.updateById(codeEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidCode(List<Long> ids) {
        for (Long codeId : ids) {
            // 1. 查询激活码信息（带锁，防止并发操作）
            ActivationCodeDO code = codeMapper.selectById(codeId);
            if (code == null) {
                throw exception(ACTIVATION_CODE_NOT_EXISTS);
            }
            // 2. 校验是否已作废（避免重复操作）
            if (code.getStatus() == ActivationCodeStatusEnum.INVALID) {
                throw exception(ACTIVATION_CODE_IS_INVALID);
            }
            // 3. 若激活码已被用户激活，同步失效关联的工具权限
            Boolean success = true;
            if (code.getStatus() == ActivationCodeStatusEnum.ACTIVATED) { // 作废前已激活
                success = invalidRelatedPermission(code.getActivatedDataId(), code.getPurpose(), code.getActivatedBy());
            }
            // 4. 更新激活码状态为“已作废”
            if(success) {
                code.setStatus(ActivationCodeStatusEnum.INVALID);
                codeMapper.updateById(code);
            }
        }

    }

    /**
     * 失效激活码关联的用户权限
     * @param dataId 激活码ID
     * @param purpose 激活码类型
     * @param activationCodeId 激活该码的用户ID
     */
    private Boolean invalidRelatedPermission(Long dataId, String purpose, Long activationCodeId) {
        switch (purpose) {
            case "tools":
                return memberToolAccessService.invalidToolAccessByActivation(dataId, activationCodeId, ServletUtils.getCurrentSite());
            case "download", "coupon", "point":
            default:
                break;
        }

        return false;
    }

    private Boolean handleGoodsValid(Long dataId, String purpose, Long userId) {
        switch (purpose) {
            case "tools":
                CmsContentDO content = cmsContentService.getContent(dataId);
                if(content == null || ContentStatus.OFFLINE.equals(content.getStatus())){
                    throw exception(new ErrorCode(1_040_400_404, "激活码关联的产品未上线或已下架"));
                }
                // 9. 为用户创建工具权限记录
                return memberToolAccessService.updateToolAccessByActivation(dataId, userId, ServletUtils.getCurrentSite());
            case "download", "coupon", "point":
            default:
                break;
        }

        return false;
    }


}