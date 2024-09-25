package cn.iocoder.yudao.module.member.service.expconfig;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.expconfig.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.expconfig.ExpConfigDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.expconfig.ExpConfigMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 指定行为，获取奖励配置表 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class ExpConfigServiceImpl implements ExpConfigService {

    @Resource
    private ExpConfigMapper expConfigMapper;

    @Override
    public Long createExpConfig(ExpConfigSaveReqVO createReqVO) {
        // 插入
        ExpConfigDO expConfig = BeanUtils.toBean(createReqVO, ExpConfigDO.class);
        expConfigMapper.insert(expConfig);
        // 返回
        return expConfig.getId();
    }

    @Override
    public void updateExpConfig(ExpConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateExpConfigExists(updateReqVO.getId());
        // 更新
        ExpConfigDO updateObj = BeanUtils.toBean(updateReqVO, ExpConfigDO.class);
        expConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteExpConfig(Long id) {
        // 校验存在
        validateExpConfigExists(id);
        // 删除
        expConfigMapper.deleteById(id);
    }

    private void validateExpConfigExists(Long id) {
        if (expConfigMapper.selectById(id) == null) {
            throw exception(EXP_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public ExpConfigDO getExpConfig(Long id) {
        return expConfigMapper.selectById(id);
    }

    @Override
    public PageResult<ExpConfigDO> getExpConfigPage(ExpConfigPageReqVO pageReqVO) {
        return expConfigMapper.selectPage(pageReqVO);
    }

}