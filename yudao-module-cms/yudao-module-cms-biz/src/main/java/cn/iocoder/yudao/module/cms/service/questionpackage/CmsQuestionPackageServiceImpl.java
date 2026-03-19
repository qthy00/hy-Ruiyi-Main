package cn.iocoder.yudao.module.cms.service.questionpackage;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackageBatchSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackageBatchUpdateReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackagePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo.CmsQuestionPackageSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import cn.iocoder.yudao.module.cms.dal.mysql.questionpackage.CmsQuestionPackageMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    private final CmsColumnService columnService;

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
                .eqIfPresent(CmsQuestionPackageDO::getSiteId, pageReqVO.getSiteId())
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchCreateQuestionPackage(CmsQuestionPackageBatchSaveReqVO batchSaveReqVO) {
        List<Long> columnIds = batchSaveReqVO.getColumnIds();

        // 1. 批量查询所有栏目信息，避免循环单次查询
        if (CollUtil.isEmpty(columnIds)) {
            return false; // 空列表直接返回，避免无效查询
        }
        LambdaQueryWrapper<CmsColumnDO> query = new LambdaQueryWrapper<>();
        query.in(CmsColumnDO::getId, columnIds);
        List<CmsColumnDO> columnList = columnService.selectListByQuery(query);
        if (CollUtil.isEmpty(columnList)) {
            return false;
        }

        // 2. 过滤出有效的终极栏目，并构建映射（方便后续快速获取）
        Map<Long, CmsColumnDO> validColumnMap = columnList.stream()
                .filter(column -> column != null && Boolean.TRUE.equals(column.getIsLast()))
                .collect(Collectors.toMap(CmsColumnDO::getId, column -> column));

        // 3. 构建批量插入的套餐对象列表
        List<CmsQuestionPackageDO> questionPackageList = new ArrayList<>();
        for (Map.Entry<Long, CmsColumnDO> entry : validColumnMap.entrySet()) {
            Long columnId = entry.getKey();
            CmsColumnDO column = entry.getValue();

            CmsQuestionPackageDO questionPackage = new CmsQuestionPackageDO();
            questionPackage.setName(column.getName()); // 默认套餐名为栏目名
            questionPackage.setSiteId(column.getSiteId()); // 从栏目获取站点ID
            questionPackage.setColumnId(columnId);
            questionPackage.setPrice(batchSaveReqVO.getPrice());
            questionPackage.setOriginalPrice(batchSaveReqVO.getOriginalPrice());
            questionPackage.setValidDays(batchSaveReqVO.getValidDays());
            questionPackage.setQuestionLimit(batchSaveReqVO.getQuestionLimit());
            questionPackage.setPracticeLimit(batchSaveReqVO.getPracticeLimit());
            questionPackage.setDescription(batchSaveReqVO.getDescription());
            questionPackage.setIcon(batchSaveReqVO.getIcon());
            questionPackage.setSort(batchSaveReqVO.getSort());
            questionPackage.setStatus(batchSaveReqVO.getStatus());

            questionPackageList.add(questionPackage);
        }
        // 4. 批量插入数据库
        if (!CollUtil.isEmpty(questionPackageList)) {
            questionPackageMapper.insertBatch(questionPackageList); // 批量插入方法
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateQuestionPackage(CmsQuestionPackageBatchUpdateReqVO batchUpdateReqVO) {
        List<Long> ids = batchUpdateReqVO.getIds();
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        // 使用 LambdaUpdateWrapper 构建批量更新条件
        LambdaUpdateWrapper<CmsQuestionPackageDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(CmsQuestionPackageDO::getId, ids);

        // 构建更新对象，只更新非空字段
        CmsQuestionPackageDO updateDO = new CmsQuestionPackageDO();
        if (batchUpdateReqVO.getPrice() != null) {
            updateDO.setPrice(batchUpdateReqVO.getPrice());
        }
        if (batchUpdateReqVO.getOriginalPrice() != null) {
            updateDO.setOriginalPrice(batchUpdateReqVO.getOriginalPrice());
        }
        if (batchUpdateReqVO.getValidDays() != null) {
            updateDO.setValidDays(batchUpdateReqVO.getValidDays());
        }
        if (batchUpdateReqVO.getQuestionLimit() != null) {
            updateDO.setQuestionLimit(batchUpdateReqVO.getQuestionLimit());
        }
        if (batchUpdateReqVO.getPracticeLimit() != null) {
            updateDO.setPracticeLimit(batchUpdateReqVO.getPracticeLimit());
        }
        if (batchUpdateReqVO.getSort() != null) {
            updateDO.setSort(batchUpdateReqVO.getSort());
        }
        if (batchUpdateReqVO.getStatus() != null) {
            updateDO.setStatus(batchUpdateReqVO.getStatus());
        }

        // 执行批量更新
        questionPackageMapper.update(updateDO, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteQuestionPackage(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        questionPackageMapper.deleteByIds(ids);
    }

}