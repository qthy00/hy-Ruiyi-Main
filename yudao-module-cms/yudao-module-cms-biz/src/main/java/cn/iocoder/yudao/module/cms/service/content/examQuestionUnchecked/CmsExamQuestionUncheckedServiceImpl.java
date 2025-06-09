package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsQuestionSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.service.content.exam.CmsExamService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;

import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getTenantId;

/**
 * 试题-待确认答案表（采集数据） Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsExamQuestionUncheckedServiceImpl implements CmsExamQuestionUncheckedService {

    // 静态映射表：题目类型和对应的题型枚举
    private static final Map<List<String>, CmsQuestionPatternEnum> QUESTION_PATTERN_MAP = new HashMap<>();

    static {
        QUESTION_PATTERN_MAP.put(Arrays.asList("最佳选择题", "共用题干单选题", "共用备选答案单选题", "单选题"), CmsQuestionPatternEnum.SINGLE_SELECT);
        QUESTION_PATTERN_MAP.put(Arrays.asList("多项选择题", "多选题"), CmsQuestionPatternEnum.MULTI_SELECT);
        QUESTION_PATTERN_MAP.put(List.of("不定项选择题"), CmsQuestionPatternEnum.SINGLE_MULTI_SELECT);
        QUESTION_PATTERN_MAP.put(List.of("判断题"), CmsQuestionPatternEnum.JUDGE);
        QUESTION_PATTERN_MAP.put(List.of("填空题"), CmsQuestionPatternEnum.FILL_BLANK);
        QUESTION_PATTERN_MAP.put(Arrays.asList("简答题", "案例题", "问答题", "论述题", "计算题"), CmsQuestionPatternEnum.SHORT_ANSWER);
    }

    @Resource
    private CmsExamQuestionUncheckedMapper examQuestionUncheckedMapper;
    @Resource
    private CmsExamService cmsExamService;

    @Override
    public Long createExamQuestionUnchecked(CmsExamQuestionUncheckedSaveReqVO createReqVO) {
        // 插入
        CmsExamQuestionUncheckedDO examQuestionUnchecked = BeanUtils.toBean(createReqVO, CmsExamQuestionUncheckedDO.class);
        examQuestionUncheckedMapper.insert(examQuestionUnchecked);
        // 返回
        return examQuestionUnchecked.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExamQuestionUnchecked(CmsExamQuestionUncheckedSaveReqVO updateReqVO) throws IllegalAccessException {
        // 校验存在
        validateExamQuestionUncheckedExists(updateReqVO.getId());
        // 更新
        CmsExamQuestionUncheckedDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamQuestionUncheckedDO.class);
        examQuestionUncheckedMapper.updateById(updateObj);
        // 相应栏目下创建数据
        CmsExamQuestionUncheckedDO obj = examQuestionUncheckedMapper.selectById(updateReqVO.getId());
        CmsExamDO content = BeanUtils.toBean(obj, CmsExamDO.class);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            content.setCreator(userId.toString());
        }
        content.setId(null);
        content.setSiteId(updateReqVO.getSiteId());
        content.setAnalysis(updateReqVO.getAnalysis());
        content.setPoint(updateReqVO.getPoint());
        //content.setChapter(updateReqVO.getChapter());
        //content.setOrigin(updateReqVO.getOrigin());
        content.setKeyword(null);
        content.setSubjected(updateReqVO.getSubjected());

        // 遍历映射表，找到匹配的题型并设置 题目类型
        for (Map.Entry<List<String>, CmsQuestionPatternEnum> entry : QUESTION_PATTERN_MAP.entrySet()) {
            if (entry.getKey().contains(obj.getType())) {
                content.setPattern(entry.getValue().getCode());
                break;
            }
        }
        Long id = cmsExamService.insertContent(content, "exam");
        // 关联栏目和标签
        List<CmsClassificationsReqVO> classifications = updateReqVO.getClassifications();
        cmsExamService.insertClassifications(classifications, id, getTenantId());
        // 归档
        examQuestionUncheckedMapper.archive(updateReqVO.getId());
        //删除原记录
        examQuestionUncheckedMapper.deleteCompletelyById(updateReqVO.getId());
    }

    @Override
    public void deleteContent(Long id) {
        // 校验存在
        validateExamQuestionUncheckedExists(id);
        // 归档
        examQuestionUncheckedMapper.archive(id);
        //删除记录
        examQuestionUncheckedMapper.deleteCompletelyById(id);
    }

    private void validateExamQuestionUncheckedExists(Long id) {
        if (examQuestionUncheckedMapper.selectById(id) == null) {
            throw exception(EXAM_QUESTION_UNCHECKED_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamQuestionUncheckedRespVO getExamQuestionUnchecked(Long id) {
        // 查询
        CmsExamQuestionUncheckedDO uncheckedDO = examQuestionUncheckedMapper.selectById(id);
        // 转换成响应VO
        CmsExamQuestionUncheckedRespVO respVO = BeanUtils.toBean(uncheckedDO, CmsExamQuestionUncheckedRespVO.class);
        // 判断是否为复合题
        if (uncheckedDO != null && uncheckedDO.getParentId() > 0) {
            respVO.setPattern(8);
            // 查询复合题
            if (uncheckedDO.getParentId() > 0) {
                List<CmsExamQuestionUncheckedDO> uncheckedList = examQuestionUncheckedMapper.selectListByParentId(uncheckedDO.getParentId());
                respVO.setQuestionList(BeanUtils.toBean(uncheckedList, CmsExamQuestionUncheckedRespVO.class));
            }
        }
        return respVO;
    }

    @Override
    public CmsExamQuestionUncheckedRespVO getExamQuestionUncheckedOneMore(Long id, String type) {
        if (!"next".equals(type) && !"prev".equals(type)) {
            throw new IllegalArgumentException("Invalid type: " + type + ". Expected 'next' or 'prev'.");
        }

        LambdaQueryWrapper<CmsExamQuestionUncheckedDO> queryWrapper = new LambdaQueryWrapperX<>();
        if ("next".equals(type)) {
            queryWrapper.gt(CmsExamQuestionUncheckedDO::getId, id)
                    .orderByAsc(CmsExamQuestionUncheckedDO::getId);
        } else {
            queryWrapper.lt(CmsExamQuestionUncheckedDO::getId, id)
                    .orderByDesc(CmsExamQuestionUncheckedDO::getId);
        }

        queryWrapper.last("LIMIT 1");
        CmsExamQuestionUncheckedDO one = examQuestionUncheckedMapper.selectOne(queryWrapper);
        if (one == null) {
            return null;
        }
        return getExamQuestionUnchecked(one.getId());
    }



    @Override
    public PageResult<CmsExamQuestionUncheckedDO> getExamQuestionUncheckedPage(CmsExamQuestionUncheckedPageReqVO pageReqVO) {
        return examQuestionUncheckedMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveQuestion(CmsQuestionSaveReqVO createReqVO, Boolean isChecked) {
        CmsExamQuestionUncheckedDO uncheckedDO = examQuestionUncheckedMapper.selectById(createReqVO.getId());
        // 校验存在
        if (uncheckedDO == null) {
            throw exception(EXAM_QUESTION_UNCHECKED_NOT_EXISTS);
        }
        // 更新
        uncheckedDO.setIsChecked(isChecked);
        if(isChecked){
            uncheckedDO.setAnswer(createReqVO.getAnswer());
        }
        examQuestionUncheckedMapper.updateById(uncheckedDO);
        // 归档
        examQuestionUncheckedMapper.archive(createReqVO.getId());
        //删除原记录
        examQuestionUncheckedMapper.deleteCompletelyById(createReqVO.getId());
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void archive(Long id, String answer) {
        CmsExamQuestionUncheckedDO uncheckedDO = examQuestionUncheckedMapper.selectById(id);
        // 校验存在
        if (uncheckedDO == null) {
            throw exception(EXAM_QUESTION_UNCHECKED_NOT_EXISTS);
        }
        // 更新
        uncheckedDO.setIsChecked(true);
        uncheckedDO.setAnswer(answer);
        examQuestionUncheckedMapper.updateById(uncheckedDO);
        // 归档
        examQuestionUncheckedMapper.archive(id);
        //删除原记录
        examQuestionUncheckedMapper.deleteCompletelyById(id);
    }


}