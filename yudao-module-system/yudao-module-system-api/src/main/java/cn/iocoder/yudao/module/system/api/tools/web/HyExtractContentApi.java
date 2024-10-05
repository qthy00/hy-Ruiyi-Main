package cn.iocoder.yudao.module.system.api.tools.web;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 15:38
 **/
public interface HyExtractContentApi {

    /**
     * 提取源码部分
     *
     * @param source         网页源码
     * @param startPattern   起始标志，包含(*)表示模糊匹配
     * @param endPattern     结束标志，包含(*)表示模糊匹配
     * @return 匹配到的内容，如果没有找到则返回 null
     */
    String extractContent(String source, String startPattern, String endPattern);
}
