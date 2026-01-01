package cn.acheng1314.config;

import com.baomidou.mybatisplus.extension.plugins.PaginationInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.optimize.JsqlParserCountOptimize;

@org.springframework.context.annotation.Configuration
public class MybatisPlusConfig {

    @org.springframework.context.annotation.Bean
    public PaginationInterceptor paginationInterceptor() { // 设置sql的limit为无限制，默认是500
        PaginationInterceptor paginationInterceptor = new PaginationInterceptor().setLimit(-1);
        paginationInterceptor.setCountSqlParser(new JsqlParserCountOptimize(true));
        return paginationInterceptor;
    }
}
