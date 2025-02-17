package cn.iocoder.yudao.module.hycms.config;

import org.apache.catalina.valves.RemoteIpValve;
import org.springframework.boot.web.embedded.jetty.JettyServletWebServerFactory;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.server.AbstractServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/14 13:55
 **/
@Configuration
//@Import(CmsConfig.class)
public class HyCmsConfig {
    ///**
    // * @return servlet container
    // */
    //@Bean
    //public ServletWebServerFactory servletContainer() {
    //    String server = System.getProperty("cms.server");
    //    AbstractServletWebServerFactory factory = null;
    //    if ("jetty".equalsIgnoreCase(server)) {
    //        factory = new JettyServletWebServerFactory();
    //    } else if ("undertow".equalsIgnoreCase(server)) {
    //        factory = new UndertowServletWebServerFactory();
    //    } else {
    //        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
    //        String initProto = System.getProperty("cms.initProto");
    //        if (CommonUtils.notEmpty(initProto) && "false".equalsIgnoreCase(initProto)) {
    //            tomcat.addEngineValves(new RemoteIpValve());
    //        }
    //        factory = tomcat;
    //    }
    //    Set<ErrorPage> errorPageSet = factory.getErrorPages();
    //    errorPageSet.add(new ErrorPage(Throwable.class, "/error/500.html"));
    //    errorPageSet.add(new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/error/500.html"));
    //    errorPageSet.add(new ErrorPage(HttpStatus.NOT_FOUND, "/error/404.html"));
    //    errorPageSet.add(new ErrorPage(HttpStatus.FORBIDDEN, "/error/403.html"));
    //    errorPageSet.add(new ErrorPage(HttpStatus.BAD_REQUEST, "/error/400.html"));
    //    factory.setPort(Integer.valueOf(System.getProperty("cms.port", "8080")));
    //    factory.setContextPath(System.getProperty("cms.contextPath", ""));
    //    factory.setDisplayName("PublicCMS");
    //    factory.setRegisterDefaultServlet(true);
    //    factory.getSession().setTimeout(Duration.ofMinutes(20));
    //    factory.getJsp().setRegistered(false);
    //    return factory;
    //}
    //
    ///**
    // * @return web servlet initializer
    // */
    //@Bean
    //public ServletContextInitializer webInitializer() {
    //    return servletContext -> new WebInitializer().onStartup(servletContext);
    //}
    //
    ///**
    // * @return admin servlet initializer
    // */
    //@Bean
    //public ServletContextInitializer adminInitializer() {
    //    return servletContext -> new AdminInitializer().onStartup(servletContext);
    //}
    //
    ///**
    // * @return api servlet initializer
    // */
    //@Bean
    //public ServletContextInitializer apiInitializer() {
    //    return servletContext -> new ApiInitializer().onStartup(servletContext);
    //}
    //
    ///**
    // * @return install servlet initializer
    // */
    //@Bean
    //public ServletContextInitializer installationInitializer() {
    //    return servletContext -> new InitializationInitializer().onStartup(servletContext);
    //}
    //
    ///**
    // * @return resource servlet initializer
    // */
    //@Bean
    //public ServletContextInitializer resourceInitializer() {
    //    return servletContext -> new ResourceInitializer().onStartup(servletContext);
    //}
}
