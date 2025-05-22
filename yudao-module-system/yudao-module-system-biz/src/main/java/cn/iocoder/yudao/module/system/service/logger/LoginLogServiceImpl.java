package cn.iocoder.yudao.module.system.service.logger;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.api.logger.dto.LoginLogCreateReqDTO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.loginlog.LoginLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.LoginLogDO;
import cn.iocoder.yudao.module.system.dal.dataobject.riskEvent.UserRiskEventDO;
import cn.iocoder.yudao.module.system.dal.mysql.logger.LoginLogMapper;
import cn.iocoder.yudao.module.system.enums.logger.LoginResultEnum;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录日志 Service 实现
 */
@Service
@Validated
public class LoginLogServiceImpl implements LoginLogService {

    @Resource
    private LoginLogMapper loginLogMapper;

    @Override
    public PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO) {
        return loginLogMapper.selectPage(pageReqVO);
    }

    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        LoginLogDO loginLog = BeanUtils.toBean(reqDTO, LoginLogDO.class);
        loginLogMapper.insert(loginLog);
    }

    @Override
    public LoginLogDO selectLastSuccessLogin(Long userId, Integer userType) {
        return loginLogMapper.selectOne(
                new LambdaQueryWrapperX<LoginLogDO>()
                        .eq(LoginLogDO::getUserId, userId)
                        .eq(LoginLogDO::getUserType, userType)
                        .eq(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult()) // 登录成功
                        .orderByDesc(LoginLogDO::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    @Override
    public List<LoginLogDO> selectRecentByUserId(Long userId, int days, UserTypeEnum userType) {
        LocalDateTime dateTime = LocalDateTime.now().minusDays(days);

        return loginLogMapper.selectList(
                new LambdaQueryWrapperX<LoginLogDO>()
                        .eq(LoginLogDO::getUserId, userId)
                        .eq(LoginLogDO::getUserType, userType)
                        .ge(LoginLogDO::getCreateTime, dateTime)
                        .orderByDesc(LoginLogDO::getCreateTime)
        );
    }

}
