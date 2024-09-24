package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    @Resource
    private CmsExamQuestionUncheckedMapper examQuestionUncheckedMapper;

    @Resource
    private CmsContentService cmsContentService;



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
        CmsContentDO content = BeanUtils.toBean(obj, CmsContentDO.class);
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
        Long id = cmsContentService.insertContent(content, updateReqVO.getTableName());
        // 关联栏目和标签
        List<CmsClassificationsReqVO> classifications = updateReqVO.getClassifications();
        cmsContentService.insertClassifications(classifications, id, getTenantId());
        // 归档
        examQuestionUncheckedMapper.archive(updateReqVO.getId(), updateReqVO.getTableName());
        //删除原记录
        examQuestionUncheckedMapper.deleteCompletelyById(updateReqVO.getId());
    }

    @Override
    public void deleteContent(Long id) {
        // 校验存在
        validateExamQuestionUncheckedExists(id);
        // 归档
        examQuestionUncheckedMapper.archive(id, "exam");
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
        CmsExamQuestionUncheckedDO examQuestionUnchecked = examQuestionUncheckedMapper.selectById(id);
        // 转换成响应VO
        CmsExamQuestionUncheckedRespVO respVO = BeanUtils.toBean(examQuestionUnchecked, CmsExamQuestionUncheckedRespVO.class);
        if (examQuestionUnchecked != null) {
            String[] options = examQuestionUnchecked.getOptionBox().split("###");
            List<String[]> list = new ArrayList<>();
            for (String s : options) {
                if (!"".equals(s)) {
                    Pattern pattern = Pattern.compile("([A-Z])([,.、:：。])(.*)");
                    Matcher matcher = pattern.matcher(s);
                    if (matcher.matches()) {
                        String[] array = new String[2];
                        array[0] = matcher.group(1);
                        array[1] = matcher.group(3);
                        list.add(array);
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