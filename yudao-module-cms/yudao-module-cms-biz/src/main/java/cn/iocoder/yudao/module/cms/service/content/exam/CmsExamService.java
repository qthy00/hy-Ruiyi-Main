package cn.iocoder.yudao.module.cms.service.content.exam;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.app.exam.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;

import java.util.List;

/**
 * 软件类资讯表 - 正常信息 Service 接口
 *
 * @author 叶福东
 */
public interface CmsExamService {

    AppExamPaperRespVO generateExamPaper(AppGenerateExamReqVO reqVO);

    AppPaperSubmitRespVO submitExamPaper(AppSubmitPaperReqVO reqVO);

    AppPaperReportRespVO generatePaperReport(AppGenerateReportReqVO reqVO);







    // ===============================================================================

    /**
     * 删除信息
     *
     * @param deleteReqVO 删除信息的ids和tableName
     */
    void deleteContent(CmsExamDeleteReqVO deleteReqVO);


    List<CmsClassificationsRespVO> getClassifications(Long id, String tableName, Long siteId);

    /**
     * 获取题目
     *
     * @param offset 偏移量
     * @param pageSize 每页大小
     * @return 获取题目
     */
    List<CmsExamDO> selectQuestionsByPage(int offset, int pageSize);

    void updateFingerprints(List<CmsExamDO> documents);

    void updateFingerprint(Long id, Long fingerprint);



}