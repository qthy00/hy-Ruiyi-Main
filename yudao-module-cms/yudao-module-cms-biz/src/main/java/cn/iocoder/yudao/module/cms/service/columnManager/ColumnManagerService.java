package cn.iocoder.yudao.module.cms.service.columnManager;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 栏目管理 Service 接口
 *
 * @author Lilia
 */
public interface ColumnManagerService {

    /**
     * 创建栏目管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createColumnManager(@Valid ColumnManagerSaveReqVO createReqVO);

    /**
     * 更新栏目管理
     *
     * @param updateReqVO 更新信息
     */
    void updateColumnManager(@Valid ColumnManagerSaveReqVO updateReqVO);

    /**
     * 删除栏目管理
     *
     * @param id 编号
     */
    void deleteColumnManager(Long id);

    /**
     * 获得栏目管理
     *
     * @param id 编号
     * @return 栏目管理
     */
    ColumnManagerRespVO getColumnManager(Long id, Long siteId);

    /**
     * 获得栏目管理列表
     *
     * @param listReqVO 查询条件
     * @return 栏目管理列表
     */
    List<ColumnManagerDO> getColumnManagerList(ColumnManagerListReqVO listReqVO);

    /**
     * 修改状态
     *
     * @param id     栏目编号
     * @param status 状态
     */
    void updateColumnStatus(Long id, Integer status);

    List<Long> extractIdsFromString(String input);

    /**
     * 批量导入栏目
     *
     * @param importColumns 导入栏目列表
     * @param importReqVO     请求
     * @return 导入结果
     */
    CmsColumnImportRespVO importColumnList(List<CmsColumnImportExcelVO> importColumns, CmsColumnImportReqVO importReqVO);

    List<CmsTagRespVO> getTags(Long id, Long siteId);

    CmsColumnTagRespVO getColumnTagList(Long id, Long siteId);
}