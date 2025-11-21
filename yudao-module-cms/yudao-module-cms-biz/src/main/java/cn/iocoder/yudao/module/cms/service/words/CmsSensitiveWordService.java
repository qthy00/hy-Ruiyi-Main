package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsSensitiveWordPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsSensitiveWordSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsSensitiveWordDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Set;

/**
 * 敏感词 Service 接口
 *
 * @author Lilia
 */
public interface CmsSensitiveWordService {

    /**
     * 创建敏感词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSensitiveWord(@Valid CmsSensitiveWordSaveReqVO createReqVO);

    /**
     * 更新敏感词
     *
     * @param updateReqVO 更新信息
     */
    void updateSensitiveWord(@Valid CmsSensitiveWordSaveReqVO updateReqVO);

    /**
     * 删除敏感词
     *
     * @param ids 编号
     */
    void deleteSensitiveWord(List<Long> ids);

    /**
     * 获得敏感词
     *
     * @param id 编号
     * @return 敏感词
     */
    CmsSensitiveWordDO getSensitiveWord(Long id);

    /**
     * 获得敏感词分页
     *
     * @param pageReqVO 分页查询
     * @return 敏感词分页
     */
    PageResult<CmsSensitiveWordDO> getSensitiveWordPage(CmsSensitiveWordPageReqVO pageReqVO);
    /**
     * 查找指定内容中的敏感词
     *
     * @param text
     * @return
     */
    Set<String> check(String text);
    /**
     * 替换敏感词
     *
     * @param text
     * @param replacement
     * @return
     */
    String replaceSensitiveWords(String text, String replacement);

    List<CmsSensitiveWordDO> getAllSensitiveWords();
}