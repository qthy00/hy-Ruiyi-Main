package cn.iocoder.yudao.module.search.service.model;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.model.SearchIndexModelMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 索引模型 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SearchIndexModelServiceImpl implements SearchIndexModelService {

    @Resource
    private SearchIndexModelMapper indexModelMapper;

    @Override
    public Long createIndexModel(SearchIndexModelSaveReqVO createReqVO) {
        // 插入
        SearchIndexModelDO indexModel = BeanUtils.toBean(createReqVO, SearchIndexModelDO.class);
        indexModelMapper.insert(indexModel);
        // 返回
        return indexModel.getId();
    }

    @Override
    public void updateIndexModel(SearchIndexModelSaveReqVO updateReqVO) {
        // 校验存在
        validateIndexModelExists(updateReqVO.getId());
        // 更新
        SearchIndexModelDO updateObj = BeanUtils.toBean(updateReqVO, SearchIndexModelDO.class);
        indexModelMapper.updateById(updateObj);
    }

    @Override
    public void deleteIndexModel(Long id) {
        // 校验存在
        validateIndexModelExists(id);
        // 删除
        indexModelMapper.deleteById(id);
    }

    private void validateIndexModelExists(Long id) {
        if (indexModelMapper.selectById(id) == null) {
            throw exception(INDEX_MODEL_NOT_EXISTS);
        }
    }

    @Override
    public SearchIndexModelDO getIndexModel(Long id) {
        return indexModelMapper.selectById(id);
    }

    @Override
    public PageResult<SearchIndexModelDO> getIndexModelPage(SearchIndexModelPageReqVO pageReqVO) {
        return indexModelMapper.selectPage(pageReqVO);
    }

}