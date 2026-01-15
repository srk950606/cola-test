package com.tenement.infrastructure.component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.UUID;

/**
 * 服务注册组件
 * 使用RestTemplate直接调用etcd REST API
 */
@Component
public class ServiceRegistry {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String serviceName;
    private final String serviceHost;
    private final Integer servicePort;
    private final String serviceId;
    private final String serviceVersion;
    private final String etcdEndpoints;

    public ServiceRegistry(RestTemplate restTemplate,
                           ObjectMapper objectMapper,
                           @Value("${spring.application.name}") String serviceName,
                           @Value("${server.port}") Integer servicePort,
                           @Value("${service.version:1.0.0}") String serviceVersion,
                           @Value("${service.host:#{null}}") String serviceHost,
                           @Value("${etcd.endpoints:http://localhost:2379}") String etcdEndpoints) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
        this.servicePort = servicePort;
        this.serviceVersion = serviceVersion;
        this.serviceId = UUID.randomUUID().toString();
        this.serviceHost = StringUtils.isEmpty(serviceHost) ? getLocalHost() : serviceHost;
        this.etcdEndpoints = etcdEndpoints;
    }

    /**
     * 服务启动时注册
     */
    @PostConstruct
    public void register() {
        try {
            // 构建服务信息
            ServiceInfo serviceInfo = new ServiceInfo();
            serviceInfo.setServiceName(serviceName);
            serviceInfo.setServiceId(serviceId);
            serviceInfo.setHost(serviceHost);
            serviceInfo.setPort(servicePort);
            serviceInfo.setVersion(serviceVersion);
            serviceInfo.setStatus("UP");

            // 转换为JSON
            String serviceJson = objectMapper.writeValueAsString(serviceInfo);

            // 构建Etcd路径
            String etcdPath = String.format("/services/%s/%s", serviceName, serviceId);

            // 调用etcd REST API注册服务
            registerServiceToEtcd(etcdPath, serviceJson);

            System.out.println("Service registered to Etcd: " + etcdPath);
        } catch (Exception e) {
            System.err.println("Failed to register service to Etcd: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 服务关闭时注销
     */
    @PreDestroy
    public void unregister() {
        try {
            // 构建Etcd路径
            String etcdPath = String.format("/services/%s/%s", serviceName, serviceId);

            // 调用etcd REST API注销服务
            unregisterServiceFromEtcd(etcdPath);

            System.out.println("Service unregistered from Etcd: " + etcdPath);
        } catch (Exception e) {
            System.err.println("Failed to unregister service from Etcd: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 调用etcd REST API注册服务
     */
    private void registerServiceToEtcd(String key, String value) {
        // etcd v3 API uses JSON format for put requests
        String putJson = String.format("{\"key\": \"%s\", \"value\": \"%s\"}", 
                base64Encode(key), base64Encode(value));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(putJson, headers);

        String url = etcdEndpoints + "/v3/kv/put";
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to register service to Etcd: " + response.getBody());
        }
    }

    /**
     * 调用etcd REST API注销服务
     */
    private void unregisterServiceFromEtcd(String key) {
        // etcd v3 API uses JSON format for delete requests
        String deleteJson = String.format("{\"key\": \"%s\"}", base64Encode(key));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(deleteJson, headers);

        String url = etcdEndpoints + "/v3/kv/delete_range";
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to unregister service from Etcd: " + response.getBody());
        }
    }

    /**
     * Base64编码
     */
    private String base64Encode(String input) {
        return java.util.Base64.getEncoder().encodeToString(input.getBytes());
    }

    /**
     * 获取本地主机地址
     */
    private String getLocalHost() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (java.net.UnknownHostException e) {
            return "localhost";
        }
    }

    /**
     * 服务信息内部类
     */
    private static class ServiceInfo {
        private String serviceName;
        private String serviceId;
        private String host;
        private Integer port;
        private String version;
        private String status;

        // Getters and Setters
        public String getServiceName() {
            return serviceName;
        }

        public void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }

        public String getServiceId() {
            return serviceId;
        }

        public void setServiceId(String serviceId) {
            this.serviceId = serviceId;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public Integer getPort() {
            return port;
        }

        public void setPort(Integer port) {
            this.port = port;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}