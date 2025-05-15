package cn.iocoder.yudao.module.member.service.settings;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.settings.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.settings.MemberSettingsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 会员设置配置 Service 接口
 *
 * @author Lilia
 */
public interface MemberSettingsService {

    /**
     * 创建会员设置配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSettings(@Valid MemberSettingsSaveReqVO createReqVO);

    /**
     * 更新会员设置配置
     *
     * @param updateReqVO 更新信息
     */
    void updateSettings(@Valid MemberSettingsSaveReqVO updateReqVO);

    /**
     * 删除会员设置配置
     *
     * @param id 编号
     */
    void deleteSettings(Long id);

    /**
     * 获得会员设置配置
     *
     * @param id 编号
     * @return 会员设置配置
     */
    MemberSettingsDO getSettings(Long id);
    MemberSettingsDO getSettingsByUserId(Long userId);
    /**
     * 获得会员设置配置分页
     *
     * @param pageReqVO 分页查询
     * @return 会员设置配置分页
     */
    PageResult<MemberSettingsDO> getSettingsPage(MemberSettingsPageReqVO pageReqVO);


}