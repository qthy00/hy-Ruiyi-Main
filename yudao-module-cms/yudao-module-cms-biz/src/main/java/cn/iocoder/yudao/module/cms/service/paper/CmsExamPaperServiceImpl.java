package cn.iocoder.yudao.module.cms.service.paper;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.paper.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.paper.CmsExamPaperDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.paper.CmsExamPaperMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 试卷 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsExamPaperServiceImpl implements CmsExamPaperService {

    @Resource
    private CmsExamPaperMapper examPaperMapper;

    @Override
    public Long createExamPaper(CmsExamPaperSaveReqVO createReqVO) {
        // 插入
        CmsExamPaperDO examPaper = BeanUtils.toBean(createReqVO, CmsExamPaperDO.class);
        examPaperMapper.insert(examPaper);

        // 返回
        return examPaper.getId();
    }

    @Override
    public void updateExamPaper(CmsExamPaperSaveReqVO updateReqVO) {
        // 校验存在
        validateExamPaperExists(updateReqVO.getId());
        // 更新
        CmsExamPaperDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamPaperDO.class);
        examPaperMapper.updateById(updateObj);
    }

    @Override
    public void deleteExamPaper(Long id) {
        // 校验存在
        validateExamPaperExists(id);
        // 删除
        examPaperMapper.deleteById(id);
    }

    @Override
        public void deleteExamPaperListByIds(List<Long> ids) {
        // 删除
        examPaperMapper.deleteByIds(ids);
        }


    private void validateExamPaperExists(Long id) {
        if (examPaperMapper.selectById(id) == null) {
            throw exception(EXAM_PAPER_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamPaperDO getExamPaper(Long id) {
        return examPaperMapper.selectById(id);
    }

    @Override
    public PageResult<CmsExamPaperDO> getExamPaperPage(CmsExamPaperPageReqVO pageReqVO) {
        return examPaperMapper.selectPage(pageReqVO);
    }

}