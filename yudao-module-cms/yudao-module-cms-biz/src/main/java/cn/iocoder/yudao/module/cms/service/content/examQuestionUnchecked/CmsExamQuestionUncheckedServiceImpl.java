package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 试题-待确认答案表（采集数据） Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsExamQuestionUncheckedServiceImpl implements CmsExamQuestionUncheckedService {

    @Resource
    private CmsExamQuestionUncheckedMapper examQuestionUncheckedMapper;

    @Override
    public Long createExamQuestionUnchecked(CmsExamQuestionUncheckedSaveReqVO createReqVO) {
        // 插入
        CmsExamQuestionUncheckedDO examQuestionUnchecked = BeanUtils.toBean(createReqVO, CmsExamQuestionUncheckedDO.class);
        examQuestionUncheckedMapper.insert(examQuestionUnchecked);
        // 返回
        return examQuestionUnchecked.getId();
    }

    @Override
    public void updateExamQuestionUnchecked(CmsExamQuestionUncheckedSaveReqVO updateReqVO) {
        // 校验存在
        validateExamQuestionUncheckedExists(updateReqVO.getId());
        // 更新
        CmsExamQuestionUncheckedDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamQuestionUncheckedDO.class);
        examQuestionUncheckedMapper.updateById(updateObj);
    }

    @Override
    public void deleteExamQuestionUnchecked(Long id) {
        // 校验存在
        validateExamQuestionUncheckedExists(id);
        // 删除
        examQuestionUncheckedMapper.deleteById(id);
    }

    private void validateExamQuestionUncheckedExists(Long id) {
        if (examQuestionUncheckedMapper.selectById(id) == null) {
            throw exception(EXAM_QUESTION_UNCHECKED_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamQuestionUncheckedRespVO getExamQuestionUnchecked(Long id) {
        // 查询
        CmsExamQuestionUncheckedDO examQuestionUnchecked = examQuestionUncheckedMapper.selectById(id);
        // 转换成响应VO
        CmsExamQuestionUncheckedRespVO respVO = BeanUtils.toBean(examQuestionUnchecked, CmsExamQuestionUncheckedRespVO.class);
        if (examQuestionUnchecked != null) {
            String[] options = examQuestionUnchecked.getOptionBox().split("###");
            List<String[]> list = new ArrayList<>();
            for (String s : options) {
                if (!"".equals(s)) {
                    String[] option = s.split("\\.");
                    if (option.length == 2) {
                        list.add(option);
                    }
                }
            }
            respVO.setOptions(list);
        }
        return respVO;
    }

    @Override
    public PageResult<CmsExamQuestionUncheckedDO> getExamQuestionUncheckedPage(CmsExamQuestionUncheckedPageReqVO pageReqVO) {
        return examQuestionUncheckedMapper.selectPage(pageReqVO);
    }

}