package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/29 09:06
 **/
@Data
public class BaoTaDTO {


    @Data
    public static class Domain {
        private Integer id;
        private Integer pid;
        private String name;
        private Integer port;
        private String addtime;
        private String cn_name;
    }
}
