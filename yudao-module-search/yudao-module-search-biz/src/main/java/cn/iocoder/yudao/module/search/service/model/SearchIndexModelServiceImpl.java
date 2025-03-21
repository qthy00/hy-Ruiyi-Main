package cn.iocoder.yudao.module.search.service.model;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.search.core.ISearchType;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelFieldDO;
import cn.iocoder.yudao.module.search.dal.mysql.model.SearchIndexModelFieldMapper;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.search.controller.admin.model.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.model.SearchIndexModelDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.model.SearchIndexModelMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 索引模型 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class SearchIndexModelServiceImpl implements SearchIndexModelService {


    private final SearchIndexModelMapper indexModelMapper;

    private final SearchIndexModelFieldMapper indexModelFieldMapper;

    private final AsyncTaskManager asyncTaskManager;

    private final List<ISearchType> searchTypes;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createIndexModel(SearchModelReqVO createReqVO) {
        // 插入
        SearchIndexModelDO model = BeanUtils.toBean(createReqVO, SearchIndexModelDO.class);
        model.setCode(model.getName());
        validateIndexModelUnique(createReqVO.getName(), null);
        model.setId(IdUtils.getSnowflakeId());
        indexModelMapper.insert(model);

        createReqVO.getFields().forEach(field -> {
            SearchIndexModelFieldDO mf = new SearchIndexModelFieldDO();
            mf.setFieldName(field.getName());
            mf.setFieldLabel(field.getLabel());
            mf.setFieldType(field.getType());
            mf.setModelId(model.getId());
            mf.setPrimaryKey(field.isPrimary() ? YesOrNo.YES : YesOrNo.NO);
            mf.setWeight(field.getWeight());
            mf.setIndex(field.isIndex() ? YesOrNo.YES : YesOrNo.NO);
            mf.setAnalyzer(field.getAnalyzer());
            indexModelFieldMapper.insert(mf);
        });

        // 创建索引
        this.asyncTaskManager.execute(() -> {
            try {
                this.getSearchType(model.getType()).addIndex(createReqVO);
            } catch (ElasticsearchException | IOException e) {
                log.error("Create index failed: {}", model.getCode(), e);
            }
        });
        // 返回
        return model.getId();
    }


    private ISearchType getSearchType(String type) {
        Optional<ISearchType> opt = this.searchTypes.stream().filter(t -> t.getType().equals(type)).findFirst();
        if(opt.isEmpty()){
            throw exception(UNSUPPORTED_SEARCH_TYPE);
        }
        return opt.get();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteIndexModel(List<Long> ids) {
        List<SearchIndexModelDO> list = indexModelMapper.selectList(SearchIndexModelDO::getId, ids);

        for (SearchIndexModelDO model : list) {
            indexModelFieldMapper.delete(SearchIndexModelFieldDO::getModelId, model.getId());
        }
        indexModelMapper.deleteByIds(ids);
        // 删除索引
        this.asyncTaskManager.execute(() -> {
            list.forEach(model -> {
                try {
                    this.getSearchType(model.getType()).deleteIndex(model.getCode());
                } catch (ElasticsearchException | IOException e) {
                    log.error("Delete index failed: {}", model.getCode(), e);
                }
            });
        });
    }


    private void validateIndexModelUnique(String code, Long id) {
        Long count = indexModelMapper.selectCount(new LambdaQueryWrapperX<SearchIndexModelDO>()
                .eq(SearchIndexModelDO::getCode, code)
                .neIfPresent(SearchIndexModelDO::getId, id));
        if (count > 0) {
            throw exception(INDEX_MODEL_CODE_DUPLICATE);
        }
    }


    @Override
    public PageResult<SearchIndexModelDO> getIndexModelPage(SearchIndexModelPageReqVO pageReqVO) {
        return indexModelMapper.selectPage(pageReqVO);
    }

}