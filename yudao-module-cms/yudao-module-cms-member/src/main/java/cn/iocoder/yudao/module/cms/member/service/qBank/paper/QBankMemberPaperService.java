package cn.iocoder.yudao.module.cms.member.service.qBank.paper;

import cn.iocoder.yudao.module.cms.member.controller.app.qBank.paper.vo.*;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/17 15:46
 **/
public interface QBankMemberPaperService {


    AppPaperSubmitRespVO submitExamPaper(AppSubmitPaperReqVO reqVO);

    AppPaperReportRespVO generatePaperReport(AppGenerateReportReqVO reqVO);

    List<AppPaperReportDetailRespVO> generatePaperReportDetail(AppGenerateReportReqVO reqVO);
}
