package cn.iocoder.yudao.module.cms.service.config;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDataDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsSettingsGroupDataMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 组合数据详情 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSettingsGroupDataServiceImpl implements CmsSettingsGroupDataService {

    @Resource
    private CmsSettingsGroupDataMapper settingsGroupDataMapper;

    @Override
    public Long createSettingsGroupData(CmsSettingsGroupDataSaveReqVO createReqVO) {
        // 插入
        CmsSettingsGroupDataDO settingsGroupData = BeanUtils.toBean(createReqVO, CmsSettingsGroupDataDO.class);
        settingsGroupDataMapper.insert(settingsGroupData);
        // 返回
        return settingsGroupData.getId();
    }

    @Override
    public void updateSettingsGroupData(CmsSettingsGroupDataSaveReqVO updateReqVO) {
        // 校验存在
        validateSettingsGroupDataExists(updateReqVO.getId());
        // 更新
        CmsSettingsGroupDataDO updateObj = BeanUtils.toBean(updateReqVO, CmsSettingsGroupDataDO.class);
        settingsGroupDataMapper.updateById(updateObj);
    }

    @Override
    public void deleteSettingsGroupData(Long id) {
        // 校验存在
        validateSettingsGroupDataExists(id);
        // 删除
        settingsGroupDataMapper.deleteById(id);
    }

    private void validateSettingsGroupDataExists(Long id) {
        if (settingsGroupDataMapper.selectById(id) == null) {
            throw exception(SETTINGS_GROUP_DATA_NOT_EXISTS);
        }
    }

    @Override
    public CmsSettingsGroupDataDO getSettingsGroupData(Long id) {
        return settingsGroupDataMapper.selectById(id);
    }

    @Override
    public PageResult<CmsSettingsGroupDataDO> getSettingsGroupDataPage(CmsSettingsGroupDataPageReqVO pageReqVO) {
        return settingsGroupDataMapper.selectPage(pageReqVO);
    }

}