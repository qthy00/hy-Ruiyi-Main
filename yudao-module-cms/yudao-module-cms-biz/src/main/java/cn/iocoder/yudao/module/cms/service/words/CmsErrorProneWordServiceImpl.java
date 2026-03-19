package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsErrorProneWordMapper;
import cn.iocoder.yudao.module.cms.dal.redis.ErrorProneWordMonitoredDAO;
import cn.iocoder.yudao.module.cms.sensitive.ErrorProneWordProcessor;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.ERROR_PRONE_WORD_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.ERROR_PRONE_WORD_WORD_EXISTS;

/**
 * 易错词 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsErrorProneWordServiceImpl implements CmsErrorProneWordService {

    @Resource
    private ErrorProneWordProcessor processor;

    @Resource
    private ErrorProneWordMonitoredDAO wordDAO;

    @Resource
    private CmsErrorProneWordMapper errorProneWordMapper;

    @Override
    public Long createErrorProneWord(CmsErrorProneWordSaveReqVO createReqVO) {
        checkUnique(createReqVO.getWord(), null);
        // 插入
        CmsErrorProneWordDO errorProneWord = BeanUtils.toBean(createReqVO, CmsErrorProneWordDO.class);
        errorProneWordMapper.insert(errorProneWord);

        processor.addWord(errorProneWord.getWord(), errorProneWord.getReplaceWord());
        wordDAO.delete();
        // 返回
        return errorProneWord.getId();
    }

    private void checkUnique(String word, Long id) {
        Long count = errorProneWordMapper.selectCount(new LambdaQueryWrapperX<CmsErrorProneWordDO>()
                .eq(CmsErrorProneWordDO::getWord, word)
                .ne(IdUtils.validate(id), CmsErrorProneWordDO::getId, id));
        if (count > 0) {
            throw exception(ERROR_PRONE_WORD_WORD_EXISTS, word);
        }
    }

    @Override
    public void updateErrorProneWord(CmsErrorProneWordSaveReqVO updateReqVO) {
        // 校验存在
        CmsErrorProneWordDO word = getErrorProneWord(updateReqVO.getId());
        checkUnique(updateReqVO.getWord(), updateReqVO.getId());

        String oldWord = word.getWord();

        // 更新
        CmsErrorProneWordDO updateObj = BeanUtils.toBean(updateReqVO, CmsErrorProneWordDO.class);
        errorProneWordMapper.updateById(updateObj);

        processor.removeWord(oldWord);
        processor.addWord(updateObj.getWord(), updateObj.getReplaceWord());
        wordDAO.delete();
    }

    @Override
    public void deleteErrorProneWord(List<Long> ids) {
        List<CmsErrorProneWordDO> list = errorProneWordMapper.selectByIds(ids);
        // 删除
        errorProneWordMapper.deleteByIds(ids);

        Set<String> words = list.stream().map(CmsErrorProneWordDO::getWord).collect(Collectors.toSet());
        processor.removeWords(words);
    }

    @Override
    public CmsErrorProneWordDO getErrorProneWord(Long id) {
        CmsErrorProneWordDO wordDO = errorProneWordMapper.selectById(id);
        if(wordDO == null){
            throw exception(ERROR_PRONE_WORD_NOT_EXISTS);
        }
        return wordDO;
    }

    @Override
    public PageResult<CmsErrorProneWordDO> getErrorProneWordPage(CmsErrorProneWordPageReqVO pageReqVO) {
        return errorProneWordMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<String, String> check(String text) {
        return processor.listWords(text);
    }

    @Override
    public String replaceErrorProneWords(String text) {
        return this.processor.replace(text, ErrorProneWordProcessor.MatchType.MAX);
    }

    @Override
    @TenantIgnore
    public List<CmsErrorProneWordDO> getAllErrorProneWords() {
        return errorProneWordMapper.selectList();
    }

}