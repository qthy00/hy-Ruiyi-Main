package cn.iocoder.yudao.module.member.service.settings;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.member.controller.admin.settings.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.member.dal.mysql.settings.MemberSettingsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.*;

/**
 * 会员设置配置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberSettingsServiceImpl implements MemberSettingsService {

    @Resource
    private MemberSettingsMapper settingsMapper;

    @Override
    public Long createSettings(MemberSettingsSaveReqVO createReqVO) {
        // 插入
        MemberSettingsDO settings = BeanUtils.toBean(createReqVO, MemberSettingsDO.class);
        settingsMapper.insert(settings);
        // 返回
        return settings.getId();
    }

    @Override
    public void updateSettings(MemberSettingsSaveReqVO updateReqVO) {
        MemberSettingsDO settingsDO = getSettingsByUserId(updateReqVO.getUserId(), updateReqVO.getSiteId());
        // 更新
        MemberSettingsDO updateObj = BeanUtils.toBean(updateReqVO, MemberSettingsDO.class);
        updateObj.setId(settingsDO.getId());
        settingsMapper.updateById(updateObj);
    }

    @Override
    public void deleteSettings(Long id) {
        // 校验存在
        validateSettingsExists(id);
        // 删除
        settingsMapper.deleteById(id);
    }

    private void validateSettingsExists(Long id) {
        if (settingsMapper.selectById(id) == null) {
            throw exception(MEMBER_SETTINGS_NOT_EXISTS);
        }
    }

    @Override
    public MemberSettingsDO getSettings(Long id) {
        return settingsMapper.selectById(id);
    }

    @Override
    public MemberSettingsDO getSettingsByUserId(Long userId, Long siteId) {
        MemberSettingsDO settings = settingsMapper.selectOne(
                new LambdaQueryWrapperX<MemberSettingsDO>()
                .eq(MemberSettingsDO::getUserId, userId)
                .eqIfPresent(MemberSettingsDO::getSiteId, siteId)
        );
        if(settings == null){
            settings = new MemberSettingsDO();
            settings.setId(IdUtils.getSnowflakeId());
            settings.setSiteId(siteId);
            settings.setUserId(userId);
            settings.setCreator(userId.toString());
            settings.setUpdater(userId.toString());
            settingsMapper.insert(settings);
        }
        return settings;
    }

    @Override
    public PageResult<MemberSettingsDO> getSettingsPage(MemberSettingsPageReqVO pageReqVO) {
        return settingsMapper.selectPage(pageReqVO);
    }

}