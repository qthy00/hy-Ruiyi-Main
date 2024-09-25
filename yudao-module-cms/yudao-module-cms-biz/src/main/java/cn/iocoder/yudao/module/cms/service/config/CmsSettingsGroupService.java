package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 组合数据 Service 接口
 *
 * @author Lilia
 */
public interface CmsSettingsGroupService {

    /**
     * 创建组合数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSettingsGroup(@Valid CmsSettingsGroupSaveReqVO createReqVO);

    /**
     * 更新组合数据
     *
     * @param updateReqVO 更新信息
     */
    void updateSettingsGroup(@Valid CmsSettingsGroupSaveReqVO updateReqVO);

    /**
     * 删除组合数据
     *
     * @param id 编号
     */
    void deleteSettingsGroup(Long id);

    /**
     * 获得组合数据
     *
     * @param id 编号
     * @return 组合数据
     */
    CmsSettingsGroupRespVO getSettingsGroup(Long id);

    /**
     * 获得组合数据分页
     *
     * @param pageReqVO 分页查询
     * @return 组合数据分页
     */
    PageResult<CmsSettingsGroupDO> getSettingsGroupPage(CmsSettingsGroupPageReqVO pageReqVO);

    List<CmsSettingsGroupHeaderVO> getSettingsGroupHeader(Long id);
}