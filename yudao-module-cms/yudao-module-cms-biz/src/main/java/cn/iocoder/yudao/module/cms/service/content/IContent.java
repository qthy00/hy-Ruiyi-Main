package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.enums.SysConstants;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author Lilia
 * @Description 内容抽象接口
 * @date 2025/2/26 18:13
 **/
public interface IContent<T> {



    /**
     * 获取站点ID
     */
    Long getSiteId();
    /**
     * 获取操作人信息
     */
    AdminUserRespDTO getOperator();
    /**
     * 设置操作人信息
     */
    void setOperator(AdminUserRespDTO operator);

    /**
     * 获取操作人用户名
     */
    default String getOperatorUName() {
        if (Objects.nonNull(getOperator())) {
            return getOperator().getUsername();
        } else {
            return SysConstants.SYS_OPERATOR;
        }
    }
    /**
     * 获取所属站点
     */
    CmsSiteDO getSite();

    /**
     * 获取栏目ID
     */
    Set<Long> getCatalogIds();
    /**
     * 获取栏目信息
     */
    List<CmsColumnDO> getCatalogs();
    /**
     * 获取内容类型
     */
    String getContentType();

    /**
     * 获取内容Entity
     */
    CmsContentDO getContentEntity();

    void setContentEntity(CmsContentDO contentEntity);

    /**
     * 获取内容扩展Entity
     */
    T getExtendEntity();

    /**
     * 新建内容
     */
    Long add();

    /**
     * 更新内容信息
     */
    Long save();

    /**
     * 删除内容
     */
    void delete();

    /**
     * 发布内容
     */
    boolean publish();


    /**
     * 复制内容到指定栏目
     *
     * @return
     */
    void copyTo(CmsColumnDO catalog, Integer copyType);

    /**
     * 转移内容到指定栏目
     */
    void moveTo(CmsColumnDO fromCatalog, CmsColumnDO catalog);

    /**
     * 自定义参数，扩展用
     */
    Map<String, Object> getParams();

    /**
     * 设置自定义参数
     */
    void setParams(Map<String, Object> params);

    /**
     * 置顶
     */
    void setTop(LocalDateTime topEndTime);

    /**
     * 取消置顶
     */
    void cancelTop();

    /**
     * 排序
     */
    void sort(Long targetContentId);

    /**
     * 下线
     */
    void offline();

    /**
     * 待发布
     */
    void toPublish();

    /**
     * 归档
     */
    void archive();

    /**
     * 全文检索分词内容
     */
    String getFullText();

    /**
     * 是否有扩展表
     */
    boolean hasExtendEntity();
}
