package cn.iocoder.yudao.module.system.controller.admin.monitor.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 17:36
 **/
@Getter
@Setter
public class AppInfo {

    /**
     * 系统名称
     */
    private String name;

    /**
     * 系统代号
     */
    private String alias;

    /**
     * 系统版本
     */
    private String version;
}
