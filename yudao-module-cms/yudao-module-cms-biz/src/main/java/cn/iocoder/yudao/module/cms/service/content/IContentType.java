package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;

import java.io.InputStream;
import java.util.List;

/**
 * @author Lilia
 * @Description 内容类型
 * @date 2025/2/26 18:11
 **/
public interface IContentType extends Comparable<IContentType> {
    /**
     * Bean名称前缀
     */
    String BEAN_NAME_PREFIX = "ContentType_";

    /**
     * 内容类型唯一标识ID
     */
    String getId();

    /**
     * 内容类型名称
     */
    String getName();

    /**
     * 图标
     */
    default String getIcon() {
        return null;
    }

    /**
     * 内容扩展详情编辑组件
     */
    String getComponent();

    /**
     * 显示顺序
     */
    default int getOrder() {
        return 0;
    }

    @Override
    default int compareTo(IContentType o) {
        return this.getOrder() - o.getOrder();
    }

    IContent<?> newContent();

    /**
     * 加载内容数据，根据cmsContent.contentId拉取内容扩展表数据
     *
     * @param xContent
     */
    IContent<?> loadContent(CmsContentDO xContent);
    List<IContent<?>> loadContentList(List<CmsContentDO> xContentList, AdminUserRespDTO operator);
    /**
     * 从输入流读取内容数据
     *
     * @param is 输入流
     */
    IContent<?> readFrom(InputStream is);

    /**
     * 初始化内容编辑页面数据
     *
     * @param catalogId 栏目ID
     * @param contentId 内容ID
     */
    ContentVO initEditor(Long catalogId, Long contentId);

    /**
     * 恢复内容扩展实体备份表数据
     *
     * @param backupContent 备份内容
     */
    default void recover(BCmsContent backupContent) {

    }

    /**
     * 删除内容扩展实体备份表数据
     *
     * @param contentId 内容ID
     */
    default void deleteBackups(Long contentId) {

    }

    /**
     * 批量删除内容扩展实体数据
     *
     * @param contentEntities 内容实体列表
     */
    default void deleteBatch(List<IContent<?>> contentEntities) {

    }
}
