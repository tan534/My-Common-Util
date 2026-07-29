package com.unnoy.util.http;

import org.apache.http.Header;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;

import java.io.*;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * HTTP 请求工具类，封装 Apache HttpClient，提供 GET/POST/PUT/DELETE 方法，
 * 支持表单提交、JSON/XML 请求体、文件上传下载等功能。
 *
 * <p>适用场景：
 * <ul>
 *   <li>调用第三方 REST API</li>
 *   <li>模拟浏览器请求进行数据抓取</li>
 *   <li>文件上传/下载</li>
 * </ul>
 *
 * <p>设计要点：
 * <ul>
 *   <li>内部连接池管理，避免每次请求都创建新连接</li>
 *   <li>默认超时 10s，重试 2 次</li>
 *   <li>所有方法可能抛出 IOException，调用方自行处理</li>
 * </ul>
 *
 * <!-- 依赖: org.apache.httpcomponents:httpclient:4.5.14 -->
 * <!-- 依赖: org.apache.httpcomponents:httpmime:4.5.14 -->
 */
public final class HttpClientUtil {

    private static final Charset CHARSET = StandardCharsets.UTF_8;
    private static final int CONNECT_TIMEOUT = 10000;
    private static final int SOCKET_TIMEOUT = 10000;
    private static final int CONNECTION_REQUEST_TIMEOUT = 10000;
    private static final int MAX_TOTAL = 200;
    private static final int DEFAULT_MAX_PER_ROUTE = 100;

    private HttpClientUtil() {
    }

    // ==================== 连接池（懒加载） ====================

    private static volatile CloseableHttpClient client;

    private static CloseableHttpClient getClient() {
        if (client == null) {
            synchronized (HttpClientUtil.class) {
                if (client == null) {
                    try {
                        SSLContextBuilder builder = new SSLContextBuilder();
                        builder.loadTrustMaterial(null, new TrustSelfSignedStrategy());
                        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(builder.build());
                        Registry<ConnectionSocketFactory> registry = RegistryBuilder
                                .<ConnectionSocketFactory>create()
                                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                                .register("https", sslsf)
                                .build();

                        PoolingHttpClientConnectionManager pool = new PoolingHttpClientConnectionManager(registry);
                        pool.setMaxTotal(MAX_TOTAL);
                        pool.setDefaultMaxPerRoute(DEFAULT_MAX_PER_ROUTE);

                        RequestConfig config = RequestConfig.custom()
                                .setConnectTimeout(CONNECT_TIMEOUT)
                                .setSocketTimeout(SOCKET_TIMEOUT)
                                .setConnectionRequestTimeout(CONNECTION_REQUEST_TIMEOUT)
                                .build();

                        client = HttpClients.custom()
                                .setConnectionManager(pool)
                                .setDefaultRequestConfig(config)
                                .setRetryHandler(new DefaultHttpRequestRetryHandler(2, false))
                                .build();
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to initialize HttpClientPool", e);
                    }
                }
            }
        }
        return client;
    }

    // ==================== GET ====================

    /**
     * 发送 GET 请求（无参数）。
     *
     * <p>应用场景：获取网页内容、调用查询类 API。
     */
    public static HttpClientResult get(String url) throws IOException {
        return get(url, null, null);
    }

    /**
     * 发送 GET 请求（带查询参数）。
     *
     * @param url    请求地址
     * @param params 查询参数（拼接到 URL 上）
     */
    public static HttpClientResult get(String url, Map<String, String> params) throws IOException {
        return get(url, null, params);
    }

    /**
     * 发送 GET 请求（带请求头和查询参数）。
     *
     * @param url     请求地址
     * @param headers 请求头
     * @param params  查询参数
     */
    public static HttpClientResult get(String url, Map<String, String> headers, Map<String, String> params)
            throws IOException {
        URI uri = buildUri(url, params);
        HttpGet get = new HttpGet(uri);
        addHeaders(get, headers);
        return execute(get);
    }

    // ==================== POST 表单 ====================

    /**
     * 发送 POST 表单请求（无参数）。
     */
    public static HttpClientResult post(String url) throws IOException {
        return post(url, null, null);
    }

    /**
     * 发送 POST 表单请求（带参数）。
     *
     * <p>应用场景：提交登录表单或普通键值对数据。
     *
     * @param url    请求地址
     * @param params 表单参数
     */
    public static HttpClientResult post(String url, Map<String, String> params) throws IOException {
        return post(url, null, params);
    }

    /**
     * 发送 POST 表单请求（带请求头和参数）。
     */
    public static HttpClientResult post(String url, Map<String, String> headers, Map<String, String> params)
            throws IOException {
        HttpPost post = new HttpPost(url);
        addHeaders(post, headers);
        if (params != null && !params.isEmpty()) {
            List<NameValuePair> pairs = new ArrayList<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                pairs.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
            }
            post.setEntity(new UrlEncodedFormEntity(pairs, CHARSET));
        }
        return execute(post);
    }

    // ==================== POST JSON ====================

    /**
     * 发送 JSON 格式的 POST 请求。
     *
     * <p>应用场景：调用 RESTful API，Content-Type 为 application/json。
     *
     * @param url      请求地址
     * @param jsonBody JSON 字符串请求体
     */
    public static HttpClientResult postJson(String url, String jsonBody) throws IOException {
        return postJson(url, null, jsonBody);
    }

    /**
     * 发送 JSON 格式的 POST 请求（带请求头）。
     */
    public static HttpClientResult postJson(String url, Map<String, String> headers, String jsonBody)
            throws IOException {
        HttpPost post = new HttpPost(url);
        addHeaders(post, headers);
        post.setHeader("Content-Type", ContentType.APPLICATION_JSON.getMimeType());
        if (jsonBody != null) {
            post.setEntity(new StringEntity(jsonBody, CHARSET));
        }
        return execute(post);
    }

    // ==================== POST XML ====================

    /**
     * 发送 XML 格式的 POST 请求。
     *
     * <p>应用场景：调用 SOAP 或 XML 接口。
     */
    public static HttpClientResult postXml(String url, String xmlBody) throws IOException {
        return postXml(url, null, xmlBody);
    }

    /**
     * 发送 XML 格式的 POST 请求（带请求头）。
     */
    public static HttpClientResult postXml(String url, Map<String, String> headers, String xmlBody)
            throws IOException {
        HttpPost post = new HttpPost(url);
        addHeaders(post, headers);
        post.setHeader("Content-Type", ContentType.APPLICATION_XML.getMimeType());
        if (xmlBody != null) {
            post.setEntity(new StringEntity(xmlBody, CHARSET));
        }
        return execute(post);
    }

    // ==================== PUT ====================

    /**
     * 发送 PUT 请求（表单参数）。
     */
    public static HttpClientResult put(String url, Map<String, String> params) throws IOException {
        return put(url, null, params);
    }

    /**
     * 发送 PUT 请求（带请求头和表单参数）。
     */
    public static HttpClientResult put(String url, Map<String, String> headers, Map<String, String> params)
            throws IOException {
        HttpPut put = new HttpPut(url);
        addHeaders(put, headers);
        if (params != null && !params.isEmpty()) {
            List<NameValuePair> pairs = new ArrayList<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                pairs.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
            }
            put.setEntity(new UrlEncodedFormEntity(pairs, CHARSET));
        }
        return execute(put);
    }

    /**
     * 发送 JSON 格式的 PUT 请求。
     */
    public static HttpClientResult putJson(String url, String jsonBody) throws IOException {
        HttpPut put = new HttpPut(url);
        put.setHeader("Content-Type", ContentType.APPLICATION_JSON.getMimeType());
        if (jsonBody != null) {
            put.setEntity(new StringEntity(jsonBody, CHARSET));
        }
        return execute(put);
    }

    // ==================== DELETE ====================

    /**
     * 发送 DELETE 请求。
     */
    public static HttpClientResult delete(String url) throws IOException {
        return execute(new HttpDelete(url));
    }

    /**
     * 发送 DELETE 请求（带查询参数，拼接到 URL）。
     */
    public static HttpClientResult delete(String url, Map<String, String> params) throws IOException {
        URI uri = buildUri(url, params);
        return execute(new HttpDelete(uri));
    }

    // ==================== 文件上传 ====================

    /**
     * 上传单个文件。
     *
     * <p>应用场景：上传图片、上传 Excel 文件到第三方服务。
     *
     * @param url            上传地址
     * @param fileParamName  文件参数名（如 "file"）
     * @param file           要上传的文件
     * @param extraParams    额外的表单参数
     * @return 响应结果
     */
    public static HttpClientResult upload(String url, String fileParamName, File file,
                                          Map<String, String> extraParams) throws IOException {
        HttpPost post = new HttpPost(url);
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        if (file != null && file.exists()) {
            builder.addBinaryBody(fileParamName != null ? fileParamName : "file", file,
                    ContentType.APPLICATION_OCTET_STREAM, file.getName());
        }
        if (extraParams != null) {
            for (Map.Entry<String, String> entry : extraParams.entrySet()) {
                builder.addTextBody(entry.getKey(), entry.getValue(),
                        ContentType.TEXT_PLAIN.withCharset(CHARSET));
            }
        }
        post.setEntity(builder.build());
        return execute(post);
    }

    /**
     * 上传单个文件（无额外参数）。
     */
    public static HttpClientResult upload(String url, File file) throws IOException {
        return upload(url, "file", file, null);
    }

    // ==================== 文件下载 ====================

    /**
     * 下载文件到内存，返回字节数组。
     *
     * <p>应用场景：下载小文件（图片、PDF）进行后续处理。
     */
    public static byte[] download(String url) throws IOException {
        return download(url, Collections.<String, String>emptyMap());
    }

    /**
     * 下载文件到内存（带请求头）。
     */
    public static byte[] download(String url, Map<String, String> headers) throws IOException {
        HttpGet get = new HttpGet(url);
        addHeaders(get, headers);
        try (CloseableHttpResponse response = getClient().execute(get)) {
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK && response.getEntity() != null) {
                return EntityUtils.toByteArray(response.getEntity());
            }
            return null;
        }
    }

    /**
     * 下载文件到本地磁盘（无自定义请求头）。
     *
     * <p>应用场景：下载远程文件到指定目录。
     *
     * @param url      下载地址
     * @param destFile 目标文件
     */
    public static void downloadToFile(String url, File destFile) throws IOException {
        downloadToFile(url, Collections.<String, String>emptyMap(), destFile);
    }

    /**
     * 下载文件到本地磁盘（带请求头）。
     */
    public static void downloadToFile(String url, Map<String, String> headers, File destFile) throws IOException {
        HttpGet get = new HttpGet(url);
        addHeaders(get, headers);
        try (CloseableHttpResponse response = getClient().execute(get)) {
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK && response.getEntity() != null) {
                if (destFile.getParentFile() != null) {
                    destFile.getParentFile().mkdirs();
                }
                try (InputStream is = response.getEntity().getContent();
                     FileOutputStream fos = new FileOutputStream(destFile)) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                }
            }
        }
    }

    // ==================== 内部方法 ====================

    private static URI buildUri(String url, Map<String, String> params) throws IOException {
        try {
            URIBuilder builder = new URIBuilder(url);
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    builder.addParameter(entry.getKey(), entry.getValue());
                }
            }
            return builder.build();
        } catch (Exception e) {
            throw new IOException("Invalid URL: " + url, e);
        }
    }

    private static void addHeaders(HttpRequestBase request, Map<String, String> headers) {
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    private static HttpClientResult execute(HttpRequestBase request) throws IOException {
        try (CloseableHttpResponse response = getClient().execute(request)) {
            int code = response.getStatusLine().getStatusCode();
            String content = response.getEntity() != null
                    ? EntityUtils.toString(response.getEntity(), CHARSET) : "";

            Map<String, String> respHeaders = new HashMap<>();
            for (Header header : response.getAllHeaders()) {
                respHeaders.put(header.getName(), header.getValue());
            }
            return new HttpClientResult(code, content, respHeaders);
        }
    }
}
