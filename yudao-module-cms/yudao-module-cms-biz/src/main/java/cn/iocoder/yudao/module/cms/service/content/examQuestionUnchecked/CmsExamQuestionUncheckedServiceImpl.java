package cn.iocoder.yudao.module.cms.service.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsColumnTagSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnInfoTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.columnManager.CmsColumnInfoTagMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked.CmsExamQuestionUncheckedMapper;

import java.lang.reflect.Array;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    @Resource
    private CmsContentMapper contentMapper;

    @Resource
    private CmsColumnInfoTagMapper cmsColumnInfoTagMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
        content.setChapter(updateReqVO.getChapter());
        content.setOrigin(updateReqVO.getOrigin());
        content.setKeyword(null);
        List<String> singleChoiceTypes = Arrays.asList("最佳选择题", "共用题干单选题", "共用备选答案单选题", "单选题");
        List<String> multipleChoiceTypes = Arrays.asList("多项选择题", "多选题");
        List<String> sinMulChoiceTypes = List.of("不定项选择题");
        List<String> shortAnswerTypes = Arrays.asList("简答题", "案例题", "问答题","论述题","计算题");
        List<String> yesOrNoTypes = List.of("判断题");
        List<String> gapFillingTypes = List.of("填空题");
        //[0单项,1多选,2判断,4填空,5案例]
        if(singleChoiceTypes.contains(obj.getType())){
            content.setPattern(0);
        }else if(multipleChoiceTypes.contains(obj.getType())){
            content.setPattern(1);
        }else if(sinMulChoiceTypes.contains(obj.getType())){
            content.setPattern(2);
        }else if(yesOrNoTypes.contains(obj.getType())){
            content.setPattern(3);
        }else if(gapFillingTypes.contains(obj.getType())){
            content.setPattern(4);
        }else if(shortAnswerTypes.contains(obj.getType())){
            content.setPattern(5);
        }
        Long id = contentMapper.insertContent(content, updateReqVO.getTableName(), jdbcTemplate);
        // 关联栏目和标签
        List<CmsColumnTagSaveReqVO> tags = updateReqVO.getTags();
        for (CmsColumnTagSaveReqVO tag : tags){
            CmsColumnInfoTagDO columnInfoTagDO = new CmsColumnInfoTagDO();
            columnInfoTagDO.setTagId(tag.getTagId());
            columnInfoTagDO.setColumnId(tag.getColumnId());
            columnInfoTagDO.setTableName(updateReqVO.getTableName());
            columnInfoTagDO.setSiteId(updateReqVO.getSiteId());
            columnInfoTagDO.setInfoId(id);
            cmsColumnInfoTagMapper.insert(columnInfoTagDO);
        }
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