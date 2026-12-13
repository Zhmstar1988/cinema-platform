package com.cinema.screening.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
@EnableAspectJAutoProxy(exposeProxy = true)
public class ScreeningConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /** Atomic seat reserve Lua: returns count on success; -1=seat sold; -2=lock conflict */
    @Bean
    public DefaultRedisScript<Long> seatReserveScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/seat_reserve.lua"));
        script.setResultType(Long.class);
        return script;
    }

    /** Seat release Lua: returns 1 */
    @Bean
    public DefaultRedisScript<Long> seatReleaseScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/seat_release.lua"));
        script.setResultType(Long.class);
        return script;
    }

    /** Screening hall/date conflict lock Lua: 1=acquired, 0=conflict */
    @Bean
    public DefaultRedisScript<Long> screeningLockScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/screening_lock.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
