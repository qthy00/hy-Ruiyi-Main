package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.question.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants;
import cn.iocoder.yudao.module.cms.service.cache.CmsCacheService;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.Resource;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getTenantId;
import static cn.iocoder.yudao.module.cms.utils.CmsCommonUtils.getUserId;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private CmsSubjectService cmsSubjectService;

    @Resource
    private CmsQuestionAssignMapper cmsQuestionAssignMapper;

    @Resource
    private CmsCacheService cmsCacheService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createContent(CmsContentNewsSaveReqVO createReqVO) throws IllegalAccessException {
        // 插入
        CmsContentDO content = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        content.setSubjected(hasSubject(createReqVO.getClassifications()) ? 1 : 0);
        content.setCreator(getUserId());
        content.setTenantId(getTenantId());

        Long id = insertContent(content, createReqVO.getTableName());
        // 关联栏目和章节信息
        insertClassifications(createReqVO.getClassifications(), id, getTenantId());
        // 返回
        return id;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateContent(CmsContentNewsSaveReqVO updateReqVO) throws IllegalAccessException {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId(), updateReqVO.getTableName());
        // 更新
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        updateObj.setUpdater(getUserId());

        cmsContentMapper.updateContent(updateObj, updateReqVO.getTableName(), jdbcTemplate);
        //清空原有标签
        cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, updateReqVO.getId());
        //更新标签
        insertClassifications(updateReqVO.getClassifications(), updateReqVO.getId(), getTenantId());
    }

    @Override
    public void deleteContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.deleteContent(id, deleteReqVO.getTableName(), userId);

        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecycleContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            cmsContentMapper.deleteRecycleContent(id, deleteReqVO.getTableName());
            //清空相关标签
            cmsQuestionAssignMapper.delete(CmsQuestionAssignDO::getInfoId, id);
        }
    }

    private void validateInfoNewsSoftPublishExists(Long id, String tableName) {
        if (cmsContentMapper.getContentDetail(id, tableName) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContentDetail(Long id, String tableName) {
        return cmsContentMapper.getContentDetail(id, tableName);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectByCateId(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountByCateId(pageReqVO, tableName);
        return new PageResult<>(records, total);
    }


    @Override
    public PageResult<CmsContentDO> getRecycleContent(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectRecycleContent(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountRecycle(pageReqVO, tableName);
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectRecycleContent(pageReqVO);
    }

    @Override
    public void restoreContent(CmsContentDeleteReqVO updateReqVO) {
        for (Long id : updateReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, updateReqVO.getTableName());
            // 还原
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.restoreContent(id, updateReqVO.getTableName(), userId);
        }
    }

    @Override
    public Long insertContent(CmsContentDO content, String tableName) throws IllegalAccessException {
        return cmsContentMapper.insertContent(content, tableName, jdbcTemplate);
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long id, String tName, Long siteId) {
        String tableName = "cms_info_" + tName;
        List<CmsClassificationsReqVO> classificationsVO = cmsContentMapper.getClassifications(id, tableName);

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
            if(vo.getSubjectId() != null && vo.getSubjectId() != 0) {
                List<CmsSubjectTreeVO> categories = cmsSubjectService.selectAssociatedCate(vo.getSubjectId());
                if(!CollectionUtils.isEmpty(categories)){
                    for (CmsSubjectTreeVO item : categories) {
                        CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                        assignDO.setCategoryId(Long.valueOf(item.getId()));
                        assignDO.setCategoryName(item.getName());
                        assignList.add(assignDO);
                    }
                }
            }else{
                CmsQuestionAssignDO assignDO = createAssignDO(vo, id, tenantId);
                assignList.add(assignDO);
            }
        }
        //批量插入
        cmsQuestionAssignMapper.insertBatch(assignList);
    }

    private CmsQuestionAssignDO createAssignDO(CmsClassificationsReqVO vo, Long infoId, Long tenantId) {
        CmsQuestionAssignDO assignDO = BeanUtils.toBean(vo, CmsQuestionAssignDO.class);
        assignDO.setInfoId(infoId);
        assignDO.setTenantId(tenantId);
        return assignDO;
    }

    @Override
    public List<AppCmsQuestionRespVO> getPracticeQuestions(AppCmsQuestionReqVO reqVO) {
        return switch (reqVO.getStatus()) {
            case 11 -> cmsContentMapper.selectAnsweredQuestions(reqVO);
            case 12 -> cmsContentMapper.selectUnansweredQuestions(reqVO);
            case 13 -> cmsContentMapper.selectWrongAnsweredQuestions(reqVO);
            default -> cmsContentMapper.selectQuestions(reqVO);
        };
    }

    @Override
    public List<AppCmsQuestionRespVO> getWrongQuestionList(AppCmsQuestionReqVO reqVO) {
        return cmsContentMapper.selectWrongAnsweredQuestions(reqVO);
    }

    @Override
    public List<AppCmsQuestionRespVO> getDayQuestionList(AppCmsQuestionReqVO reqVO) {
        String key = RedisKeyConstants.EXERCISE_DAY + reqVO.getSubjectId().toString();
        // 尝试从缓存中获取数据
        List<String> cachedList = cmsCacheService.getList(key);
        // 如果缓存为空，从数据库中获取数据
        if (CollectionUtils.isEmpty(cachedList)) {
            List<AppCmsQuestionRespVO> respVO = cmsContentMapper.getDayQuestionList(reqVO);
            List<Object> objectList = respVO.stream()
                    .map(vo -> (Object) vo)
                    .collect(Collectors.toList());
            long expireTime = calculateExpireTimeAt4AM();
            cmsCacheService.setList(key, objectList, expireTime);
            // 直接返回从数据库获取的结果
            return respVO;
        }
        // 如果缓存不为空，将缓存数据反序列化并返回
        List<AppCmsQuestionRespVO> respVO = new ArrayList<>();
        cachedList.forEach(s -> {
            AppCmsQuestionRespVO vo = JSON.parseObject(s, AppCmsQuestionRespVO.class);
            respVO.add(vo);
        });
        return respVO;
    }

    @Override
    public List<Integer> getQuestionType(AppCmsQuestionReqVO reqVO) {
        return cmsContentMapper.selectListForType(reqVO);
    }


    private boolean hasSubject(List<CmsClassificationsReqVO> classifications) {
        return classifications.stream().anyMatch(vo -> vo.getSubjectId() > 0);
    }

    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }

    private long calculateExpireTimeAt4AM() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next4AM = now.plusDays(1).withHour(4).withMinute(0).withSecond(0).withNano(0);

        return Duration.between(now, next4AM).getSeconds();
    }

}