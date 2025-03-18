package cn.iocoder.yudao.module.search.service.dict;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.dict.SearchDictWordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.DICT_WORD_NOT_EXISTS;


/**
 * 自定义词词库 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SearchDictWordServiceImpl implements SearchDictWordService {

    @Resource
    private SearchDictWordMapper dictWordMapper;

    @Override
    public Long createDictWord(SearchDictWordSaveReqVO createReqVO) {
        // 插入
        SearchDictWordDO dictWord = BeanUtils.toBean(createReqVO, SearchDictWordDO.class);
        dictWordMapper.insert(dictWord);
        // 返回
        return dictWord.getId();
    }

    @Override
    public void updateDictWord(SearchDictWordSaveReqVO updateReqVO) {
        // 校验存在
        validateDictWordExists(updateReqVO.getId());
        // 更新
        SearchDictWordDO updateObj = BeanUtils.toBean(updateReqVO, SearchDictWordDO.class);
        dictWordMapper.updateById(updateObj);
    }

    @Override
    public void deleteDictWord(Long id) {
        // 校验存在
        validateDictWordExists(id);
        // 删除
        dictWordMapper.deleteById(id);
    }

    private void validateDictWordExists(Long id) {
        if (dictWordMapper.selectById(id) == null) {
            throw exception(DICT_WORD_NOT_EXISTS);
        }
    }

    @Override
    public SearchDictWordDO getDictWord(Long id) {
        return dictWordMapper.selectById(id);
    }

    @Override
    public PageResult<SearchDictWordDO> getDictWordPage(SearchDictWordPageReqVO pageReqVO) {
        return dictWordMapper.selectPage(pageReqVO);
    }

}