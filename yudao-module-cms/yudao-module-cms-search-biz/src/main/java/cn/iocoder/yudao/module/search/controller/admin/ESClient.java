package cn.iocoder.yudao.module.search.controller.admin;

import co.elastic.clients.elasticsearch.ElasticsearchAsyncClient;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.TransportUtils;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import jakarta.annotation.Resource;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContexts;
import org.elasticsearch.client.RestClient;

import javax.net.ssl.SSLContext;
import java.io.File;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/16 03:05
 **/
public class ESClient {

    private static ElasticsearchClient client;
    private static ElasticsearchTransport transport;

    public static void main(String[] args) throws Exception {
        init();
        operationIndex();
    }

    public static void operationIndex() throws Exception {

        boolean flg = client.indices().exists(builder -> builder.index("test-index")).value();

        if( !flg) {
            // 创建索引
            System.out.println("索引已创建111");
            client.indices().create(builder -> builder.index("test-index"));
            System.out.println("索引已创建2222");
        }else{
            System.out.println("索引已存在");
        }
        transport.close();
    }

    public static void init() throws Exception {

        // ES服务器URL
        String host = "60.190.126.126";
        int port = 39298;
        // ES用户名和密码
        String userName = "elastic";
        String password = "5Nck3xbKiDYYVZPHWm3Z";

        // ES安全认证
        BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
        credsProv.setCredentials(
                AuthScope.ANY, new UsernamePasswordCredentials(userName, password)
        );

        File certFile = new File("certs/es-api-ca.crt");
        System.out.println(certFile.getAbsolutePath());
        System.out.println(certFile);
        SSLContext sslContext = TransportUtils
                .sslContextFromHttpCaCrt(certFile);

        RestClient restClient = RestClient
                .builder(new HttpHost(host, port, "https"))
                .setHttpClientConfigCallback(hc -> hc
                        .setSSLContext(sslContext)
                        .setDefaultCredentialsProvider(credsProv)
                )
                .build();

        transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

        client = new ElasticsearchClient(transport);

    }
}
