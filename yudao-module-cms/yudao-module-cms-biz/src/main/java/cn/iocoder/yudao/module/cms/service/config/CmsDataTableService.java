package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataCreateListReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTablePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTableSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataUpdateReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 数据表管理 Service 接口
 *
 * @author Lilia
 */
public interface CmsDataTableService {

    /**
     * 创建数据表管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDataTable(@Valid CmsDataUpdateReqVO createReqVO);

    /**
     * 更新数据表管理
     *
     * @param updateReqVO 更新信息
     */
    void updateDataTable(@Valid CmsDataUpdateReqVO updateReqVO);

    /**
     * 删除数据表管理
     *
     * @param id 编号
     */
    void deleteDataTable(Long id);

    /**
     * 获得数据表管理
     *
     * @param id 编号
     * @return 数据表管理
     */
    CmsDataTableDO getDataTable(Long id);

    /**
     * 获得数据表管理分页
     *
     * @param pageReqVO 分页查询
     * @return 数据表管理分页
     */
    PageResult<CmsDataTableDO> getDataTablePage(CmsDataTablePageReqVO pageReqVO);

    /**
     * 获得指定表的字段定义数组
     *
     * @param id 表编号
     * @return 字段定义数组
     */
    List<CmsDataColumnDO> getCodegenColumnListByTableId(Long id);

    /**
     * 基于数据库的表结构，导入数据表和字段
     *
     * @param reqVO 表信息
     * @return 导入的表定义的编号数组
     */
    List<Long> createDataTableList(CmsDataCreateListReqVO reqVO);

    /**
     * 获得数据表列表
     *
     * @param pageReqVO 分页查询
     * @return 数据表列表
     */
    List<CmsDataTableDO> getDataTableList(CmsDataTablePageReqVO pageReqVO);
    List<CmsDataTableDO> getTableList();
}