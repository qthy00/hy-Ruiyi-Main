package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsSettingsGroupMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SETTINGS_GROUP_NOT_EXISTS;

/**
 * 组合数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSettingsGroupServiceImpl implements CmsSettingsGroupService {

    @Resource
    private CmsSettingsGroupMapper settingsGroupMapper;

    @Override
    public Long createSettingsGroup(CmsSettingsGroupSaveReqVO createReqVO) {
        // 插入
        CmsSettingsGroupDO settingsGroup = BeanUtils.toBean(createReqVO, CmsSettingsGroupDO.class);
        settingsGroupMapper.insert(settingsGroup);
        // 返回
        return settingsGroup.getId();
    }

    @Override
    public void updateSettingsGroup(CmsSettingsGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateSettingsGroupExists(updateReqVO.getId());
        // 更新
        CmsSettingsGroupDO updateObj = BeanUtils.toBean(updateReqVO, CmsSettingsGroupDO.class);
        settingsGroupMapper.updateById(updateObj);
    }

    @Override
    public void deleteSettingsGroup(Long id) {
        // 校验存在
        validateSettingsGroupExists(id);
        // 删除
        settingsGroupMapper.deleteById(id);
    }

    private void validateSettingsGroupExists(Long id) {
        if (settingsGroupMapper.selectById(id) == null) {
            throw exception(SETTINGS_GROUP_NOT_EXISTS);
        }
    }

    @Override
    public CmsSettingsGroupDO getSettingsGroup(Long id) {
        return settingsGroupMapper.selectById(id);
    }

    @Override
    public PageResult<CmsSettingsGroupDO> getSettingsGroupPage(CmsSettingsGroupPageReqVO pageReqVO) {
        return settingsGroupMapper.selectPage(pageReqVO);
    }

}