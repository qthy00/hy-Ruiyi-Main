package cn.iocoder.yudao.module.member.service.paper;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperAnswerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 用户试卷答题 Service 接口
 *
 * @author Lilia
 */
public interface MemberPaperAnswerService {

    /**
     * 创建用户试卷答题
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPaperAnswer(@Valid MemberPaperAnswerSaveReqVO createReqVO);

    /**
     * 更新用户试卷答题
     *
     * @param updateReqVO 更新信息
     */
    void updatePaperAnswer(@Valid MemberPaperAnswerSaveReqVO updateReqVO);

    /**
     * 删除用户试卷答题
     *
     * @param id 编号
     */
    void deletePaperAnswer(Long id);

    /**
    * 批量删除用户试卷答题
    *
    * @param ids 编号
    */
    void deletePaperAnswerListByIds(List<Long> ids);

    /**
     * 获得用户试卷答题
     *
     * @param id 编号
     * @return 用户试卷答题
     */
    MemberPaperAnswerDO getPaperAnswer(Long id);

    /**
     * 获得用户试卷答题分页
     *
     * @param pageReqVO 分页查询
     * @return 用户试卷答题分页
     */
    PageResult<MemberPaperAnswerDO> getPaperAnswerPage(MemberPaperAnswerPageReqVO pageReqVO);

}