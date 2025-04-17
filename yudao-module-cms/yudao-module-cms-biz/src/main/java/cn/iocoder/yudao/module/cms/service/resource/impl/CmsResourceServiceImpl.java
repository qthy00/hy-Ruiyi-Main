package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageArgsProperty;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import cn.iocoder.yudao.module.infra.framework.file.core.client.FileClient;
import cn.iocoder.yudao.module.infra.service.file.FileConfigService;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Resource;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageTypeProperty;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.IResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.infra.api.tools.ryption.HyMd5Api;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    private final HyMd5Api hyMd5Api;

    private final List<CmsResourceStat> resourceStats;

    /**
     * 上传资源
     */
    @Override
    public CmsResourceDO addResource(ResourceUploadReqVO reqVO) throws IOException, NoSuchAlgorithmException {

        String suffix = FileExUtils.getExtension(Objects.requireNonNull(reqVO.getFile().getOriginalFilename()));
        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE,suffix);
        }
        byte[] bytes = reqVO.getFile().getBytes();
        String md5 = hyMd5Api.getMd5(bytes);

        CmsResourceDO resource = getResourceByMd5(md5);
        if(resource != null && resource.getDeleted()) {
            resource.setDeleted(false);
            resourceMapper.updateById(resource);
        }else if(resource != null) {
            return resource;
        }

        resource = new CmsResourceDO();
        resource.setId(IdUtils.getSnowflakeId());
        resource.setSiteId(reqVO.getSiteId());
        resource.setResourceType(resourceType.getId());
        resource.setName(StringUtils.isEmpty(reqVO.getName()) ? reqVO.getFile().getOriginalFilename() : reqVO.getName());
        resource.setSuffix(suffix);

        CmsSiteDO site = siteService.getSite(reqVO.getSiteId());

        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());
        resource.setRemark(reqVO.getRemark());
        // 处理资源
        this.processResource(resource, resourceType, site, bytes);
        resourceMapper.insert(resource);
        return resource;
    }

    private CmsResourceDO getResourceByMd5(String md5) {
        return resourceMapper.getResourceByMd5(md5);
    }

    @Override
    public CmsResourceDO createResource(CmsResourceSaveReqVO createReqVO) {
        // 插入
        CmsResourceDO resource = BeanUtils.toBean(createReqVO, CmsResourceDO.class);
        resourceMapper.insert(resource);
        // 返回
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

        String md5 = hyMd5Api.getMd5(imageBytes);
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
        this.processResource(resource, resourceType, site, imageBytes);
        this.resourceMapper.insert(resource);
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
                if (StringUtils.startsWithIgnoreCase(src, "data:image/")) {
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
                String imgSrc = (src.startsWith("data:image/") ? src.substring(0, 20) : src);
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
    public CmsResourceDO addBase64Image(CmsSiteDO site, String base64Data) throws IOException {
        if (!base64Data.startsWith("data:image/")) {
            return null;
        }
        String suffix = base64Data.substring(11, base64Data.indexOf(";"));

        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }

        CmsResourceDO resource = new CmsResourceDO();
        resource.setSiteId(site.getId());
        resource.setResourceType(resourceType.getId());
        resource.setName("base64_" + resource.getId());
        resource.setSuffix(suffix);

        String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
        String fileName = resource.getId() + StrUtils.DOT + suffix;
        String dir = resourceType.getUploadPath()
                + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StrUtils.SLASH;
        FileExUtils.mkdirs(siteResourceRoot + dir);

        resource.setPath(dir + fileName);
        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());

        String base64Str = StringUtils.substringAfter(base64Data, ",");
        byte[] imageBytes = Base64.getDecoder().decode(base64Str);
        this.processResource(resource, resourceType, site, imageBytes);
        this.resourceMapper.insert(resource);
        return resource;
    }

    @Override
    public void processResource(CmsResourceDO resource, IResourceType resourceType, CmsSiteDO site, byte[] bytes) throws IOException {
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
        // 默认缩略图处理
        resourceType.asyncProcess(resource);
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
    public CmsResourceDO addImageFromFile(CmsSiteDO site, File imageFile) throws IOException {
        if (Objects.isNull(imageFile) || !imageFile.exists()) {
            return null;
        }
        String suffix = FileExUtils.getExtension(imageFile.getName());
        IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
        if(resourceType == null){
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);
        }
        CmsResourceDO resource = new CmsResourceDO();
        resource.setSiteId(site.getId());
        resource.setResourceType(resourceType.getId());
        resource.setName(resource.getId().toString() + "." + suffix);
        resource.setSuffix(suffix);

        String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
        String fileName = resource.getId() + StrUtils.DOT + suffix;
        String dir = resourceType.getUploadPath()
                + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StrUtils.SLASH;
        FileExUtils.mkdirs(siteResourceRoot + dir);

        resource.setPath(dir + fileName);
        resource.setStatus(CommonStatusEnum.ENABLE.getStatus());

        byte[] bytes = FileUtils.readFileToByteArray(imageFile);
        this.processResource(resource, resourceType, site, bytes);
        this.resourceMapper.insert(resource);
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