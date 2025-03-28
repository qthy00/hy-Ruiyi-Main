package cn.iocoder.yudao.module.search.service.model;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelFieldDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.model.SearchIndexModelFieldMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 索引模型字段 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SearchIndexModelFieldServiceImpl implements SearchIndexModelFieldService {

    @Resource
    private SearchIndexModelFieldMapper indexModelFieldMapper;

    @Override
    public Long createIndexModelField(SearchIndexModelFieldSaveReqVO createReqVO) {
        // 插入
        SearchIndexModelFieldDO indexModelField = BeanUtils.toBean(createReqVO, SearchIndexModelFieldDO.class);
        indexModelFieldMapper.insert(indexModelField);
        // 返回
        return indexModelField.getId();
    }

    @Override
    public void updateIndexModelField(SearchIndexModelFieldSaveReqVO updateReqVO) {
        // 校验存在
        validateIndexModelFieldExists(updateReqVO.getId());
        // 更新
        SearchIndexModelFieldDO updateObj = BeanUtils.toBean(updateReqVO, SearchIndexModelFieldDO.class);
        indexModelFieldMapper.updateById(updateObj);
    }

    @Override
    public void deleteIndexModelField(Long id) {
        // 校验存在
        validateIndexModelFieldExists(id);
        // 删除
        indexModelFieldMapper.deleteById(id);
    }

    private void validateIndexModelFieldExists(Long id) {
        if (indexModelFieldMapper.selectById(id) == null) {
            throw exception(INDEX_MODEL_FIELD_NOT_EXISTS);
        }
    }

    @Override
    public SearchIndexModelFieldDO getIndexModelField(Long id) {
        return indexModelFieldMapper.selectById(id);
    }

    @Override
    public PageResult<SearchIndexModelFieldDO> getIndexModelFieldPage(SearchIndexModelFieldPageReqVO pageReqVO) {
        return indexModelFieldMapper.selectPage(pageReqVO);
    }

}