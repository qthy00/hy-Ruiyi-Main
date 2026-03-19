package cn.iocoder.yudao.module.member.service.realname;


import com.aliyun.cloudauth20190307.Client;
import com.aliyun.cloudauth20190307.models.Id2MetaVerifyRequest;
import com.aliyun.cloudauth20190307.models.Id2MetaVerifyResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.aliyun.teautil.Common.toJSONString;
import static com.aliyun.teautil.Common.toMap;
import static com.aliyun.teautil.Common.isUnset;


/**
 * @author Lilia
 * @Description
 * @date 2025/5/24 00:12
 **/
@Slf4j
@Service
public class AliRealNameService {

    private static final String accessKeyId = "LTAI5tRx17E72fUPmVjoEaJ5";
    private static final String accessKeySecret = "GiUDJbvI0LDjRtRObzYKVsYiLbcUYv";
    private static final String sceneId = "1000013728"; // 在阿里云控制台中配置

    /**
     * 安全创建服务Client实例
     */
    private static Client createClient(String endpoint) throws Exception {
        // 获取Credential工具，此工具会从环境变量中读取AccessKey。
        com.aliyun.credentials.Client credential = new com.aliyun.credentials.Client();
        // 创建SDK Client实例。
        com.aliyun.teaopenapi.models.Config config  = new com.aliyun.teaopenapi.models.Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setCredential(credential)
                .setEndpoint(endpoint);

        return new Client(config);
    }

    /**
     * 获取服务Client实例，调用验证方法
     */
    public static Id2MetaVerifyResponse id2MetaVerify(String endpoint, Id2MetaVerifyRequest request) throws Exception {
        // 获取SDK Client实例。
        Client client = createClient(endpoint);
        // 构建RuntimeObject
        RuntimeOptions runtime = new RuntimeOptions();
        runtime.readTimeout = 5000;
        runtime.connectTimeout = 5000;
        // 连接
        return client.id2MetaVerifyWithOptions(request, runtime);
    }

    /**
     * 主备服务点循环调用，获取到成功结果返回
     */
    public static Id2MetaVerifyResponse id2MetaVerifyAutoRoute(Id2MetaVerifyRequest request) throws Exception {
        List<String> endpoints = java.util.Arrays.asList(
                "cloudauth.cn-shanghai.aliyuncs.com",
                "cloudauth.cn-beijing.aliyuncs.com",
                "cloudauth.aliyuncs.com"
        );

        Id2MetaVerifyResponse lastResponse = null;
        for (String endpoint : endpoints) {
            try {
                // 调用服务。
                Id2MetaVerifyResponse response = id2MetaVerify(endpoint, request);
                // 节点调用结果
                String ret = toJSONString(toMap(response));
                log.info("节点 {} 结果：{} ", endpoint, ret);
                // 有一个服务调用成功即返回。
                if (!isUnset(response) && response.statusCode == 200) {
                    if (!isUnset(response.body) && "200".equals(response.body.code)) {
                        lastResponse = response;
                        break;
                    }
                }

            } catch (TeaException error) {
                log.error("节点 {} 调用异常：{}", endpoint, error.message);
            } catch (Exception _error) {
                TeaException error = new TeaException(_error.getMessage(), _error);
                log.error("节点 " + endpoint + " 调用异常：" + error.message + "");
            }
        }
        return lastResponse;
    }

    public boolean verify(String name, String idCard) throws Exception {
        Id2MetaVerifyRequest request = new Id2MetaVerifyRequest()
                .setIdentifyNum(idCard)
                .setUserName(name)
                .setParamType("normal");

        Id2MetaVerifyResponse response = id2MetaVerifyAutoRoute(request);

        if(response == null) return false;

        String code = response.body.code;
        String bizCode = response.body.resultObject.getBizCode();

        return code.equals("200") && bizCode.equals("1");
    }
}
