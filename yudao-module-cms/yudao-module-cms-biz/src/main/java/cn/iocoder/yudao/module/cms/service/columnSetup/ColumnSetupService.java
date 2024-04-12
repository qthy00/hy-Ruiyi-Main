package cn.iocoder.yudao.module.cms.service.columnSetup;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup.ColumnSetupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 栏目设置  Service 接口
 *
 * @author 叶福东
 */
public interface ColumnSetupService {

    /**
     * 创建栏目设置 
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createColumnSetup(@Valid ColumnSetupSaveReqVO createReqVO);

    /**
     * 更新栏目设置 
     *
     * @param updateReqVO 更新信息
     */
    void updateColumnSetup(@Valid ColumnSetupSaveReqVO updateReqVO);

    /**
     * 删除栏目设置 
     *
     * @param id 编号
     */
    void deleteColumnSetup(Integer id);

    /**
     * 获得栏目设置 
     *
     * @param id 编号
     * @return 栏目设置 
     */
    ColumnSetupDO getColumnSetup(Integer id);

    /**
     * 获得栏目设置 分页
     *
     * @param pageReqVO 分页查询
     * @return 栏目设置 分页
     */
    PageResult<ColumnSetupDO> getColumnSetupPage(ColumnSetupPageReqVO pageReqVO);

}