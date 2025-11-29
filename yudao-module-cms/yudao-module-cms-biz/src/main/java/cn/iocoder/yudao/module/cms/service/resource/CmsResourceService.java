package cn.iocoder.yudao.module.cms.service.resource;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourcePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourcePreviewRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourceSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.ResourceUploadReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * CMS资源 Service 接口
 *
 * @author Lilia
 */
public interface CmsResourceService {

    /**
     * 创建CMS资源
     *
     * @param createReqVO 创建信息
     */
    void createResource(@Valid CmsResourceDO createReqVO);
    CmsResourceDO addResource(@Valid ResourceUploadReqVO uploadReqVO) throws IOException, NoSuchAlgorithmException;

    /**
     * 更新CMS资源
     *
     * @param updateReqVO 更新信息
     */
    void updateResource(@Valid CmsResourceSaveReqVO updateReqVO);

    /**
     * 删除CMS资源
     *
     * @param ids 编号
     */
    void deleteResource(List<Long> ids, Long siteId);

    /**
     * 获得CMS资源
     *
     * @param id 编号
     * @return CMS资源
     */
    CmsResourceDO getResource(Long id);

    /**
     * 获得CMS资源分页
     *
     * @param pageReqVO 分页查询
     * @return CMS资源分页
     */
    PageResult<CmsResourceDO> getResourcePage(CmsResourcePageReqVO pageReqVO);
    /**
     * 下载远程图片
     *
     * @param url 远程图片地址
     * @param site 站点ID
     */
    CmsResourceDO downloadImageFromUrl(String url, CmsSiteDO site) throws Exception;

    /**
     * 解析html中的图片标签，如果是远程地址图片则下载到资源库中并将图片标签的src替换为资源内部链接
     *
     * @param html HTML文本
     * @param site 所属站点
     */
    String downloadRemoteImages(String html, CmsSiteDO site);

    String getArticleFirstImage(String html, CmsSiteDO site);

    CmsResourceDO addBase64Image(CmsSiteDO site, String base64Data) throws IOException;

    /**
     * 添加本地文件到资源库
     *
     * @param site 所属站点
     * @param imageFile 图片文件
     */
    CmsResourceDO addImageFromFile(CmsSiteDO site, File imageFile) throws IOException, NoSuchAlgorithmException;

    /**
     * 获取资源访问路径
     *
     * @param resource 素材信息
     * @param publishPipeCode 发布通道编码
     * @param preview 是否预览模式
     */
    String getResourceLink(CmsResourceDO resource, String publishPipeCode, boolean preview);


    PageResult<CmsResourceDO> selectPageByQuery(PageParam param, LambdaQueryWrapper<CmsResourceDO> q);

    Long selectCountBySiteId(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsResourceDO> wrapper);

    void processResource(CmsResourceDO resource, CmsSiteDO site, byte[] bytes) throws IOException;

    /**
     * 下载资源文件
     */
    void downloadResource(CmsResourceDO resource, HttpServletResponse response) throws Exception;


    CmsResourcePreviewRespVO previewResourceByImg(FileAttribute attribute, String page);
}