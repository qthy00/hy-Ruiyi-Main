package cn.iocoder.yudao.module.statistic.service.record;

import java.util.*;

import cn.iocoder.yudao.module.statistic.controller.app.record.vo.AppAnswerRecordsSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.statistic.controller.admin.record.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户答题记录 Service 接口
 *
 * @author Lilia
 */
public interface CmsAnswerRecordsService {

    /**
     * 创建用户答题记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCmsAnswerRecords(@Valid CmsAnswerRecordsSaveReqVO createReqVO);

    /**
     * 更新用户答题记录
     *
     * @param updateReqVO 更新信息
     */
    void updateCmsAnswerRecords(@Valid CmsAnswerRecordsSaveReqVO updateReqVO);

    /**
     * 删除用户答题记录
     *
     * @param id 编号
     */
    void deleteCmsAnswerRecords(Long id);

    /**
     * 获得用户答题记录
     *
     * @param id 编号
     * @return 用户答题记录
     */
    CmsAnswerRecordsDO getCmsAnswerRecords(Long id);

    /**
     * 获得用户答题记录分页
     *
     * @param pageReqVO 分页查询
     * @return 用户答题记录分页
     */
    PageResult<CmsAnswerRecordsDO> getCmsAnswerRecordsPage(CmsAnswerRecordsPageReqVO pageReqVO);

    /**
     * 创建用户答题记录
     * @param createReqVO 创建信息
     */
    Boolean createExerciseRecords(AppAnswerRecordsSaveReqVO createReqVO);
    /**
     * 更新用户答题记录
     * @param updateReqVO 创建信息
     */
    Boolean updateExerciseRecords(AppAnswerRecordsSaveReqVO updateReqVO);
}