package cn.iocoder.yudao.module.member.service.securityScoreConfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.member.controller.admin.securityScoreConfig.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.securityScoreConfig.SecurityScoreConfigDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.securityScoreConfig.SecurityScoreConfigMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.SECURITY_SCORE_CONFIG_NOT_EXISTS;

/**
 * 账户安全等级分值配置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SecurityScoreConfigServiceImpl implements SecurityScoreConfigService {

    @Resource
    private SecurityScoreConfigMapper securityScoreConfigMapper;

    @Override
    public Long createSecurityScoreConfig(SecurityScoreConfigSaveReqVO createReqVO) {
        // 插入
        SecurityScoreConfigDO securityScoreConfig = BeanUtils.toBean(createReqVO, SecurityScoreConfigDO.class);
        securityScoreConfigMapper.insert(securityScoreConfig);
        // 返回
        return securityScoreConfig.getId();
    }

    @Override
    public void updateSecurityScoreConfig(SecurityScoreConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateSecurityScoreConfigExists(updateReqVO.getId());
        // 更新
        SecurityScoreConfigDO updateObj = BeanUtils.toBean(updateReqVO, SecurityScoreConfigDO.class);
        securityScoreConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteSecurityScoreConfig(Long id) {
        // 校验存在
        validateSecurityScoreConfigExists(id);
        // 删除
        securityScoreConfigMapper.deleteById(id);
    }

    private void validateSecurityScoreConfigExists(Long id) {
        if (securityScoreConfigMapper.selectById(id) == null) {
            throw exception(SECURITY_SCORE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public SecurityScoreConfigDO getSecurityScoreConfig(Long id) {
        return securityScoreConfigMapper.selectById(id);
    }

    @Override
    public PageResult<SecurityScoreConfigDO> getSecurityScoreConfigPage(SecurityScoreConfigPageReqVO pageReqVO) {
        return securityScoreConfigMapper.selectPage(pageReqVO);
    }








}