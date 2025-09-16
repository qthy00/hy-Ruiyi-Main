package cn.iocoder.yudao.module.statistic.service.mistakes;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesPageReqVO;
import cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo.CmsExamMistakesSaveReqVO;
import cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes.CmsExamMistakesDO;
import cn.iocoder.yudao.module.statistic.dal.mysql.mistakes.CmsExamMistakesMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.CMS_EXAM_MISTAKES_NOT_EXISTS;

/**
 * 用户错题记录 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsExamMistakesServiceImpl implements CmsExamMistakesService {

    @Resource
    private CmsExamMistakesMapper cmsExamMistakesMapper;

    @Override
    public Long createCmsExamMistakes(CmsExamMistakesSaveReqVO createReqVO) {
        // 插入
        CmsExamMistakesDO cmsExamMistakes = BeanUtils.toBean(createReqVO, CmsExamMistakesDO.class);
        cmsExamMistakesMapper.insert(cmsExamMistakes);
        // 返回
        return cmsExamMistakes.getId();
    }


    @Override
    public void createOrUpdateCmsExamMistakes(CmsExamMistakesDO createReqVO) {
        cmsExamMistakesMapper.insertOrUpdate(createReqVO);
    }

    @Override
    public void updateCmsExamMistakes(CmsExamMistakesSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsExamMistakesExists(updateReqVO.getId());
        // 更新
        CmsExamMistakesDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamMistakesDO.class);
        cmsExamMistakesMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsExamMistakes(Long id) {
        // 校验存在
        validateCmsExamMistakesExists(id);
        // 删除
        cmsExamMistakesMapper.deleteById(id);
    }

    private void validateCmsExamMistakesExists(Long id) {
        if (cmsExamMistakesMapper.selectById(id) == null) {
            throw exception(CMS_EXAM_MISTAKES_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamMistakesDO getCmsExamMistakes(Long id) {
        return cmsExamMistakesMapper.selectById(id);
    }

    @Override
    public PageResult<CmsExamMistakesDO> getCmsExamMistakesPage(CmsExamMistakesPageReqVO pageReqVO) {
        return cmsExamMistakesMapper.selectPage(pageReqVO);
    }

    @Override
    public CmsExamMistakesDO selectByUidAndQuestionId(Long userId, Long questionId) {
        return cmsExamMistakesMapper.selectByUidAndQuestionId(userId, questionId);
    }


    @Override
    public Boolean insertBatch(List<CmsExamMistakesDO> mistakesToUpdate) {
        return cmsExamMistakesMapper.insertBatch(mistakesToUpdate);
    }

    @Override
    public Boolean updateBatch(List<CmsExamMistakesDO> mistakesToUpdate) {
        return cmsExamMistakesMapper.updateBatch(mistakesToUpdate);
    }

    @Override
    public void batchDeleteByIds(List<Long> ids) {
        for (Long id : ids) {
            validateCmsExamMistakesExists(id);
        }
        cmsExamMistakesMapper.deleteByIds(ids);
    }

}