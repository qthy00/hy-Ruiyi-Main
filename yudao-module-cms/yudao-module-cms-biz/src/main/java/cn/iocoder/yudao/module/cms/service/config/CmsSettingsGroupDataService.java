package cn.iocoder.yudao.module.cms.service.config;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDataDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 组合数据详情 Service 接口
 *
 * @author Lilia
 */
public interface CmsSettingsGroupDataService {

    /**
     * 创建组合数据详情
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSettingsGroupData(@Valid CmsSettingsGroupDataSaveReqVO createReqVO);

    /**
     * 更新组合数据详情
     *
     * @param updateReqVO 更新信息
     */
    void updateSettingsGroupData(@Valid CmsSettingsGroupDataSaveReqVO updateReqVO);

    /**
     * 删除组合数据详情
     *
     * @param id 编号
     */
    void deleteSettingsGroupData(Long id);

    /**
     * 获得组合数据详情
     *
     * @param id 编号
     * @return 组合数据详情
     */
    CmsSettingsGroupDataDO getSettingsGroupData(Long id);

    /**
     * 获得组合数据详情分页
     *
     * @param pageReqVO 分页查询
     * @return 组合数据详情分页
     */
    PageResult<CmsSettingsGroupDataDO> getSettingsGroupDataPage(CmsSettingsGroupDataPageReqVO pageReqVO);

}