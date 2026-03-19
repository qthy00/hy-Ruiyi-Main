package cn.iocoder.yudao.module.activation.service.log;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.activation.controller.admin.log.vo.*;
import cn.iocoder.yudao.module.activation.dal.dataobject.log.ActivationLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 激活码操作日志 Service 接口
 *
 * @author Lilia
 */
public interface ActivationLogService {

    /**
     * 创建激活码操作日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLog(@Valid ActivationLogSaveReqVO createReqVO);

    /**
     * 更新激活码操作日志
     *
     * @param updateReqVO 更新信息
     */
    void updateLog(@Valid ActivationLogSaveReqVO updateReqVO);

    /**
     * 删除激活码操作日志
     *
     * @param id 编号
     */
    void deleteLog(Long id);

    /**
    * 批量删除激活码操作日志
    *
    * @param ids 编号
    */
    void deleteLogListByIds(List<Long> ids);

    /**
     * 获得激活码操作日志
     *
     * @param id 编号
     * @return 激活码操作日志
     */
    ActivationLogDO getLog(Long id);

    /**
     * 获得激活码操作日志分页
     *
     * @param pageReqVO 分页查询
     * @return 激活码操作日志分页
     */
    PageResult<ActivationLogDO> getLogPage(ActivationLogPageReqVO pageReqVO);

}