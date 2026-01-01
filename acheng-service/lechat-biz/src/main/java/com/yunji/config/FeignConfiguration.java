//package com.yunji.config;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.util.Enumeration;
//
//import javax.servlet.http.HttpServletRequest;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.context.request.RequestContextHolder;
//import org.springframework.web.context.request.ServletRequestAttributes;
//
//import com.yunji.utils.HttpContextUtils;
//
//import feign.RequestInterceptor;
//import feign.RequestTemplate;
//import lombok.extern.slf4j.Slf4j;
//
//@Configuration
//@Slf4j
//public class FeignConfiguration implements RequestInterceptor {
//
////		@Bean
////	    public RequestInterceptor requestInterceptor() {
////	        return new RequestInterceptor() {
////
////
////	        };
////	    }
//
//    @Override
//    public void apply(RequestTemplate template) {
//        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
//                .getRequestAttributes();
//        HttpServletRequest request = attributes.getRequest();
//
//        Enumeration<String> headerNames = request.getHeaderNames();
//        if (headerNames != null) {
//            while (headerNames.hasMoreElements()) {
//                String name = headerNames.nextElement();
//                String values = request.getHeader(name);
//                template.header(name, values);
//            }
//        }
//        Enumeration<String> bodyNames = request.getParameterNames();
//        StringBuffer body = new StringBuffer();
//        if (bodyNames != null) {
//            while (bodyNames.hasMoreElements()) {
//                String name = bodyNames.nextElement();
//                String values = request.getParameter(name);
//                body.append(name).append("=").append(values).append("&");
//            }
//        }
//        if (body.length() != 0) {
////                 body.deleteCharAt(body.length()-1);
////                 template.body(body.toString());
//            log.info("feign interceptor body:{}", body.toString());
//        }
//
//
//        InputStream in;
//        try {
//            in = request.getInputStream();
//            InputStreamReader isr = new InputStreamReader(in);
//            BufferedReader br = new BufferedReader(isr);
//            String str = br.readLine();
//            System.out.println("222222222222=====");
//            System.out.println(str);
//        } catch (IOException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }
//    }
//
//
//}
