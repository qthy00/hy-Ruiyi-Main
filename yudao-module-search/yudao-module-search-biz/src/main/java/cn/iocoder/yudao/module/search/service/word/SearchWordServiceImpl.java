package cn.iocoder.yudao.module.search.service.word;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.search.controller.admin.word.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.word.SearchWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.search.dal.mysql.word.SearchWordMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.search.enums.ErrorCodeConstants.*;

/**
 * 搜索词统计 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class SearchWordServiceImpl implements SearchWordService {

    @Resource
    private SearchWordMapper wordMapper;

    @Override
    public Long createWord(SearchWordSaveReqVO createReqVO) {
        // 插入
        SearchWordDO word = BeanUtils.toBean(createReqVO, SearchWordDO.class);
        wordMapper.insert(word);
        // 返回
        return word.getId();
    }

    @Override
    public void updateWord(SearchWordSaveReqVO updateReqVO) {
        // 校验存在
        validateWordExists(updateReqVO.getId());
        // 更新
        SearchWordDO updateObj = BeanUtils.toBean(updateReqVO, SearchWordDO.class);
        wordMapper.updateById(updateObj);
    }

    @Override
    public void deleteWord(Long id) {
        // 校验存在
        validateWordExists(id);
        // 删除
        wordMapper.deleteById(id);
    }

    private void validateWordExists(Long id) {
        if (wordMapper.selectById(id) == null) {
            throw exception(WORD_NOT_EXISTS);
        }
    }

    @Override
    public SearchWordDO getWord(Long id) {
        return wordMapper.selectById(id);
    }

    @Override
    public PageResult<SearchWordDO> getWordPage(SearchWordPageReqVO pageReqVO) {
        return wordMapper.selectPage(pageReqVO);
    }

}