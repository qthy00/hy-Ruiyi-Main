package cn.iocoder.yudao.module.cms.service.content.question;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.dal.dao.BCmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.CmsQuestionMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getTenantId;

/**
 * 考试类信息主表 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsQuestionServiceImpl implements CmsQuestionService {

    private final BCmsQuestionDAO backupDAO;

    private final CmsQuestionMapper questionMapper;

    private final BCmsQuestionMapper bQuestionMapper;

    private final CmsSubjectService cmsSubjectService;

    private final CmsColumnService cmsColumnService;

    private final CmsQuestionAssignMapper cmsQuestionAssignMapper;

    @Override
    public CmsQuestionDAO dao() {
        return new CmsQuestionDAO(questionMapper, bQuestionMapper, backupDAO);
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long contentId) {

        List<CmsQuestionAssignDO> list = cmsQuestionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, contentId);
        List<CmsClassificationsReqVO> classificationsVO = BeanUtils.toBean(list, CmsClassificationsReqVO.class);

        return classificationsVO.stream().map(c -> {
            List<String> value = new ArrayList<>();

            addValueIfPositive(c.getSubjectId(), "subject", c.getSubjectName(), value);
            addValueIfPositive(c.getChapterId(), "chapter", c.getChapterName(), value);
            addValueIfPositive(c.getSectionId(), "section", c.getSectionName(), value);

            List<CmsSubjectTreeVO> tree = cmsSubjectService.getSubjectTree(c.getCategoryId());

            return new CmsClassificationsRespVO()
                    .setValue(value)
                    .setCategoryId(c.getCategoryId())
                    .setCategoryName(c.getCategoryName())
                    .setSubjectTree(tree);
        }).collect(Collectors.toList());
    }

    @Override
    public void insertClassifications(List<CmsClassificationsReqVO> classifications, Long id, Long tenantId) {
        //空列表检查
        if (CollectionUtils.isEmpty(classifications)) {
            return;
        }

        Set<CmsQuestionAssignDO> assignList = new HashSet<>();
        //检查科目是否为公共科目
        for (CmsClassificationsReqVO vo : classifications) {
            //如果SubjectId不为空则检查是否为公共科目
            if (IdUtils.validate(vo.getSubjectId())) {
                CmsSubjectDO subjects = cmsSubjectService.getSubjects(vo.getSubjectId());
                List<CmsColumnDO> list = cmsColumnService.selectListByQuery(
                        new LambdaQueryWrapperX<CmsColumnDO>()
                                .in(CmsColumnDO::getId, subjects.getCategoryIds())
                );

                if (CollUtil.isNotEmpty(list)) {
                    for (CmsColumnDO item : list) {
                        CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                        assignDO.setCategoryId(item.getId());
                        assignDO.setCategoryName(item.getName());
                        assignList.add(assignDO);
                    }
                }
            } else {
                CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                assignList.add(assignDO);
            }
        }
        //批量插入
        cmsQuestionAssignMapper.insertBatch(assignList);
    }

    @Override
    public void progressQuestionInfo(CmsQuestionDO question, Long contentId, boolean isUpdate) {
        if(isUpdate){
            //清空原有标签
            deleteClassifications(contentId);
        }
        // 关联栏目和章节信息
        insertClassifications(question.getClassifications(), contentId, getTenantId());
    }

    @Override
    public List<CmsQuestionDO> getQuestionList(Long contentId) {
        return questionMapper.selectList(CmsQuestionDO::getContentId, contentId);
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionList(CmsQuestionPageReqVO reqVO) {

        Page<Long> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<Long> idPage = questionMapper.selectPagedContentIds(page, reqVO);
        if (CollUtil.isEmpty(idPage.getRecords())) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        List<CmsQuestionDO> list = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .in(CmsQuestionDO::getId, idPage.getRecords())
                        .orderByDesc(CmsQuestionDO::getContentId)
        );
        return new PageResult<>(list, idPage.getTotal());
    }

    private CmsQuestionAssignDO createAssignDO(CmsClassificationsReqVO vo, Long infoId, Long tenantId) {
        CmsQuestionAssignDO assignDO = BeanUtils.toBean(vo, CmsQuestionAssignDO.class);
        assignDO.setInfoId(infoId);
        assignDO.setTenantId(tenantId);
        return assignDO;
    }


    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }


    // 指纹生成
    @Override
    public void setQuestionFingerprint(CmsQuestionDO question) {
        Map<String, String> optionsMap = question.getOptions();
        String options = "";

        if (optionsMap != null && !optionsMap.isEmpty()) {
            options = optionsMap.entrySet().stream()
                    .map(entry -> entry.getKey() + "." + entry.getValue())
                    .collect(Collectors.joining(";"));
        }

        String text = question.getContent() + options;
        question.setFingerprint(CmsCommonUtils.getFingerprint(text));
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionPage(CmsQuestionPageReqVO reqVO) {
        return questionMapper.selectPage(reqVO);
    }

    //List<Long> getQuestionIds(CmsQuestionPageReqVO reqVO) {
    //    return questionMapper.selectList(reqVO).stream()
    //            .map(CmsQuestionDO::getContentId)
    //            .toList();
    //}


    @Override
    public PageResult<CmsQuestionDO> getQuestionRecyclePage(CmsQuestionPageReqVO reqVO) {
        PageResult<BCmsQuestionDO> page = dao().getBackupMapper().selectPage(reqVO);
        return BeanUtils.toBean(page, CmsQuestionDO.class);
    }

    @Override
    public void deleteClassifications(Long contentId) {
        cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, contentId);
    }
}