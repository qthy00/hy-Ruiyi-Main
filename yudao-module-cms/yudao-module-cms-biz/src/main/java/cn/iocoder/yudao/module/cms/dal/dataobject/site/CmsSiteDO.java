package cn.iocoder.yudao.module.cms.dal.dataobject.site;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_SiteUrl;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_StaticSuffix;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.*;

import java.lang.reflect.Field;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.apache.commons.lang3.StringUtils;

/**
 * 网站管理 DO
 *
 * @author 叶福东
 */
@TableName("cms_website")
@KeySequence("cms_website_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSiteDO extends BaseDO {

    /**
     * 站点ID
     */
//    @TableId(type = IdType.ASSIGN_ID)
    @TableId
    private Long id;
    /**
     * 父站点ID
     */
    private Long parentId;
    /**
     * 网站名称
     */
    private String name;
    /**
     * 描述
     */
    private String description;
    /**
     * 站点LOGO
     */
    private String logo;
    /**
     * 网站链接
     */
    private String url;
    /**
     * 网站路径
     */
    private String path;

    /**
     * 网站目录（唯一）
     */
    private String dir;
    /**
     * 续费日期
     */
    private LocalDateTime overdueTime;
    /**
     * icp信息
     */
    private String icp;
    /**
     * 排序
     */
    private Integer myOrder;
    /**
     * 状态
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;

    /**
     * 站点资源访问域名
     */
    private String resourceUrl;

    /**
     * 所属部门编码
     */
    private String deptCode;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * SEO标题
     */
    private String seoTitle;

    /**
     * 发布通道配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private String publishPipeProps;

    /**
     * 扩展属性配置
     */
    @TableField(exist = false)
    private Map<String, Map<String, Object>> props;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> configProps;

    public Map<String, String> getConfigProps() {
        if (this.configProps == null) {
            this.configProps = new HashMap<>();
        }
        return configProps;
    }

    public Map<String, Map<String, Object>> getPublishPipeProps() {
        PublishPipeMapTypeHandler typeHandler = new PublishPipeMapTypeHandler(PublishPipeMapTypeHandler.class);
        Map<String, Map<String, Object>> parse = typeHandler.parse(this.publishPipeProps);

        if(parse != null){
            this.props = parse;
        }
        return this.props;
    }

    public void setPublishPipeProps(String publishPipeCode, String key, String value){
        PublishPipeMapTypeHandler typeHandler = new PublishPipeMapTypeHandler(PublishPipeMapTypeHandler.class);
        Map<String, Map<String, Object>> parse = typeHandler.parse(this.publishPipeProps);

        if(parse != null){
            this.props = parse;
        }
        Map<String, Object> map = this.props.computeIfAbsent(publishPipeCode, k -> new HashMap<>());
        map.put(key, value);
        this.publishPipeProps = typeHandler.toJson(this.props);
    }

    public String getIndexTemplate(String publishPipeCode) {
        return PublishPipeProp_IndexTemplate.getValue(publishPipeCode, this.props);
    }

    public String getStaticSuffix(String publishPipeCode) {
        return PublishPipeProp_StaticSuffix.getValue(publishPipeCode, this.props);
    }

    public String getUrl(String publishPipeCode) {
        String ppUrl = PublishPipeProp_SiteUrl.getValue(publishPipeCode, this.props);
        ppUrl = StringUtils.appendIfMissing(ppUrl, "/");
        return Objects.requireNonNullElse(ppUrl, StringUtils.EMPTY);
    }


    public static class PublishPipeMapTypeHandler extends AbstractJsonTypeHandler<Map<String, Map<String, Object>>> {
        public PublishPipeMapTypeHandler(Class<?> type) {
            super(type);
        }

        public PublishPipeMapTypeHandler(Class<?> type, Field field) {
            super(type, field);
        }
        @Override
        public Map<String, Map<String, Object>> parse(String json) {
            return JsonUtils.parseMap(json, new TypeReference<Map<String, Map<String, Object>>>() {});
        }

        @Override
        public String toJson(Map<String, Map<String, Object>> map) {
            return JsonUtils.toJsonString(map);
        }
    }

}