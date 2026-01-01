package cn.acheng1314.annotations;

import cn.acheng1314.config.SwaggerAutoConfiguration;
import org.springframework.context.annotation.Import;


import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import({SwaggerAutoConfiguration.class})
public @interface EnableChengSwagger2 {
}
