package cn.iocoder.yudao.module.cms.dynamic.service;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPagePageReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPageSaveReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.app.AppDynamicPageController;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.mysql.CmsDynamicPageMapper;
import cn.iocoder.yudao.module.cms.service.BtApiService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_AppId;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_AppName;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ErrPageLink;
import cn.iocoder.yudao.module.cms.utils.TemplateUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;

import cn.iocoder.yudao.module.staticize.StaticizeService;
import cn.iocoder.yudao.module.staticize.core.TemplateContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 动态页面 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class CmsDynamicPageServiceImpl implements CmsDynamicPageService, CommandLineRunner {

    
    private final CmsSiteService siteService;

    private final CmsTemplateService templateService;

    private final CmsDynamicPageMapper dynamicPageMapper;

    private final List<RequestMappingHandlerMapping> allRequestMapping;

    private final DynamicPageRequestMappingHandlerMapping dynamicPageRequestMapping;

    private final DynamicPageHelper dynamicPageHelper;

    private final StaticizeService staticizeService;

    private final CmsPublishPipeService publishPipeService;

    private final BtApiService btApiService;

    @Value("${server.port}")
    private String serverPort;

    @Override
    public Long createDynamicPage(CmsDynamicPageSaveReqVO createReqVO) {
        // 插入
        CmsDynamicPageDO dynamicPage = BeanUtils.toBean(createReqVO, CmsDynamicPageDO.class);
        if (createReqVO.getPath().startsWith("/")) {
            dynamicPage.setPath(createReqVO.getPath().substring(1));
        }
        checkDynamicPage(dynamicPage);
        dynamicPage.setId(IdUtils.getSnowflakeId());
        dynamicPageMapper.insert(dynamicPage);

        registerDynamicPageMapping(dynamicPage);

        // 更新nginx配置文件
        updateNginxConfig(dynamicPage.getSiteId());
        // 返回
        return dynamicPage.getId();
    }

    @Override
    public void createDynamicPage(CmsDynamicPageDO createReqVO) {
        dynamicPageMapper.insert(createReqVO);
    }

    @Override
    public void updateDynamicPage(CmsDynamicPageSaveReqVO updateReqVO) {
        // 校验存在
        CmsDynamicPageDO dynamicPage = getDynamicPage(updateReqVO.getId());
        // 更新
        CmsDynamicPageDO updateObj = BeanUtils.toBean(updateReqVO, CmsDynamicPageDO.class);
        if (updateReqVO.getPath().startsWith("/")) {
            updateObj.setPath(updateReqVO.getPath().substring(1));
        }
        checkDynamicPage(updateObj);
        dynamicPageMapper.updateById(updateObj);
        // 路径修改后需要重新注册
        if(!Objects.equals(dynamicPage.getPath(), updateObj.getPath())){
            unregisterDynamicPageMapping(dynamicPage);
            registerDynamicPageMapping(updateObj);
            // 更新nginx配置文件
            updateNginxConfig(dynamicPage.getSiteId());
        }
    }

    @Override
    public void deleteDynamicPage(List<Long> ids) {
        List<CmsDynamicPageDO> list = dynamicPageMapper.selectByIds(ids);
        dynamicPageMapper.deleteByIds(ids);

       list.forEach(dynamicPage -> {
           unregisterDynamicPageMapping(dynamicPage);
           dynamicPageHelper.clearCache(dynamicPage);
       });

    }




    @Override
    public CmsDynamicPageDO getDynamicPage(Long id) {
        CmsDynamicPageDO pageDO = dynamicPageMapper.selectById(id);
        if (pageDO == null) {
            throw exception(DYNAMIC_PAGE_NOT_EXISTS);
        }
        return pageDO;
    }

    @Override
    public PageResult<CmsDynamicPageDO> getDynamicPagePage(CmsDynamicPagePageReqVO pageReqVO) {
        return dynamicPageMapper.selectPage(pageReqVO);
    }

    @Override
    public void generateDynamicPage(String requestURI, Long siteId, String publishPipeCode, Boolean preview,
                                    Map<String, String> parameters, HttpServletResponse response)
            throws IOException {
        response.setCharacterEncoding(Charset.defaultCharset().displayName());
        response.setContentType("text/html; charset=" + Charset.defaultCharset().displayName());

        CmsSiteDO site = siteService.getSite(siteId);
        if (Objects.isNull(site)) {
            catchException("/", response, new RuntimeException("Site not found: " + siteId));
            return;
        }
        String errPageLink = PublishPipeProp_ErrPageLink.getValue(publishPipeCode, site.getPublishPipeProps());
        CmsDynamicPageDO dynamicPage = dynamicPageHelper.getDynamicPageByPath(siteId, requestURI);
        String templatePath = dynamicPage.getTemplates().get(publishPipeCode);
        File templateFile = templateService.findTemplateFile(site, templatePath, publishPipeCode);
        if (Objects.isNull(templateFile)) {
            this.catchException(errPageLink, response, new RuntimeException("Template not found: " + templatePath));
            return;
        }
        long s = System.currentTimeMillis();
        try {
            // 生成动态页面
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, templatePath);
            TemplateContext templateContext = new TemplateContext(templateKey, preview, publishPipeCode);
            // init template data mode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to data mode
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);

            // 动态页面自定义数据
            if (Objects.nonNull(dynamicPage.getInitDataTypes())) {
                for (String initDataType : dynamicPage.getInitDataTypes()) {
                    IDynamicPageInitData initData = dynamicPageHelper.getDynamicPageInitData(initDataType);
                    if (Objects.nonNull(initData)) {
                        initData.initTemplateData(templateContext, parameters);
                    }
                }
            }
            // staticize
            staticizeService.process(templateContext, response.getWriter());
            log.debug("动态模板解析，耗时：{} ms", System.currentTimeMillis() - s);
        } catch (Exception e) {
            this.catchException(errPageLink, response, e);
        }
    }



    private void checkDynamicPage(CmsDynamicPageDO dynamicPage) {
        Long count = dynamicPageMapper.selectCount(new LambdaQueryWrapperX<CmsDynamicPageDO>()
                .and(q -> q
                        .eq(CmsDynamicPageDO::getPath, dynamicPage.getPath())
                        .or().eq(CmsDynamicPageDO::getCode, dynamicPage.getCode()))
                .ne(IdUtils.validate(dynamicPage.getId()), CmsDynamicPageDO::getId, dynamicPage.getId()));
        if(count > 0){
            throw exception(DYNAMIC_PAGE_DATA_CONFLICT,dynamicPage.getPath() + "||" + dynamicPage.getCode());
        }
        // 校验路径是冲突
        if (!IdUtils.validate(dynamicPage.getId())) {
            for (RequestMappingHandlerMapping mapping : allRequestMapping) {
                Set<RequestMappingInfo> requestMappingInfos = mapping.getHandlerMethods().keySet();
                for (RequestMappingInfo requestMappingInfo : requestMappingInfos) {
                    if(requestMappingInfo.getPatternValues().contains(DYNAMIC_PATH_PREFIX + dynamicPage.getPath())){
                        throw exception(DYNAMIC_PAGE_MAP_CONFLICT, dynamicPage.getPath() );
                    }
                }
            }
        }
    }

    private void registerDynamicPageMapping(CmsDynamicPageDO dynamicPage) {
        try {
            RequestMappingInfo.Builder builder = RequestMappingInfo
                    .paths(DYNAMIC_PATH_PREFIX + dynamicPage.getPath())
                    .methods(RequestMethod.GET)
                    .mappingName(dynamicPage.getCode());
            RequestMappingInfo mappingInfo = builder.options(dynamicPageRequestMapping.getBuilderConfiguration()).build();

            AppDynamicPageController handler = SpringUtils.getBean(AppDynamicPageController.class);
            Optional<Method> opt = Arrays.stream(handler.getClass().getMethods())
                    .filter(method -> method.getName().equals("handleDynamicPageRequest")).findFirst();
            opt.ifPresent(method -> this.dynamicPageRequestMapping.registerMapping(mappingInfo, handler, method));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void unregisterDynamicPageMapping(CmsDynamicPageDO dynamicPage) {
        try {
            RequestMappingInfo.Builder builder = RequestMappingInfo
                    .paths(DYNAMIC_PATH_PREFIX + dynamicPage.getPath())
                    .methods(RequestMethod.GET)
                    .mappingName(dynamicPage.getCode());
            RequestMappingInfo mappingInfo = builder.options(dynamicPageRequestMapping.getBuilderConfiguration()).build();

            dynamicPageRequestMapping.unregisterMapping(mappingInfo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void catchException(String redirectLink, HttpServletResponse response, Exception e) throws IOException {
        if (log.isDebugEnabled()) {
            e.printStackTrace(response.getWriter());
        } else {
            response.sendRedirect(redirectLink);
        }
    }


    @Override
    public void beforeSiteDelete(Long siteId) {
        int pageSize = 500;
        try{
            // 删除友链数据
            long total = dynamicPageMapper.selectCount(new LambdaQueryWrapperX<CmsDynamicPageDO>()
                    .eq(CmsDynamicPageDO::getSiteId, siteId));

            for(long i = 0; i * pageSize < total; i++){
                AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
                        "正在删除自定义动态模板页面数据：" + (i * pageSize) + "/" + total);

                dynamicPageMapper.delete(new LambdaQueryWrapperX<CmsDynamicPageDO>()
                        .eq(CmsDynamicPageDO::getSiteId, siteId)
                        .last("limit " + pageSize));
            }
        }catch (Exception e) {
            AsyncTaskManager.addErrMessage("删除自定义动态模板页面数据错误：" + e.getMessage());
            log.error("Delete dynamic page failed on site[{}] delete.", siteId);
        }
    }

    @Override
    public List<CmsDynamicPageDO> selectListBySiteId(Long siteId) {
        return dynamicPageMapper.selectList(CmsDynamicPageDO::getSiteId,siteId);
    }

    @Override
    public Long selectCountByPath(String path) {
        return dynamicPageMapper.selectCount(CmsDynamicPageDO::getPath,path);
    }

    @Override
    public void run(String... args) throws Exception {
        // 初始化DynamicPageRequestMapping
        this.dynamicPageMapper.selectList().forEach(dynamicPage -> {
            dynamicPageHelper.updateCache(dynamicPage);
            //System.out.println("Register dynamic page mapping: " + dynamicPage.getPath());
            this.registerDynamicPageMapping(dynamicPage);
        });
    }


    private void updateNginxConfig (Long siteId) {
        List<CmsDynamicPageDO> dynamicPages = dynamicPageMapper.selectList(CmsDynamicPageDO::getSiteId, siteId);
        if(dynamicPages.isEmpty()) return;

        List<String> paths = new ArrayList<>();
        for (CmsDynamicPageDO dynamicPage : dynamicPages) {
            paths.add(dynamicPage.getPath());
        }
        String p = String.join("|", paths);

        Map<String, String> values = new HashMap<>();
        values.put("siteId", siteId.toString());
        values.put("port", serverPort);
        values.put("paths", p);

        CmsSiteDO site = siteService.getSite(siteId);

        publishPipeService.getPublishPipeList(siteId).forEach(pp -> {
            Long appId = PublishPipeProp_AppId.getValue(pp.getCode(), site.getPublishPipeProps());
            String appName = PublishPipeProp_AppName.getValue(pp.getCode(), site.getPublishPipeProps());
            if(IdUtils.validate(appId)){
                String siteRoot = SiteUtils.getSiteRoot(site, pp.getCode());
                values.put("serverName", appName);
                values.put("rootPath", siteRoot);
                values.put("pipeCode", pp.getCode());

                try {
                    String data = SiteUtils.readResFile("config/nginx_dynamic.txt");

                    for (Map.Entry<String, String> entry : values.entrySet()) {
                        data = data.replace("[!--" + entry.getKey() + "--]", entry.getValue());
                    }
                    btApiService.setNginxConfig(appName, data);
                    btApiService.restartService();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }
}