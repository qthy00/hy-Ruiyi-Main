package cn.iocoder.yudao.module.system.api.logger;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.logger.dto.LoginLogCreateReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.LoginLogDO;
import cn.iocoder.yudao.module.system.service.logger.LoginLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.util.List;

/**
 * 登录日志的 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LoginLogApiImpl implements LoginLogApi {

    @Resource
    private LoginLogService loginLogService;

    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        loginLogService.createLoginLog(reqDTO);
    }

    @Override
    public LoginLogCreateReqDTO selectLastSuccessLogin(Long userId, Integer userType) {
        LoginLogDO loginLogDO = loginLogService.selectLastSuccessLogin(userId, userType);
        return BeanUtils.toBean(loginLogDO, LoginLogCreateReqDTO.class);
    }

    @Override
    public List<LoginLogCreateReqDTO> selectRecentByUserId(Long userId, int days, UserTypeEnum userType) {
        List<LoginLogDO> list = loginLogService.selectRecentByUserId(userId, days, userType);
        return BeanUtils.toBean(list, LoginLogCreateReqDTO.class);
    }

}
