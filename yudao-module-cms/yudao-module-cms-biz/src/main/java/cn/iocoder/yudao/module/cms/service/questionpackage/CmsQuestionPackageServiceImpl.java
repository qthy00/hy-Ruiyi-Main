package cn.iocoder.yudao.module.cms.service.questionpackage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackagePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackageSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import cn.iocoder.yudao.module.cms.dal.mysql.questionpackage.CmsQuestionPackageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 题库套餐 Service 实现类
 *
 * @author 系统生成
 */
@Service
@Validated
@RequiredArgsConstructor
public class CmsQuestionPackageServiceImpl implements CmsQuestionPackageService {

    private final CmsQuestionPackageMapper questionPackageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createQuestionPackage(CmsQuestionPackageSaveReqVO createReqVO) {
        CmsQuestionPackageDO questionPackage = BeanUtils.toBean(createReqVO, CmsQuestionPackageDO.class);
        questionPackageMapper.insert(questionPackage);
        return questionPackage.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestionPackage(CmsQuestionPackageSaveReqVO updateReqVO) {
        CmsQuestionPackageDO questionPackage = BeanUtils.toBean(updateReqVO, CmsQuestionPackageDO.class);
        questionPackageMapper.updateById(questionPackage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteQuestionPackage(Long id) {
        questionPackageMapper.deleteById(id);
    }

    @Override
    public CmsQuestionPackageDO getQuestionPackage(Long id) {
        return questionPackageMapper.selectById(id);
    }

    @Override
    public PageResult<CmsQuestionPackageDO> getQuestionPackagePage(CmsQuestionPackagePageReqVO pageReqVO) {
        return questionPackageMapper.selectPage(pageReqVO, new LambdaQueryWrapperX<CmsQuestionPackageDO>()
                .likeIfPresent(CmsQuestionPackageDO::getName, pageReqVO.getName())
                .eqIfPresent(CmsQuestionPackageDO::getColumnId, pageReqVO.getColumnId())
                .eqIfPresent(CmsQuestionPackageDO::getStatus, pageReqVO.getStatus())
                .betweenIfPresent(CmsQuestionPackageDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(CmsQuestionPackageDO::getId));
    }

    @Override
    public List<CmsQuestionPackageDO> getQuestionPackageListByColumnId(Long columnId) {
        return questionPackageMapper.selectListByColumnId(columnId);
    }

    @Override
    public CmsQuestionPackageDO getQuestionPackageByColumnId(Long columnId) {
        return questionPackageMapper.selectByColumnIdAndStatus(columnId);
    }

}