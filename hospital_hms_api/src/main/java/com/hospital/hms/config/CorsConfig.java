package com.hospital.hms.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    // 重写 addCorsMappings 方法，用于自定义跨域访问规则。
    @Override
    public void addCorsMappings(CorsRegistry registry) {

        // addMapping("/**") 表示所有请求路径都可以应用 CORS 配置。
        registry.addMapping("/**")

                // allowedOriginPatterns("*") 允许所有来源的跨域请求。
                // 你也可以指定具体的来源，比如 "http://example.com" 来限制请求来源。
                .allowedOriginPatterns("*")

                // allowCredentials(true) 表示允许请求携带凭证信息（例如 cookies 或 HTTP 认证信息）。
                // 如果设置为 false，跨域请求将无法发送带有身份认证的信息。
                .allowCredentials(true)

                // allowedMethods 指定允许的 HTTP 方法，这里允许 GET、POST、DELETE、PUT 和 PATCH 请求。
                // 如果不设置，默认是允许所有方法。
                .allowedMethods("GET", "POST", "DELETE", "PUT", "PATCH")

                // maxAge(3600) 表示预检请求（OPTIONS）结果的缓存时间为 3600 秒（即 1 小时）。
                // 这意味着浏览器在发送跨域请求前会首先发送一个 OPTIONS 请求来检查服务器是否允许跨域请求。
                // 如果服务器回应了合法的 CORS 响应，浏览器将在接下来的 1 小时内直接发送跨域请求，而无需再次发送预检请求。
                .maxAge(3600);
    }
}