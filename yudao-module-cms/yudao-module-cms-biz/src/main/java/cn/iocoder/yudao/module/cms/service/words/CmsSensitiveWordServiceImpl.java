package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsSensitiveWordPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsSensitiveWordSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsSensitiveWordMapper;
import cn.iocoder.yudao.module.cms.dal.redis.SensitiveWordMonitoredDAO;
import cn.iocoder.yudao.module.cms.enums.WordConstants;
import cn.iocoder.yudao.module.cms.sensitive.SensitiveWordProcessor;
import cn.iocoder.yudao.module.cms.sensitive.SensitiveWordType;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SENSITIVE_WORD_NOT_EXISTS;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SENSITIVE_WORD_WORD_EXISTS;

/**
 * 敏感词 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSensitiveWordServiceImpl implements CmsSensitiveWordService {

    @Resource
    private SensitiveWordProcessor processor;

    @Resource
    private SensitiveWordMonitoredDAO wordDAO;

    @Resource
    private CmsSensitiveWordMapper sensitiveWordMapper;

    @Override
    public Long createSensitiveWord(CmsSensitiveWordSaveReqVO createReqVO) {
        checkUnique(createReqVO.getWord(), null);
        // 插入
        CmsSensitiveWordDO sensitiveWord = BeanUtils.toBean(createReqVO, CmsSensitiveWordDO.class);
        sensitiveWordMapper.insert(sensitiveWord);
        // 处理
        processor.addWord(sensitiveWord.getWord(), SensitiveWordType.valueOf(sensitiveWord.getType()));
        wordDAO.delete(SensitiveWordType.valueOf(sensitiveWord.getType()));
        // 返回
        return sensitiveWord.getId();
    }

    @Override
    public void updateSensitiveWord(CmsSensitiveWordSaveReqVO updateReqVO) {
        // 校验存在
        CmsSensitiveWordDO word = getSensitiveWord(updateReqVO.getId());
        checkUnique(updateReqVO.getWord(), updateReqVO.getId());
        String oldWord = word.getWord();
        String oldType = word.getType();

        // 更新
        CmsSensitiveWordDO updateObj = BeanUtils.toBean(updateReqVO, CmsSensitiveWordDO.class);
        sensitiveWordMapper.updateById(updateObj);

        if (!word.getWord().equals(oldWord) || !word.getType().equals(oldType)) {
            this.processor.removeWord(oldWord);
            this.processor.addWord(updateObj.getWord(), SensitiveWordType.valueOf(updateObj.getType()));
            wordDAO.delete(SensitiveWordType.valueOf(updateObj.getType()));
        }

    }

    @Override
    public void deleteSensitiveWord(List<Long> ids) {
        List<CmsSensitiveWordDO> list = sensitiveWordMapper.selectByIds(ids);
        // 删除
        sensitiveWordMapper.deleteByIds(ids);

        Set<String> words = list.stream().map(CmsSensitiveWordDO::getWord).collect(Collectors.toSet());
        this.processor.removeWords(words);
    }

    private void checkUnique(String word, Long id) {
        Long count = sensitiveWordMapper.selectCount(new LambdaQueryWrapperX<CmsSensitiveWordDO>()
                .eq(CmsSensitiveWordDO::getWord, word)
                .ne(IdUtils.validate(id), CmsSensitiveWordDO::getId, id));
        if (count > 0) {
            throw exception(SENSITIVE_WORD_WORD_EXISTS, word);
        }
    }

    @Override
    public CmsSensitiveWordDO getSensitiveWord(Long id) {
        CmsSensitiveWordDO wordDO = sensitiveWordMapper.selectById(id);
        if(wordDO == null){
            throw exception(SENSITIVE_WORD_NOT_EXISTS);
        }
        return wordDO;
    }

    @Override
    public PageResult<CmsSensitiveWordDO> getSensitiveWordPage(CmsSensitiveWordPageReqVO pageReqVO) {
        return sensitiveWordMapper.selectPage(pageReqVO);
    }

    @Override
    public Set<String> check(String text) {
        return processor.listWords(text);
    }

    @Override
    public String replaceSensitiveWords(String text, String replacement) {
        if (StringUtils.isBlank(text)) {
            return text;
        }
        if (StringUtils.isBlank(replacement)) {
            replacement = WordConstants.SENSITIVE_WORD_REPLACEMENT;
        }
        return this.processor.replace(text, SensitiveWordProcessor.MatchType.MAX, SensitiveWordProcessor.ReplaceType.WORD, replacement);
    }

    @Override
    @TenantIgnore
    public List<CmsSensitiveWordDO> getAllSensitiveWords() {
        return sensitiveWordMapper.selectList();
    }

}