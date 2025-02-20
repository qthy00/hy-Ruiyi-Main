package cn.iocoder.yudao.module.staticize;

import cn.hutool.core.lang.Assert;
import cn.iocoder.yudao.module.staticize.func.IFunction;
import cn.iocoder.yudao.module.staticize.tag.ITag;
import freemarker.template.Configuration;
import freemarker.template.TemplateModelException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/20 00:24
 **/
@Slf4j
@Service
public class StaticizeService {

    private final Configuration cfg;

    public StaticizeService(@Qualifier("staticizeConfiguration") Configuration cfg, List<ITag> tags,
                            List<IFunction> functions) {
        this.cfg = cfg;
        tags.forEach(this::registerTag);
        functions.forEach(this::registerFunction);
    }

    public void registerTag(ITag tag) {
        // 注册模板标签
        try {
            Assert.isNull(cfg.getSharedVariable(tag.getTagName()),
                    () -> new IllegalArgumentException("Freemarker directive conflict: " + tag.getTagName()));
            cfg.setSharedVariable(tag.getTagName(), tag);
        } catch (TemplateModelException e) {
            log.error("Freemarker directive '<@{}>' register failed.", tag.getTagName());
            throw new IllegalArgumentException(e);
        }
        log.info("Freemarker directive: <@{}>", tag.getTagName());
    }

    public void registerFunction(IFunction func) {
        // 注册模板函数
        try {
            Assert.isNull(cfg.getSharedVariable(func.getFuncName()),
                    () -> new IllegalArgumentException("Freemarker function conflict: " + func.getFuncName()));
            cfg.setSharedVariable(func.getFuncName(), func);
            if (!func.getAliases().isEmpty()) {
                for (String alias : func.getAliases()) {
                    Assert.isNull(cfg.getSharedVariable(alias),
                            () -> new IllegalArgumentException("Freemarker function alias conflict: " + alias));
                    cfg.setSharedVariable(alias, func);
                }
            }
        } catch (TemplateModelException e) {
            log.error("Freemarker function '{}' register failed.", func.getFuncName());
            throw new IllegalArgumentException(e);
        }
        log.info("Freemarker function: {}", func.getFuncName());
    }

    public void clearTemplateCache() {
        cfg.clearTemplateCache();
    }

}
