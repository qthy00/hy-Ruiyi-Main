package cn.iocoder.yudao.module.statistic.service.statistic;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.statistic.CmsExamStatisticDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户答题统计 Service 接口
 *
 * @author 叶福东
 */
public interface CmsExamStatisticService {

    /**
     * 创建用户答题统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCmsExamStatistic(@Valid CmsExamStatisticSaveReqVO createReqVO);

    /**
     * 更新用户答题统计
     *
     * @param updateReqVO 更新信息
     */
    void updateCmsExamStatistic(@Valid CmsExamStatisticSaveReqVO updateReqVO);

    /**
     * 删除用户答题统计
     *
     * @param id 编号
     */
    void deleteCmsExamStatistic(Long id);

    /**
     * 获得用户答题统计
     *
     * @param id 编号
     * @return 用户答题统计
     */
    CmsExamStatisticDO getCmsExamStatistic(Long id);

    /**
     * 获得用户答题统计分页
     *
     * @param pageReqVO 分页查询
     * @return 用户答题统计分页
     */
    PageResult<CmsExamStatisticDO> getCmsExamStatisticPage(CmsExamStatisticPageReqVO pageReqVO);

}