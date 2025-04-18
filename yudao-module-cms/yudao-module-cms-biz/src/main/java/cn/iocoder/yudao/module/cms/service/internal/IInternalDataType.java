package cn.iocoder.yudao.module.cms.service.internal;

import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author Lilia
 * @Description 内部数据类型
 * @date 2025/2/17 22:35
 **/
public interface IInternalDataType {
    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "InternalDataType_";

    /**
     * 获取内部数据预览地址
     * 预览路径规则：cms/preview/{内部数据类型}/{数据id}?pp={发布通道编码}&pi={页码}
     *
     * @param type 内部数据类型
     * @param id 数据ID
     * @param publishPipeCode 发布通道编码
     * @param pageIndex 页码
     * @return 预览地址
     */
    static String getPreviewPath(String type, Long id, String publishPipeCode, int pageIndex) {
        String path = "cms/preview/" + type + "/" + id + "?pp=" + publishPipeCode;
        if (pageIndex > 1) {
            path += "&pi=" + pageIndex;
        }
        return TemplateUtils.appendTokenParameter(path);
    }

    static String getPreviewPath(String type, Long id, String publishPipeCode) {
        return getPreviewPath(type, id, publishPipeCode, 1);
    }

    /**
     * 获取内部数据动态浏览地址
     * 动态路径规则：cms/view/{内部数据类型}/{数据id}?pp={发布通道编码}&pi={页码}
     *
     * @param type 内部数据类型
     * @param id 数据ID
     * @param publishPipeCode 发布通道编码
     * @param pageIndex 页码
     * @return 动态浏览地址
     */
    static String getViewPath(String type, Long id, String publishPipeCode, int pageIndex) {
        String path = "cms/view/" + type + "/" + id + "?pp=" + publishPipeCode;
        if (pageIndex > 1) {
            path += "&pi=" + pageIndex;
        }
        return path;
    }

    static String getViewPath(String type, Long id, String publishPipeCode) {
        return getViewPath(type, id, publishPipeCode, 1);
    }

    /**
     * 类型ID
     */
    String getId();

    /**
     * 获取模板解析页面内容
     */
    default String getPageData(RequestData requestData) throws Exception {
        return StringUtils.EMPTY;
    }

    /**
     * 访问链接
     *
     * @param internalUrl 内部连接对象
     * @param pageIndex 页码
     * @param publishPipeCode 发布通道编码
     * @param preview 是否预览模式
     */
    default String getLink(InternalURL internalUrl, int pageIndex, String publishPipeCode, boolean preview) {
        return StringUtils.EMPTY;
    }

    default boolean isLinkData(Long id) {
        return false;
    }

    @Getter
    @Setter
    class RequestData {

        /**
         * 数据ID
         */
        Long dataId;

        /**
         * 分页标识
         */
        int pageIndex;

        /**
         * 发布通道编码
         */
        String publishPipeCode;

        /**
         * 是否预览模式
         */
        boolean preview;

        /**
         * 其他扩展参数
         */
        Map<String, String> params;

        public RequestData(Long dataId, Integer pageIndex, String publishPipeCode, boolean preview, Map<String, String> params) {
            this.dataId = dataId;
            this.pageIndex = pageIndex;
            this.publishPipeCode = publishPipeCode;
            this.preview = preview;
            this.params = params;
        }
    }
}
