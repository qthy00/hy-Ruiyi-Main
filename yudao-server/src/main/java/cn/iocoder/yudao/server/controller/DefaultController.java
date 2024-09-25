package cn.iocoder.yudao.server.controller;

// 这是一个自定义的类，用于包装API的响应结果。
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
// 这两个注解用于定义Spring MVC的控制器和请求映射。
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// 导入了一个静态常量NOT_IMPLEMENTED，用于表示未实现的错误代码。
import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.NOT_IMPLEMENTED;

/**
 * @author 好游-叶福东
 * @date 2024年04月08日 2:58
 *
 *  代码说明：
 *      1. 默认 Controller，解决部分 module 未开启时的 404 提示。
 *      2. 如果入口pom功能未开启，则做对应提示
 *      3. @RestController标记的类会被 Spring 扫描和注册为一个 Spring Bean，作为处理 HTTP 请求的控制器。
 *      4. @RestController 是 Spring Framework 中的一个注解，用于创建 RESTful Web 服务。
 *      5. @RestController 是 复合注解，相当于同时使用了 @Controller 和 @ResponseBody。
 */

@RestController
public class DefaultController {

    //
    @RequestMapping("/admin-api/bpm/**")
    public CommonResult<Boolean> bpm404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[工作流模块 - 后端服务未启动]");
    }

    //
    @RequestMapping("/admin-api/mp/**")
    public CommonResult<Boolean> mp404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[微信公众号 - 后端服务未启动]");
    }

    //
    @RequestMapping(value = {"/admin-api/product/**", // 商品中心
            "/admin-api/trade/**", // 交易中心
            "/admin-api/promotion/**"})  // 营销中心
    public CommonResult<Boolean> mall404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[商城系统 - 后端服务未启动]");
    }

    //
    @RequestMapping("/admin-api/erp/**")
    public CommonResult<Boolean> erp404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[ERP 模块 - 后端服务未启动]");
    }

    //
    @RequestMapping("/admin-api/crm/**")
    public CommonResult<Boolean> crm404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[CRM 模块 - 后端服务未启动]");
    }

    //
    @RequestMapping(value = {"/admin-api/report/**"})
    public CommonResult<Boolean> report404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[报表模块 - 后端服务未启动]");
    }

    //
    @RequestMapping(value = {"/admin-api/pay/**"})
    public CommonResult<Boolean> pay404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[支付模块 - 后端服务未启动]");
    }

    // 判断CMS模块是否已开启
    @RequestMapping(value = {"/admin-api/cms/**"})
    public CommonResult<Boolean> cms404() {
        return CommonResult.error(NOT_IMPLEMENTED.getCode(), "[CMS模块 - 后端服务未启动]");
    }


}
