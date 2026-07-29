package com.unnoy.util.http;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 请求响应封装类，包含状态码、响应体、响应头，并提供便捷的状态判断方法。
 *
 * <p>适用场景：封装 {@link HttpClientUtil} 的返回值，方便调用方判断请求结果。
 */
public class HttpClientResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** HTTP 状态码 */
    private final int code;

    /** 响应体内容 */
    private final String content;

    /** 响应头 */
    private final Map<String, String> headers;

    public HttpClientResult(int code) {
        this(code, null, null);
    }

    public HttpClientResult(int code, String content) {
        this(code, content, null);
    }

    public HttpClientResult(int code, String content, Map<String, String> headers) {
        this.code = code;
        this.content = content;
        this.headers = headers != null ? new HashMap<>(headers) : Collections.<String, String>emptyMap();
    }

    public int getCode() {
        return code;
    }

    public String getContent() {
        return content;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * 请求是否成功（2xx 状态码）。
     */
    public boolean isSuccess() {
        return code >= 200 && code < 300;
    }

    /**
     * 状态码是否为 200。
     */
    public boolean isOk() {
        return code == 200;
    }

    /**
     * 是否为客户端错误（4xx）。
     */
    public boolean isClientError() {
        return code >= 400 && code < 500;
    }

    /**
     * 是否为服务端错误（5xx）。
     */
    public boolean isServerError() {
        return code >= 500 && code < 600;
    }

    @Override
    public String toString() {
        return "HttpClientResult{code=" + code + ", content=" +
                (content != null && content.length() > 500 ? content.substring(0, 500) + "..." : content) + "}";
    }
}
