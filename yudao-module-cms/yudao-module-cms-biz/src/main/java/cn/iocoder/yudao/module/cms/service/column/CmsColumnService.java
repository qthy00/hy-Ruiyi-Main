package cn.iocoder.yudao.module.cms.service.column;

import java.util.*;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectRespVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;

/**
 * 栏目管理 Service 接口
 *
 * @author Lilia
 */
public interface CmsColumnService {

    /**
     * 创建栏目管理
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createColumnManager(@Valid CmsColumnSaveReqVO createReqVO);

    /**
     * 更新栏目管理
     *
     * @param updateReqVO 更新信息
     */
    void updateColumnManager(@Valid CmsColumnSaveReqVO updateReqVO);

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
    CmsColumnRespVO getColumnManager(Long id, Long siteId);

    /**
     * 获得栏目管理列表
     *
     * @param listReqVO 查询条件
     * @return 栏目管理列表
     */
    List<CmsColumnDO> getColumnManagerList(CmsColumnListReqVO listReqVO);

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

    List<CmsSubjectRespVO> getSubjects(Long id, Long siteId);

    CmsColumnTagRespVO getColumnTagList(Long id, Long siteId);
    /**
     * 获得开启状态的分类列表
     *
     * @return 分类列表
     */
    List<CmsColumnDO> getEnableCategoryList();

    CmsColumnSubjectTreeVO getSubjectInfo(Long id);
}