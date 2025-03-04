package cn.iocoder.yudao.module.statistic.service.catalogContentStat;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 栏目内容统计数据 Service 接口
 *
 * @author Lilia
 */
public interface CmsCatalogContentStatService {

    /**
     * 创建栏目内容统计数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCmsCatalogContentStat(@Valid CmsCatalogContentStatSaveReqVO createReqVO);

    /**
     * 更新栏目内容统计数据
     *
     * @param updateReqVO 更新信息
     */
    void updateCmsCatalogContentStat(@Valid CmsCatalogContentStatSaveReqVO updateReqVO);

    /**
     * 删除栏目内容统计数据
     *
     * @param id 编号
     */
    void deleteCmsCatalogContentStat(Long id);

    /**
     * 获得栏目内容统计数据
     *
     * @param id 编号
     * @return 栏目内容统计数据
     */
    CmsCatalogContentStatDO getCmsCatalogContentStat(Long id);

    /**
     * 获得栏目内容统计数据分页
     *
     * @param pageReqVO 分页查询
     * @return 栏目内容统计数据分页
     */
    PageResult<CmsCatalogContentStatDO> getCmsCatalogContentStatPage(CmsCatalogContentStatPageReqVO pageReqVO);

}