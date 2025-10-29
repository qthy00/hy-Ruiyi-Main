package cn.iocoder.yudao.module.cms.utils;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import org.jsoup.Jsoup;

import java.util.List;

/**
 * @author Lilia
 * @Description 题库 工具类
 * @date 2025/10/29 16:48
 **/
public class QBankUtils {

    /**
     * 生成内容标题（提取重复逻辑）
     */
    public static String generateContentTitle(List<CmsQuestionDO> questionList) {
        if (CollUtil.isEmpty(questionList)) {
            return null;
        }
        String rawTitle;
        CmsQuestionDO question = questionList.getFirst();
        if (CmsQuestionPatternEnum.COMPOSITE.getCode().equals(question.getType())) {
            // 多题场景：取题目的父题
            rawTitle = Jsoup.parse(question.getParentQuestion()).text();
        } else {
            // 单题场景：取题目内容
            rawTitle = Jsoup.parse(question.getContent()).text();
        }
        return StrUtils.truncate(rawTitle);
    }
}
