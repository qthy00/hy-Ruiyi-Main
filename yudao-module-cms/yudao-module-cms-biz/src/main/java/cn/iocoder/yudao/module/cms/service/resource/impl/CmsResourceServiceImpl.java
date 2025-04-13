package cn.iocoder.yudao.module.cms.service.resource.impl;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceStat;
import cn.iocoder.yudao.module.cms.utils.ContentCoreUtils;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Resource;
import cn.iocoder.yudao.module.cms.service.property.impl.FileStorageTypeProperty;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceType;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.utils.*;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import cn.iocoder.yudao.module.infra.api.tools.ryption.HyMd5Api;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.resource.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.resource.CmsResourceMapper;

import java.io.File;
import java.io.IOException;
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

    private final FileApi fileApi;

    private final HyMd5Api hyMd5Api;

    private final List<CmsResourceStat> resourceStats;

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
    public void deleteResource(Long id) {
        // 校验存在
        validateResourceExists(id);
        // 删除
        resourceMapper.deleteById(id);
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
    public CmsResourceDO downloadImageFromUrl(String url, long siteId) throws Exception {
        if (!ServletUtils.isHttpUrl(url)) {
            throw exception(CMS_RESOURCE_INVALID_REQUEST_ARG,"url");
        }

        String suffix = FileExUtils.getImageSuffix(url);
        CmsResourceType resourceType = ContentCoreUtils.getResourceType(CmsResourceType_Image.ID);
        if (!resourceType.check(suffix)) {
            throw exception(CMS_RESOURCE_UNSUPPORTED_TYPE, suffix);  // 不支持的图片格式
        }
        CmsSiteDO site = siteService.getSite(siteId);

        // 下载图片
        byte[] imageBytes = HttpUtils.syncDownload(url, true);
        if(imageBytes == null){
            throw exception(CMS_RESOURCE_REQUEST_FAILED,url);
        }

        String md5 = hyMd5Api.getMd5(imageBytes);
        String fileName = md5 + StrUtils.DOT + suffix;
        String dir = resourceType.getUploadPath()
                + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StrUtils.SLASH;


        CmsResourceDO resource = new CmsResourceDO();
        resource.setSiteId(site.getId());
        resource.setResourceType(resourceType.getId());
        resource.setName(fileName);
        resource.setSourceUrl(url);
        resource.setPath(dir + fileName);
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
                } else if (!InternalUrlUtils.isInternalUrl(src) && ServletUtils.isHttpUrl(src)) {
                    // 非iurl的http链接则下载图片
                    CmsResourceDO resource = downloadImageFromUrl(src, site.getId());
                    if (Objects.nonNull(resource)) {
                        imgTag = StrUtils.replaceEx(imgTag, src, resource.getInternalUrl());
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

        CmsResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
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
    public void processResource(CmsResourceDO resource, CmsResourceType resourceType, CmsSiteDO site, byte[] bytes) throws IOException {
        resource.setWidth(0);
        resource.setHeight(0);
        resource.setFileSize((long) bytes.length);
        // 读取存储配置
        String fileStorageType = FileStorageTypeProperty.getValue(site.getConfigProps());

        fileApi.createFile(resource.getName(),null, bytes, "cms");
        // 设置资源参数
        resource.setStorageType(fileStorageType);
        resource.setInternalUrl(InternalDataType_Resource.getInternalUrl(resource));
        // 默认缩略图处理
        resourceType.asyncProcess(resource);
    }

    @Override
    public CmsResourceDO addImageFromFile(CmsSiteDO site, File imageFile) throws IOException {
        if (Objects.isNull(imageFile) || !imageFile.exists()) {
            return null;
        }
        String suffix = FileExUtils.getExtension(imageFile.getName());
        CmsResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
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