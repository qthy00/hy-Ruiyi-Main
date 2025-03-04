package cn.iocoder.yudao.module.statistic.service.userContentStat;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 后台用户内容统计数据 Service 接口
 *
 * @author Lilia
 */
public interface CmsUserContentStatService {

    /**
     * 创建后台用户内容统计数据
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCmsUserContentStat(@Valid CmsUserContentStatSaveReqVO createReqVO);

    /**
     * 更新后台用户内容统计数据
     *
     * @param updateReqVO 更新信息
     */
    void updateCmsUserContentStat(@Valid CmsUserContentStatSaveReqVO updateReqVO);

    /**
     * 删除后台用户内容统计数据
     *
     * @param id 编号
     */
    void deleteCmsUserContentStat(Long id);

    /**
     * 获得后台用户内容统计数据
     *
     * @param id 编号
     * @return 后台用户内容统计数据
     */
    CmsUserContentStatDO getCmsUserContentStat(Long id);

    /**
     * 获得后台用户内容统计数据分页
     *
     * @param pageReqVO 分页查询
     * @return 后台用户内容统计数据分页
     */
    PageResult<CmsUserContentStatDO> getCmsUserContentStatPage(CmsUserContentStatPageReqVO pageReqVO);

}