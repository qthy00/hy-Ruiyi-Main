package cn.iocoder.yudao.module.search.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.TransportUtils;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import jakarta.annotation.PreDestroy;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;

import org.apache.http.ssl.SSLContexts;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;
import java.io.File;
import java.io.IOException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/15 20:49
 **/
@Slf4j
@Configuration
public class ElasticsearchConfig {

    @Value("${elasticsearch.host}")
    private String host;

    @Value("${elasticsearch.port}")
    private int port;

    @Value("${elasticsearch.fingerprint}")
    private String fingerprint;

    @Value("${elasticsearch.userName}")
    private String userName;

    @Value("${elasticsearch.password}")
    private String password;

    @Bean
    public RestClient restClient() throws Exception {
        //String fingerprint = "AE:4B:A8:C0:A3:1A:A7:51:72:65:F4:E7:BD:E2:4D:5A:BB:37:2D:ED:7A:CD:77:36:A3:97:28:1F:FC:EC:C7:1A";
        //String userName = "elastic";
        //String password = "5Nck3xbKiDYYVZPHWm3Z";

        BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
        credsProv.setCredentials(
                AuthScope.ANY, new UsernamePasswordCredentials(userName, password)
        );

        SSLContext sslContext = TransportUtils
                .sslContextFromCaFingerprint(fingerprint);

        //File certFile = new File("certs/es-api-ca.crt");
        //SSLContext sslContext = TransportUtils
        //        .sslContextFromHttpCaCrt(certFile);

        return RestClient.builder(new HttpHost(host, port, "https"))
                .setHttpClientConfigCallback(hc -> hc
                        .setSSLContext(sslContext)
                        .setDefaultCredentialsProvider(credsProv))
                .build();
    }

    @Bean
    public ElasticsearchClient esClient(RestClient restClient) {
        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
        return new ElasticsearchClient(transport);
    }

    @PreDestroy
    public void closeClient() throws Exception {
        restClient().close();  // 确保关闭 RestClient
    }

    //@SneakyThrows
    //@Bean
    //public ElasticsearchClient esClient() {
    //
    //    // ES服务器URL
    //    String host = "60.190.126.126";
    //    int port = 39298;
    //    // ES用户名和密码
    //    String userName = "elastic";
    //    String password = "5Nck3xbKiDYYVZPHWm3Z";
    //
    //    // ES安全认证
    //    BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
    //    credsProv.setCredentials(
    //            AuthScope.ANY, new UsernamePasswordCredentials(userName, password)
    //    );
    //
    //    //File certFile = new File("certs/server.crt");
    //    //SSLContext sslContext = TransportUtils
    //    //        .sslContextFromHttpCaCrt(certFile);
    //    // 忽略证书验证
    //    SSLContext sslContext = SSLContexts.custom()
    //            .loadTrustMaterial((chain, authType) -> true)
    //            .build();
    //
    //    RestClient restClient = RestClient
    //            .builder(new HttpHost(host, port, "https"))
    //            .setHttpClientConfigCallback(hc -> hc
    //                    .setSSLContext(sslContext)
    //                    .setDefaultCredentialsProvider(credsProv)
    //            )
    //            .build();
    //
    //    ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
    //    return new ElasticsearchClient(transport);
    //}


    //@Bean
    //public ElasticsearchClient esClient() {
    //    // ES服务器URL
    //    String serverUrl = "http://60.90.126.126:39238";
    //    // ES用户名和密码
    //    String userName = "elastic";
    //    String password = "eKh-RpmP_Da7bmR64ZT6";
    //
    //    BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
    //    credsProv.setCredentials(
    //            AuthScope.ANY, new UsernamePasswordCredentials(userName, password)
    //    );
    //
    //    RequestConfig requestConfig = RequestConfig.custom()
    //            .setConnectTimeout(5000)
    //            .setSocketTimeout(10000)
    //            .build();
    //
    //    RestClient restClient = RestClient
    //            .builder(HttpHost.create(serverUrl))
    //            .setHttpClientConfigCallback(hc ->
    //                    hc.setDefaultCredentialsProvider(credsProv)
    //                            .setDefaultRequestConfig(requestConfig))
    //            .build();
    //
    //    ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
    //    return new ElasticsearchClient(transport);
    //}


    // 载入CA证书
    //Path caCertPath = Paths.get("certs/server.crt");

    //CertificateFactory factory = CertificateFactory.getInstance("X.509");
    //Certificate trustedCa;
    //try (InputStream inputStream = Files.newInputStream(caCertPath)) {
    //    trustedCa = factory.generateCertificate(inputStream);
    //}
    //
    //KeyStore trustStore = KeyStore.getInstance("pkcs12");
    //trustStore.load(null, null);
    //trustStore.setCertificateEntry("ca", trustedCa);
    // 构建 SSL 上下文
    //SSLContext sslContext = SSLContexts.custom()
    //        .loadTrustMaterial(trustStore, null)
    //        .build();

    // 创建 RestClient
    //RestClientBuilder builder = RestClient
    //        .builder(new HttpHost(host, port, "https"))
    //        .setHttpClientConfigCallback(new RestClientBuilder.HttpClientConfigCallback() {
    //            @Override
    //            public HttpAsyncClientBuilder customizeHttpClient (HttpAsyncClientBuilder httpClientBuilder) {
    //                return httpClientBuilder.setSSLContext(sslContext)
    //                        .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
    //                        .setDefaultCredentialsProvider(credentialsProvider);
    //            }
    //        });
    //RestClient restClient = builder.build();
}
