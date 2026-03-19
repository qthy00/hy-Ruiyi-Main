package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.file.HyMd5_;
import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourcePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourcePreviewRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.CmsResourceSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.ResourceUploadReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.resource.FileAttribute;
import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageTypeProperty;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.ResourceUtils;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Matcher;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * CMS资源 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsResourceServiceImpl implements CmsResourceService {


    private final CmsResourceMapper resourceMapper;

    private final CmsSiteService siteService;

    private final FileService fileService;

    private final List<CmsResourceStat> resourceStats;

    /**
     * 上传资源
     */
    @Override
    public CmsResourceDO addResource(ResourceUploadReqVO reqVO) throws IOException, NoSuchAlgorithmException {

        String suffix = FileExUtils.getExtension(Objects.requireNonNull(reqVO.getFile().getOriginalFilename()));
        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }
        // 再次校验文件类型是否允许
        if (!resourceType.checkMineType(reqVO.getFile())) {
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }
        byte[] bytes = reqVO.getFile().getBytes();
        String md5 = HyMd5_.getMd5(bytes);

        CmsResourceDO resource = getResourceByMd5(md5);
        if(resource != null) {
            if(resource.getProperties() == null ){
                resource = resourceType.syncProcess(resource);
            }
            return resource;
        }

        resource = new CmsResourceDO();
        resource.setId(IdUtils.getSnowflakeId());
        resource.setSiteId(reqVO.getSiteId());
        resource.setResourceType(resourceType.getId());
        resource.setName(StringUtils.isEmpty(reqVO.getName()) ? reqVO.getFile().getOriginalFilename() : reqVO.getName());
        resource.setSuffix(suffix);
        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());
        resource.setRemark(reqVO.getRemark());

        CmsSiteDO site = siteService.getSite(reqVO.getSiteId());
        // 处理资源
        this.processResource(resource, site, bytes);
        resourceMapper.insert(resource);
        // 默认缩略图处理
        if(Boolean.FALSE.equals(reqVO.getIsAsync())){
            resource = resourceType.syncProcess(resource);
        }else{
            resourceType.asyncProcess(resource);
        }
        return resource;
    }

    private CmsResourceDO getResourceByMd5(String md5) {
        CmsResourceDO resource = resourceMapper.getResourceByMd5(md5);
        if(resource != null && resource.getDeleted()) {
            resource.setDeleted(false);
            resourceMapper.updateById(resource);
        }
        return resource;
    }


    @Override
    public void createResource(CmsResourceDO createReqVO) {
        resourceMapper.insert(createReqVO);
    }



    @Override
    public void updateResource(CmsResourceSaveReqVO updateReqVO) {
        // 校验存在
        validateResourceExists(updateReqVO.getId());
        // 更新
        CmsResourceDO updateObj = BeanUtils.toBean(updateReqVO, CmsResourceDO.class);
        resourceMapper.updateById(updateObj);
    }

    @Override
    public void deleteResource(List<Long> ids, Long siteId) {
        this.resourceMapper.deleteByIds(ids);
    }

    private void validateResourceExists(Long id) {
        if (resourceMapper.selectById(id) == null) {
            throw exception(RESOURCE_NOT_EXISTS);
        }
    }

    @Override
    public CmsResourceDO getResource(Long id) {
        return resourceMapper.selectById(id);
    }

    @Override
    public PageResult<CmsResourceDO> getResourcePage(CmsResourcePageReqVO pageReqVO) {
        return resourceMapper.selectPage(pageReqVO);
    }

    @Override
    public CmsResourceDO downloadImageFromUrl(String url, CmsSiteDO site) throws Exception {
        if (!ServletUtils.isHttpUrl(url)) {
            throw exception(CMS_RESOURCE_INVALID_REQUEST_ARG,"url");
        }

        Long configId = FileStorageTypeProperty.getValue(site.getConfigProps());
        if(!IdUtils.validate(configId)){
            throw exception(CMS_RESOURCE_FILE_STORAGE_TYPE_NOT_EXISTS);
        }
        Map<String, String> map = ResourceUtils.getDomainPath(configId);
        if (!map.isEmpty() && map.containsKey("domain")) {
            String domain = map.get("domain");
            if(url.contains(domain)){
                CmsResourceDO resourceDO = resourceMapper.selectOne(CmsResourceDO::getPath, url);
                if(resourceDO != null){
                    return resourceDO;
                }
            }
        }

        String suffix = FileExUtils.getImageSuffix(url);
        IResourceType resourceType = ContentCoreUtils.getResourceType(ResourceType_Image.ID);
        if (!resourceType.check(suffix)) {
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);  // 不支持的图片格式
        }

        // 下载图片
        byte[] imageBytes = HttpUtils.syncDownload(url, true);
        if(imageBytes == null){
            throw exception(CMS_RESOURCE_REQUEST_FAILED,url);
        }

        String md5 = HyMd5_.getMd5(imageBytes);
        String fileName = md5 + StrUtils.DOT + suffix;

        CmsResourceDO resource = new CmsResourceDO();
        resource.setId(IdUtils.getSnowflakeId());
        resource.setSiteId(site.getId());
        resource.setResourceType(resourceType.getId());
        resource.setName(fileName);
        resource.setSourceUrl(url);
        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());
        resource.setSuffix(suffix);
        // 处理资源
        this.processResource(resource, site, imageBytes);
        this.resourceMapper.insert(resource);
        // 默认缩略图处理
        resourceType.asyncProcess(resource);
        return resource;
    }


    /**
     * 解析html中的图片标签，如果是远程地址图片则下载到资源库中并将图片标签的src替换为资源内部链接
     *
     * @param html HTML文本
     * @param site 所属站点
     */
    @Override
    public String downloadRemoteImages(String html, CmsSiteDO site) {
        if (StringUtils.isBlank(html)) {
            return html;
        }
        Matcher matcher = ResourceUtils.ImgHtmlTagPattern.matcher(html);
        int lastEndIndex = 0;
        StringBuilder sb = new StringBuilder();
        while (matcher.find(lastEndIndex)) {
            int s = matcher.start();
            sb.append(html, lastEndIndex, s);

            String imgTag = matcher.group();
            String src = matcher.group(1);
            try {
                if (ImageUtils.isBase64Image(src)) {
                    // base64图片保存到资源库
                    CmsResourceDO resource = addBase64Image(site, src);
                    if (Objects.nonNull(resource)) {
                        imgTag = imgTag.replaceFirst("data:image/([^'\"]+)", src);
                    }
                } else if (ServletUtils.isHttpUrl(src)) {
                    // 非iurl的http链接则下载图片
                    CmsResourceDO resource = downloadImageFromUrl(src, site);
                    if (Objects.nonNull(resource)) {
                        imgTag = StrUtils.replaceEx(imgTag, src, resource.getPath());
                    }
                }
            } catch (Exception e1) {
                String imgSrc = (src.startsWith("data:image/") ? "base64Img" : src);
                log.warn("Save image failed: {}", imgSrc);
                AsyncTaskManager.addErrMessage("Download remote image failed: " + imgSrc);
            }
            sb.append(imgTag);
            lastEndIndex = matcher.end();
        }
        sb.append(html.substring(lastEndIndex));
        return sb.toString();
    }

    @Override
    public String getArticleFirstImage(String html, CmsSiteDO site) {
        if (StringUtils.isBlank(html)) {
            return null;
        }
        Matcher matcher = ResourceUtils.ImgHtmlTagPattern.matcher(html);
        if (!matcher.find()) {
            // 没有匹配到任何图片
            return null;
        }

        String src = matcher.group(1);

        try {
            if (ImageUtils.isBase64Image(src)) {
                // base64 图片保存
                CmsResourceDO resource = addBase64Image(site, src);
                if (resource != null) {
                    return resource.getPath();
                }
            } else if (ServletUtils.isHttpUrl(src)) {
                // 下载外链图片
                CmsResourceDO resource = downloadImageFromUrl(src, site);
                return resource.getPath();
            }
        } catch (Exception e) {
            String imgSrc = src.startsWith("data:image/") ? "base64Img" : src;
            log.warn("Save image failed: {}", imgSrc);
        }

       return null;
    }

    @Override
    public CmsResourceDO addBase64Image(CmsSiteDO site, String base64Data) throws IOException {
        if (StringUtils.isBlank(base64Data) || !ImageUtils.isBase64Image(base64Data)) {
            return null;
        }
        int slashIndex = base64Data.indexOf('/');
        int semicolonIndex = base64Data.indexOf(';');
        if (slashIndex < 0 || semicolonIndex < 0 || semicolonIndex <= slashIndex) {
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, "Invalid base64 header");
        }
        String suffix = base64Data.substring(slashIndex + 1, semicolonIndex);

        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null || !"image".equals(resourceType.getId())){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }

        // 获取 base64 部分并解码
        String base64Str = StringUtils.substringAfter(base64Data, ",");
        if (StringUtils.isBlank(base64Str)) {
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, "Missing base64 data");
        }

        byte[] imageBytes = Base64.getDecoder().decode(base64Str);
        // 优先查 MD5，避免重复保存
        try{
            String md5 = HyMd5_.getMd5(imageBytes);
            CmsResourceDO existing = getResourceByMd5(md5);
            if (existing != null) {
                return existing;
            }
        }catch (Exception e){
            log.warn("[Base64Image] 获取 MD5 异常，继续处理为新资源", e);
        }

        CmsResourceDO resource = new CmsResourceDO()
                .setId(IdUtils.getSnowflakeId())
                .setSiteId(site.getId())
                .setResourceType(resourceType.getId())
                .setSuffix(suffix)
                .setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setName("base64_" + System.currentTimeMillis() + StrUtils.DOT + suffix);

        this.processResource(resource, site, imageBytes);
        this.resourceMapper.insert(resource);
        // 默认缩略图处理
        resourceType.asyncProcess(resource);
        return resource;
    }

    @Override
    public void processResource(CmsResourceDO resource,  CmsSiteDO site, byte[] bytes) {
        resource.setWidth(0);
        resource.setHeight(0);
        // 读取存储配置
        Long configId = FileStorageTypeProperty.getValue(site.getConfigProps());
        if(!IdUtils.validate(configId)){
            throw exception(CMS_RESOURCE_FILE_STORAGE_TYPE_NOT_EXISTS);
        }
        FileMgrDO file = fileService.addFile(resource.getName(), bytes, "cms", configId);
        // 设置资源参数
        resource.setPath(file.getUrl());
        resource.setConfigId(configId);
        resource.setIdentifier(file.getMd5());
        resource.setFileSize(Long.valueOf(file.getSize()));
        resource.setFileId(file.getId());
    }

    @Override
    public void downloadResource(CmsResourceDO resource, HttpServletResponse response) throws Exception {
        CmsSiteDO site = this.siteService.getSite(resource.getSiteId());
        Long configId = FileStorageTypeProperty.getValue(site.getConfigProps());
        if(!IdUtils.validate(configId)){
            throw exception(CMS_RESOURCE_FILE_STORAGE_TYPE_NOT_EXISTS);
        }
        InputStream is = fileService.getFileStream(configId, resource.getPath());
        try {
            IOUtils.copy(is, response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



    @Override
    public CmsResourceDO addImageFromFile(CmsSiteDO site, File imageFile) throws IOException, NoSuchAlgorithmException {
        if (Objects.isNull(imageFile) || !imageFile.exists()) {
            return null;
        }
        String suffix = FileExUtils.getExtension(imageFile.getName());
        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }

        byte[] bytes = FileUtils.readFileToByteArray(imageFile);
        String md5 = HyMd5_.getMd5(bytes);

        CmsResourceDO resource = getResourceByMd5(md5);
        if(resource != null) {
            if(resource.getProperties() == null ){
                resource = resourceType.syncProcess(resource);
            }
            return resource;
        }
        resource = new CmsResourceDO();
        resource.setId(IdUtils.getSnowflakeId());
        resource.setSiteId(site.getId());
        resource.setResourceType(resourceType.getId());
        resource.setName(resource.getId().toString() + "." + suffix);
        resource.setSuffix(suffix);
        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());

        this.processResource(resource, site, bytes);
        this.resourceMapper.insert(resource);
        // 默认缩略图处理
        resourceType.asyncProcess(resource);
        return resource;
    }

    @Override
    public String getResourceLink(CmsResourceDO resource, String publishPipeCode, boolean isPreview) {
        CmsSiteDO site = this.siteService.getSite(resource.getSiteId());
        String prefix = ResourceUtils.getResourcePrefix(resource.getStorageType(), site, publishPipeCode, isPreview);
        return prefix + resource.getPath();
    }

    @Override
    public PageResult<CmsResourceDO> selectPageByQuery(PageParam param, LambdaQueryWrapper<CmsResourceDO> q) {
        return resourceMapper.selectPage(param, q);
    }

    @Override
    public Long selectCountBySiteId(Long siteId) {
        return resourceMapper.selectCount(CmsResourceDO::getSiteId, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsResourceDO> wrapper) {
        resourceMapper.delete(wrapper);
    }



    @Override
    public CmsResourcePreviewRespVO previewResourceByImg(FileAttribute attribute, String page) {
        IResourceType resourceType = attribute.getType();

        Map<String, Object> result = resourceType.filePreviewHandle(attribute, page);
        Object object = result.get("images");
        List<String> retrievedList = null;
        if (object instanceof List<?>) {
            retrievedList = (List<String>) object;
        }
        return new CmsResourcePreviewRespVO()
                .setImages(retrievedList)
                .setTotalPages((Integer) result.getOrDefault("totalPages", 0));
    }



    /**
     * 统计资源引用
     */
    public void statResourceUsage(Long siteId) throws InterruptedException {
        Map<Long, Long> quotedResources = new HashMap<>();
        for (CmsResourceStat resourceStat : this.resourceStats) {
            resourceStat.statQuotedResource(siteId, quotedResources);
        }
    }

}