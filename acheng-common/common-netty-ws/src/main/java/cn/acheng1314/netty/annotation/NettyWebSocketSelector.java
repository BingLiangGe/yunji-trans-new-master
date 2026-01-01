package cn.acheng1314.netty.annotation;


import cn.acheng1314.netty.standard.ServerEndpointExporter;
import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.Ordered;
import org.springframework.core.type.AnnotationMetadata;

public class NettyWebSocketSelector implements ImportSelector, Ordered {

    @Override
    public String[] selectImports(AnnotationMetadata importingClassMetadata) {
        return of(ServerEndpointExporter.class.getName());
    }

    @SafeVarargs
    private static <T> T[] of(T... values) {
        return values;
    }

    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }
}
