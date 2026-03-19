package cn.iocoder.yudao.module.cms.service.paper;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 试卷 Service 接口
 *
 * @author Lilia
 */
public interface CmsExamPaperService {

    /**
     * 创建试卷
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createExamPaper(@Valid CmsExamPaperSaveReqVO createReqVO);

    /**
     * 更新试卷
     *
     * @param updateReqVO 更新信息
     */
    void updateExamPaper(@Valid CmsExamPaperSaveReqVO updateReqVO);

    /**
     * 删除试卷
     *
     * @param id 编号
     */
    void deleteExamPaper(Long id);

    /**
    * 批量删除试卷
    *
    * @param ids 编号
    */
    void deleteExamPaperListByIds(List<Long> ids);

    /**
     * 获得试卷
     *
     * @param id 编号
     * @return 试卷
     */
    CmsExamPaperDO getExamPaper(Long id);

    /**
     * 获得试卷分页
     *
     * @param pageReqVO 分页查询
     * @return 试卷分页
     */
    PageResult<CmsExamPaperDO> getExamPaperPage(CmsExamPaperPageReqVO pageReqVO);

}