package cn.iocoder.yudao.module.cms.service.publishPipe;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.config.CmsConfig;
import cn.iocoder.yudao.module.cms.fixed.config.TemplateSuffix;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.redis.CmsSiteDAO;
import cn.iocoder.yudao.module.cms.enums.CmsCoreConstants;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableSiteDeleteBackupProperty;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.framework.common.util.io.FileExUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.publishPipe.CmsPublishPipeMapper;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 发布通道 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
public class CmsPublishPipeServiceImpl implements CmsPublishPipeService {

    @Resource
    private CmsPublishPipeMapper publishPipeMapper;

    @Resource
    private CmsSiteService siteService;

    @Resource
    private CmsSiteDAO siteDAO;

    @Resource
    private List<CmsPublishPipeProp> publishPipeProps;


    /**
     * 站点首页模板初始默认内容
     */
    private static final String DEFAULT_INDEX_TEMPLATE_CONTENT = """
			<html>
				<head>
					<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
					<title>${Site.name}</title>
				</head>
				<body>
					<h1>${Site.name}</h1>
					<h3>${Site.createTime!}</h3>
				</body>
			</html>
			""";




    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPublishPipe(CmsPublishPipeSaveReqVO createReqVO) throws IOException {
        // 创建发布通道目录
        CmsSiteDO site = siteService.getSite(createReqVO.getSiteId());
        validateCodeUnique(createReqVO.getCode(), createReqVO.getSiteId(), createReqVO.getId());

        // 插入
        CmsPublishPipeDO publishPipe = BeanUtils.toBean(createReqVO, CmsPublishPipeDO.class);
        publishPipeMapper.insert(publishPipe);

        String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
        FileExUtils.mkdirs(siteRoot + "js"); // js文件目录
        FileExUtils.mkdirs(siteRoot + "css"); // css文件目录
        FileExUtils.mkdirs(siteRoot + "images"); // 图片资源目录
        FileExUtils.mkdirs(siteRoot + "include"); // 区块文件目录
        FileExUtils.mkdirs(siteRoot + "html"); // 静态文件目录
        FileExUtils.mkdirs(siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY); // 模板文件目录
        // 默认首页模板
        site.getPublishPipeProps(publishPipe.getCode())
                .put(PublishPipeProp_IndexTemplate.KEY, "index" + TemplateSuffix.getValue());
        //site.setPublishPipeProps(publishPipe.getCode(), PublishPipeProp_IndexTemplate.KEY, "index" + TemplateSuffix.getValue());
        siteService.updateById(site);
        siteDAO.delete(site.getId());

        String indexTemplateFilePath = siteRoot + CmsCoreConstants.TEMPLATE_DIRECTORY
                + site.getIndexTemplate(publishPipe.getCode());
        File indexTemplateFile = new File(indexTemplateFilePath);
        if (!indexTemplateFile.exists()) {
            FileUtils.writeStringToFile(indexTemplateFile, DEFAULT_INDEX_TEMPLATE_CONTENT, StandardCharsets.UTF_8);
        }

        // 返回
        return publishPipe.getId();
    }

    @Override
    public void createPublishPipe(CmsPublishPipeDO createReqVO) {
        try {
            createPublishPipe(BeanUtils.toBean(createReqVO, CmsPublishPipeSaveReqVO.class));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void updatePublishPipe(CmsPublishPipeSaveReqVO updateReqVO) {
        // 校验存在
        validateCodeUnique(updateReqVO.getCode(), updateReqVO.getSiteId(), updateReqVO.getId());
        validatePublishPipeExists(updateReqVO.getId());
        // 更新
        CmsPublishPipeDO updateObj = BeanUtils.toBean(updateReqVO, CmsPublishPipeDO.class);
        publishPipeMapper.updateById(updateObj);
    }

    @Override
    public void deletePublishPipe(Long id) {
        // 校验存在
        validatePublishPipeExists(id);
        // 删除
        publishPipeMapper.deleteById(id);
    }

    private void validateCodeUnique(String code, Long siteId, Long id) {
        if (publishPipeMapper.selectCount(new LambdaQueryWrapperX<CmsPublishPipeDO>()
                .eq(CmsPublishPipeDO::getCode, code)
                .eq(CmsPublishPipeDO::getSiteId, siteId)
                .eqIfPresent(CmsPublishPipeDO::getId, id)) > 0) {
            throw exception(PUBLISH_PIPE_CODE_EXISTS);
        }
    }

    private void validatePublishPipeExists(Long id) {
        if (publishPipeMapper.selectById(id) == null) {
            throw exception(PUBLISH_PIPE_NOT_EXISTS);
        }
    }



    @Override
    public CmsPublishPipeDO getPublishPipe(Long id) {
        return publishPipeMapper.selectById(id);
    }

    @Override
    public PageResult<CmsPublishPipeDO> getPublishPipePage(CmsPublishPipePageReqVO pageReqVO) {
        return publishPipeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsPublishPipeDO> getPublishPipeList(Long siteId) {
        return publishPipeMapper.selectList(siteId, CommonStatusEnum.ENABLE.getStatus());
    }

    @Override
    public List<CmsPublishPipePropVO> getPublishPipeProps(Long siteId,
                                                          CmsPublishPipeProp.PublishPipePropUseType useType,
                                                          Map<String, Map<String, Object>> props) {
        List<CmsPublishPipeProp> list = publishPipeProps.stream()
                .filter(p -> p.getUseTypes().contains(useType))
                .toList();


        return getPublishPipeList(siteId).stream().map(pp -> {
            CmsPublishPipePropVO prop = CmsPublishPipePropVO.newInstance(pp.getCode(), pp.getName(),
                    Objects.isNull(props) ? null : props.get(pp.getCode()));

            list.forEach(p -> {
                if (!prop.getProps().containsKey(p.getKey())) {
                    prop.getProps().put(p.getKey(), p.getDefaultValue());
                }
            });
            return prop;
        }).toList();
    }

    @Override
    public List<CmsPublishPipePropVO> getPublishPipePropsInfo(Long siteId,
                                                              CmsPublishPipeProp.PublishPipePropUseType useType) {
        List<CmsPublishPipeProp> list = publishPipeProps.stream()
                .filter(p -> p.getUseTypes().contains(useType))
                .toList();

        return getPublishPipeList(siteId).stream().map(pp -> {
            CmsPublishPipePropVO prop = CmsPublishPipePropVO.newInstance(pp.getCode(), pp.getName(), null);

            list.forEach(p -> {
                prop.getProps().put(p.getKey(), p.getDefaultValue());
            });
            return prop;
        }).toList();
    }

    @Override
    public List<CmsPublishPipeDO> getAllPublishPipes(Long siteId) {
        return publishPipeMapper.selectList(siteId, null);
    }

    @Override
    public String getPublishPipePropValue(String propKey, String publishPipeCode, Map<String, Map<String, Object>> props) {
        String value;
        if (props != null) {
            value = MapUtils.getString(props.get(publishPipeCode), propKey);
            if (StringUtils.isNotEmpty(value)) {
                return value;
            }
        }
        Optional<CmsPublishPipeProp> opt = this.publishPipeProps.stream()
                .filter(p -> p.getKey().equals(propKey)).findFirst();
        if (opt.isPresent()) {
            return opt.get().getDefaultValue();
        } else {
            log.warn("Unknown publish pipe prop: {}", propKey);
        }
        return null;
    }

    @Override
    public List<CmsPublishPipeDO> selectListBySiteId(Long siteId) {
        return publishPipeMapper.selectList(CmsPublishPipeDO::getSiteId,siteId);
    }

    @Override
    public void deletePublishPipeBySite(CmsSiteDO site) {
        List<CmsPublishPipeDO> publishPipes = publishPipeMapper.selectList(CmsPublishPipeDO::getSiteId, site.getId());
        for (CmsPublishPipeDO pipe : publishPipes) {
            publishPipeMapper.deleteById(pipe.getId());
            this.onPublishPipeDelete(pipe, site);
        }
    }

    @Override
    public String getPublishPipeName(String publishPipeCode, Long siteId) {
        CmsPublishPipeDO pipeDO = publishPipeMapper.selectOne(CmsPublishPipeDO::getCode, publishPipeCode, CmsPublishPipeDO::getSiteId, siteId);
        return pipeDO.getName();
    }

    private void onPublishPipeDelete(CmsPublishPipeDO pipe, CmsSiteDO site) {
        if (!EnableSiteDeleteBackupProperty.getValue(site.getConfigProps())) {
            return;
        }
        // 删除发布通道目录，实际备份目录
        String siteRoot = SiteUtils.getSiteRoot(site, pipe.getCode());
        String bakDir = CmsConfig.getResourceRoot() + site.getPath() + "_" + pipe.getCode() + "_bak_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        File siteRootFile = new File(siteRoot);
        if (siteRootFile.exists()) {
            try {
                FileUtils.moveDirectory(siteRootFile, new File(bakDir));
            } catch (IOException e) {
                log.error("Move directory {} to {} failed.", siteRootFile, bakDir);
            }
        }
    }


}