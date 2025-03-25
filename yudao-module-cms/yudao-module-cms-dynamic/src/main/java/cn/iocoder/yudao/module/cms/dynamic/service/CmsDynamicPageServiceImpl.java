package cn.iocoder.yudao.module.cms.dynamic.service;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.DynamicPageFrontController;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPagePageReqVO;
import cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo.CmsDynamicPageSaveReqVO;
import cn.iocoder.yudao.module.cms.dynamic.dal.dataobject.CmsDynamicPageDO;
import cn.iocoder.yudao.module.cms.dynamic.dal.mysql.CmsDynamicPageMapper;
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
public class CmsDynamicPageServiceImpl implements CmsDynamicPageService {

    
    private final CmsSiteService siteService;

    private final CmsTemplateService templateService;

    private final CmsDynamicPageMapper dynamicPageMapper;

    private final List<RequestMappingHandlerMapping> allRequestMapping;

    private final DynamicPageRequestMappingHandlerMapping dynamicPageRequestMapping;

    private final DynamicPageHelper dynamicPageHelper;

    private final StaticizeService staticizeService;

    @Override
    public Long createDynamicPage(CmsDynamicPageSaveReqVO createReqVO) {
        if (createReqVO.getPath().startsWith("/")) {
            createReqVO.setPath(createReqVO.getPath().substring(1));
        }
        // 插入
        CmsDynamicPageDO dynamicPage = BeanUtils.toBean(createReqVO, CmsDynamicPageDO.class);
        checkDynamicPage(dynamicPage);
        dynamicPageMapper.insert(dynamicPage);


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
        validateDynamicPageExists(updateReqVO.getId());
        // 更新
        CmsDynamicPageDO updateObj = BeanUtils.toBean(updateReqVO, CmsDynamicPageDO.class);
        checkDynamicPage(updateObj);

        dynamicPageMapper.updateById(updateObj);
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

    private final void unregisterDynamicPageMapping(CmsDynamicPageDO dynamicPage) {
        try {
            RequestMappingInfo.Builder builder = RequestMappingInfo
                    .paths(dynamicPage.getPath())
                    .methods(RequestMethod.GET)
                    .mappingName(dynamicPage.getCode());
            RequestMappingInfo mappingInfo = builder.options(dynamicPageRequestMapping.getBuilderConfiguration()).build();

            dynamicPageRequestMapping.unregisterMapping(mappingInfo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private final void validateDynamicPageExists(Long id) {
        if (dynamicPageMapper.selectById(id) == null) {
            throw exception(DYNAMIC_PAGE_NOT_EXISTS);
        }
    }

    private final CmsDynamicPageDO validateDynamicPage(Long id) {
        CmsDynamicPageDO pageDO = dynamicPageMapper.selectById(id);
        if (pageDO == null) {
            throw exception(DYNAMIC_PAGE_NOT_EXISTS);
        }

        return pageDO;
    }

    @Override
    public CmsDynamicPageDO getDynamicPage(Long id) {
        return dynamicPageMapper.selectById(id);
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
        CmsDynamicPageDO dynamicPage = dynamicPageHelper.getDynamicPageByPath(siteId, requestURI);
        String templatePath = dynamicPage.getTemplates().get(publishPipeCode);
        File templateFile = templateService.findTemplateFile(site, templatePath, publishPipeCode);
        if (Objects.isNull(templateFile) || !templateFile.exists()) {
            catchException(SiteUtils.getSiteLink(site, publishPipeCode, preview), response, new RuntimeException("Template not found: " + templatePath));
            return;
        }
        long s = System.currentTimeMillis();
        try {
            // TODO 校验输入参数

            // 生成静态页面
            // 模板ID = 通道:站点目录:模板文件名
            String templateKey = SiteUtils.getTemplateKey(site.getPath(), publishPipeCode, templatePath);
            TemplateContext templateContext = new TemplateContext(templateKey, preview, publishPipeCode);
            // init template datamode
            TemplateUtils.initGlobalVariables(site, templateContext);
            // init templateType data to datamode
            templateContext.getVariables().put(TemplateUtils.TemplateVariable_Request, parameters);
            // 动态页面自定义数据
            if (Objects.nonNull(dynamicPage.getInitDataTypes())) {
                dynamicPage.getInitDataTypes().forEach(initDataType -> {
                    IDynamicPageInitData initData = dynamicPageHelper.getDynamicPageInitData(initDataType);
                    if (Objects.nonNull(initData)) {
                        initData.initTemplateData(templateContext, parameters);
                    }
                });
            }
            // staticize
            staticizeService.process(templateContext, response.getWriter());
            log.debug("动态模板解析，耗时：{} ms", System.currentTimeMillis() - s);
        } catch (Exception e) {
            this.catchException(SiteUtils.getSiteLink(site, publishPipeCode, preview), response, e);
        }
    }



    private final void checkDynamicPage(CmsDynamicPageDO dynamicPage) {
        Long count = dynamicPageMapper.selectCount(dynamicPage);
        if(count > 0){
            throw exception(DYNAMIC_PAGE_DATA_CONFLICT,dynamicPage.getPath() + "||" + dynamicPage.getPath());
        }
        // 校验路径是冲突
        if (!IdUtils.validate(dynamicPage.getId())) {
            for (RequestMappingHandlerMapping mapping : allRequestMapping) {
                Set<RequestMappingInfo> requestMappingInfos = mapping.getHandlerMethods().keySet();
                for (RequestMappingInfo requestMappingInfo : requestMappingInfos) {
                    if(requestMappingInfo.getPatternValues().contains(dynamicPage.getPath())){
                        throw exception(DYNAMIC_PAGE_MAP_CONFLICT,dynamicPage.getPath() );
                    }
                }
            }
        }
    }

    private final void registerDynamicPageMapping(CmsDynamicPageDO dynamicPage) {
        try {
            RequestMappingInfo.Builder builder = RequestMappingInfo
                    .paths(dynamicPage.getPath())
                    .methods(RequestMethod.GET)
                    .mappingName(dynamicPage.getCode());
            RequestMappingInfo mappingInfo = builder.options(dynamicPageRequestMapping.getBuilderConfiguration()).build();

            DynamicPageFrontController handler = SpringUtils.getBean(DynamicPageFrontController.class);
            Optional<Method> opt = Arrays.stream(handler.getClass().getMethods())
                    .filter(method -> method.getName().equals("handleDynamicPageRequest")).findFirst();
            opt.ifPresent(method -> this.dynamicPageRequestMapping.registerMapping(mappingInfo, handler, method));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private final void catchException(String redirectLink, HttpServletResponse response, Exception e) throws IOException {
        if (log.isDebugEnabled()) {
            e.printStackTrace(response.getWriter());
        } else {
            response.sendRedirect(redirectLink);
            // TODO 通过发布通道属性配置错误页面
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


}