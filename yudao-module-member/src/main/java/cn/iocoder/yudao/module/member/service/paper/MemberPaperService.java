package cn.iocoder.yudao.module.member.service.paper;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.paper.MemberPaperDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 存储用户的交卷情况 Service 接口
 *
 * @author Lilia
 */
public interface MemberPaperService {

    /**
     * 创建存储用户的交卷情况
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPaper(@Valid MemberPaperSaveReqVO createReqVO);

    /**
     * 更新存储用户的交卷情况
     *
     * @param updateReqVO 更新信息
     */
    void updatePaper(@Valid MemberPaperSaveReqVO updateReqVO);

    /**
     * 删除存储用户的交卷情况
     *
     * @param id 编号
     */
    void deletePaper(Long id);

    /**
    * 批量删除存储用户的交卷情况
    *
    * @param ids 编号
    */
    void deletePaperListByIds(List<Long> ids);

    /**
     * 获得存储用户的交卷情况
     *
     * @param id 编号
     * @return 存储用户的交卷情况
     */
    MemberPaperDO getPaper(Long id);

    /**
     * 获得存储用户的交卷情况分页
     *
     * @param pageReqVO 分页查询
     * @return 存储用户的交卷情况分页
     */
    PageResult<MemberPaperDO> getPaperPage(MemberPaperPageReqVO pageReqVO);

}