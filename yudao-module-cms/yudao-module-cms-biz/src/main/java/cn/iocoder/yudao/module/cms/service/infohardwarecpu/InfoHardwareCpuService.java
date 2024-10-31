package cn.iocoder.yudao.module.cms.service.infohardwarecpu;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.infohardwarecpu.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infohardwarecpu.InfoHardwareCpuDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * CPU信息 Service 接口
 *
 * @author 叶福东
 */
public interface InfoHardwareCpuService {

    /**
     * 创建CPU信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createInfoHardwareCpu(@Valid InfoHardwareCpuSaveReqVO createReqVO);

    /**
     * 更新CPU信息
     *
     * @param updateReqVO 更新信息
     */
    void updateInfoHardwareCpu(@Valid InfoHardwareCpuSaveReqVO updateReqVO);

    /**
     * 删除CPU信息
     *
     * @param id 编号
     */
    void deleteInfoHardwareCpu(Integer id);

    /**
     * 获得CPU信息
     *
     * @param id 编号
     * @return CPU信息
     */
    InfoHardwareCpuRespVO getInfoHardwareCpu(Integer id);

    /**
     * 获得CPU信息分页
     *
     * @param pageReqVO 分页查询
     * @return CPU信息分页
     */
    PageResult<InfoHardwareCpuDO> getInfoHardwareCpuPage(InfoHardwareCpuPageReqVO pageReqVO);

}