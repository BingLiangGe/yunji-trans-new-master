/**
 *
 */
package cn.acheng1314.app.security.server;

import cn.acheng1314.app.constants.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.redis.RedisTokenStore;

/**
 * @author guaniuqaq
 *
 */
@Configuration
public class TokenStoreConfig {

    /**
     * 使用redis存储token的配置，只有在yunji.security.oauth2.tokenStore配置为redis时生效
     * @author guaniuqaq
     *
     */
    @Configuration
    @ConditionalOnProperty(prefix = "yunji.security.oauth2", name = "tokenStore", havingValue = "redis")
    public static class RedisConfig {

        @Autowired
        private RedisConnectionFactory redisConnectionFactory;

        /**
         * @return
         */
        @Bean
        public TokenStore redisTokenStore() {
            RedisTokenStore redisTokenStore = new RedisTokenStore(redisConnectionFactory);
            redisTokenStore.setPrefix(AppConstants.APP_REDIS_GLOBAL_PREFIX);
//			redisTokenStore.setAuthenticationKeyGenerator(new YunJiAuthenticationKeyGenerator());
            return redisTokenStore;
        }

    }

//	/**
//	 * 使用jwt时的配置，默认生效
//	 *
//	 * @author guaniuqaq
//	 *
//	 */
//	@Configuration
//	@ConditionalOnProperty(prefix = "yunji.security.oauth2", name = "tokenStore", havingValue = "jwt", matchIfMissing = true)
//	public static class JwtConfig {
//
//		@Autowired
//		private SecurityProperties securityProperties;
//
//		/**
//		 * @return
//		 */
//		@Bean
//		public TokenStore jwtTokenStore() {
//			return new JwtTokenStore(jwtAccessTokenConverter());
//		}
//
//		/**
//		 * @return
//		 */
//		@Bean
//		public JwtAccessTokenConverter jwtAccessTokenConverter(){
//			JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
//	        converter.setSigningKey(securityProperties.getOauth2().getJwtSigningKey());
//	        return converter;
//		}
//
//		/**
//		 * @return
//		 */
//		@Bean
//		@ConditionalOnBean(TokenEnhancer.class)
//		public TokenEnhancer jwtTokenEnhancer(){
//			return new TokenJwtEnhancer();
//		}
//
//	}


}
