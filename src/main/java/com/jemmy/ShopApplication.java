package com.jemmy;

import com.jemmy.config.WxConfig;
import com.jemmy.framework.component.json.JemmyJson;
import com.jemmy.framework.component.user.notification.Notification;
import com.jemmy.framework.component.user.notification.NotificationController;
import com.jemmy.framework.component.weixin.WxController;
import com.jemmy.framework.component.weixin.entity.WeMessageParam;
import com.jemmy.framework.utils.DateUtils;
import com.jemmy.framework.utils.SpringBeanUtils;
import com.jemmy.framework.utils.StringUtils;
import com.jemmy.framework.utils.request.HttpServletRequestWrapperFilter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.HashMap;

@EnableAsync
@EnableCaching
@EnableJpaAuditing
@EnableScheduling
@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);

        // 执行完毕后退出，一般用于 JPA 生成表结构
        if (StringUtils.defaults(SpringBeanUtils.getBean(Environment.class).getProperty("system.discard"), "false").equals("true")) {
            System.exit(0);
        }

//        WeMessageParam weMessageParam = new WeMessageParam();
//
//        weMessageParam.setTemplate_id(WxConfig.weDeliverTemplateId);
//        weMessageParam.setTouser("oKJv765udajUjxXLWzyyOlbM9qw0");
//
//        weMessageParam.setData(new HashMap<>() {
//            {
//                // 商品信息
//                put("thing1", new HashMap<String, String>() { { put("value", "明秃参"); } });
//                // 订单编号
//                put("character_string6", new HashMap<String, String>() { { put("value", "SO20250221153644OFSQ"); } });
//                // 快递公司
//                put("thing7", new HashMap<String, String>() { { put("value", "顺丰快递"); } });
//                // 快递单号
//                put("character_string8", new HashMap<String, String>() { { put("value", "770000520986154"); } });
//                // 发货时间
//                put("date4", new HashMap<String, String>() { { put("value", DateUtils.formatNow()); } });
//            }
//        });
//
//        // 发送微信订阅消息
//        WxController.sendWeMessage(weMessageParam);
    }

    /**
     * 配置跨域
     */
    private CorsConfiguration buildConfig() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOrigin("*"); // 1.允许任何域名使用
        corsConfiguration.addAllowedHeader("*"); // 2.允许任何头
        corsConfiguration.addAllowedMethod("*"); // 3.允许任何方法（post、get等）
        return corsConfiguration;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", buildConfig()); // 4
        return new CorsFilter(source);
    }

    /**
     * HttpServletRequest 过滤器
     */
    @Bean
    public FilterRegistrationBean<HttpServletRequestWrapperFilter> Filters() {
        FilterRegistrationBean<HttpServletRequestWrapperFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new HttpServletRequestWrapperFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("paramFilter");
        return registrationBean;
    }
}
