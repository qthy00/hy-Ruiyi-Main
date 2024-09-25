package cn.iocoder.yudao.module.cms.service.infozone;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.infozone.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infozone.InfoZoneDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 专区管理 Service 接口
 *
 * @author 叶福东
 */
public interface InfoZoneService {

    /**
     * 创建专区管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInfoZone(@Valid InfoZoneSaveReqVO createReqVO);

    /**
     * 更新专区管理
     *
     * @param updateReqVO 更新信息
     */
    void updateInfoZone(@Valid InfoZoneSaveReqVO updateReqVO);

    /**
     * 删除专区管理
     *
     * @param id 编号
     */
    void deleteInfoZone(Long id);

    /**
     * 获得专区管理
     *
     * @param id 编号
     * @return 专区管理
     */
    InfoZoneDO getInfoZone(Long id);

    /**
     * 获得专区管理分页
     *
     * @param pageReqVO 分页查询
     * @return 专区管理分页
     */
    PageResult<InfoZoneDO> getInfoZonePage(InfoZonePageReqVO pageReqVO);

}