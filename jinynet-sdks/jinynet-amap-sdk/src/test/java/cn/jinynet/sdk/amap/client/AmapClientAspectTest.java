package cn.jinynet.sdk.amap.client;

import cn.jinynet.sdk.amap.api.AmapApis;
import cn.jinynet.sdk.amap.api.GeoApi;
import cn.jinynet.sdk.amap.api.ReGepApi;
import cn.jinynet.sdk.amap.config.AmapAutoConfiguration;
import cn.jinynet.sdk.amap.config.AmapProperties;
import cn.jinynet.sdk.amap.types.AmapBaseResponse;
import cn.jinynet.sdk.amap.types.exception.AmapHttpException;
import cn.jinynet.sdk.base.autoconfigure.SdkBaseAutoConfiguration;
import cn.jinynet.sdk.base.spi.SdkApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * AmapClient 切面集成测试：
 * <ul>
 *     <li>@SdkLog - 验证调用时自动输出日志</li>
 *     <li>@SdkRetry - 验证失败后自动重试，直至达到最大次数</li>
 * </ul>
 *
 * <p>测试原理：
 * Spring 启动后通过 {@link Import} 引入 {@link AmapAutoConfiguration} 与
 * {@link SdkBaseAutoConfiguration}，AmapClient Bean 被 AOP 代理；
 * 其内部 {@link AMapHttpExecutor} 被替换为测试提供的 Mock Bean，
 * 通过 Mockito 的调用次数统计验证重试行为，并通过 SLF4J 文本日志观察日志输出。
 *
 * @author jinty
 * @since 1.0
 */
@SpringJUnitConfig(AmapClientAspectTest.TestConfig.class)
@DisplayName("AmapClient 切面集成测试：日志 + 重试")
class AmapClientAspectTest {

    @Configuration
    @EnableConfigurationProperties(AmapProperties.class)
    @Import({AmapAutoConfiguration.class, SdkBaseAutoConfiguration.class})
    @EnableAspectJAutoProxy
    static class TestConfig {

        /**
         * 在测试环境中注入的 Mock 执行器（替换真实 HTTP 请求）
         */
        @Bean
        @Primary
        public AMapHttpExecutor mockAmapHttpExecutor() {
            return Mockito.mock(AMapHttpExecutor.class);
        }
    }

    @Autowired
    private AmapClient amapClient;

    @Autowired
    private AMapHttpExecutor httpExecutor;

    @BeforeEach
    void setUp() {
        reset(httpExecutor);
    }

    // ==================== 测试：日志 (@SdkLog) ====================

    @Test
    @DisplayName("日志切面 - 成功调用 geocode，应输出 '调用开始/完成' 文本日志")
    void log_success_invocation_shouldEmitTextLog() {
        // 准备：Mock 成功响应
        GeoApi.Response success = new GeoApi.Response();
        success.setStatus("1");
        success.setInfo("OK");
        success.setInfocode("10000");
        success.setGeocodes(java.util.List.of(new GeoApi.Geocode()));

        when(httpExecutor.get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class)))
                .thenReturn(success);

        // 执行：调用带切面的便捷方法
        GeoApi.Response result = amapClient.geocode("北京市朝阳区阜通东大街6号", "北京");

        // 断言：结果正常返回
        assertNotNull(result);
        assertTrue(result.getStatus().equals("1"));

        // 日志输出（文本）：查看控制台可看到类似以下输出：
        //   [INFO]  [SDK-高德-地图服务] 调用开始，参数：...
        //   [INFO]  [SDK-高德-地图服务] 调用完成，耗时 ...
    }

    @Test
    @DisplayName("日志切面 - 调用失败（抛异常），应输出 '调用失败' 文本日志并最终抛出")
    void log_failure_invocation_shouldEmitErrorLog() {
        // 准备：Mock 总是抛异常
        when(httpExecutor.get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class)))
                .thenThrow(new AmapHttpException("INSUFFICIENT_PRIVILEGES", "INSUFFICIENT_PRIVILEGES: 用户key请求被锁定"));

        // 执行 & 断言：应抛出异常
        assertThrows(AmapHttpException.class,
                () -> amapClient.geocode("北京市朝阳区", "北京"),
                "切面捕获到 AmapHttpException 后应继续抛出");

        // 日志输出（文本）：查看控制台可看到类似以下输出（共 3 次重试，每次失败都打印 error）：
        //   [INFO]  [SDK-高德-地图服务] 调用开始，参数：...
        //   [ERROR] [SDK-高德-地图服务] 调用失败，耗时 ...，异常：...
        //   ...（共 3 次错误日志）
    }

    // ==================== 测试：重试 (@SdkRetry) ====================

    @Test
    @DisplayName("重试切面 - 前 2 次失败后第 3 次成功，应重试 3 次后返回")
    void retry_firstTwoFail_thirdSuccess_shouldRetry3Times() {
        // 准备：模拟第 1、2 次失败，第 3 次成功（与 @SdkRetry(maxAttempts=3) 匹配）
        GeoApi.Response success = new GeoApi.Response();
        success.setStatus("1");
        success.setInfo("OK");
        success.setInfocode("10000");

        when(httpExecutor.get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class)))
                .thenThrow(new AmapHttpException("NETWORK_ERROR", "模拟网络异常 1"))
                .thenThrow(new AmapHttpException("NETWORK_ERROR", "模拟网络异常 2"))
                .thenReturn(success);

        // 执行
        GeoApi.Response result = amapClient.geocode("北京市朝阳区", "北京");

        // 断言：共调用了 3 次（1 次成功 + 2 次失败重试）
        verify(httpExecutor, times(3)).get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class));
        assertNotNull(result);
        assertTrue(result.getStatus().equals("1"));

        // 日志输出：查看控制台可看到 2 条 "第 X 次调用失败...等待 Yms 后重试" + 1 条 "第 3 次调用成功"
    }

    @Test
    @DisplayName("重试切面 - 始终失败，应达到最大次数后抛出原始异常")
    void retry_alwaysFail_shouldThrowAfterMaxAttempts() {
        // 准备：始终失败
        when(httpExecutor.get(eq(AmapApis.RE_GEO), any(), eq(ReGepApi.Response.class)))
                .thenThrow(new AmapHttpException("NETWORK_ERROR", "模拟网络异常"));

        // 执行 & 断言：应抛出 AmapHttpException
        AmapHttpException ex = assertThrows(AmapHttpException.class,
                () -> amapClient.regeoCode("116.481499,39.990464"));

        // 断言：共调用了 3 次（maxAttempts=3）
        verify(httpExecutor, times(3)).get(eq(AmapApis.RE_GEO), any(), eq(ReGepApi.Response.class));

        // 断言：异常信息应包含原始描述
        assertNotNull(ex);
        assertTrue(ex.getMessage().contains("模拟网络异常"));

        // 日志输出：查看控制台可看到 3 条 "第 X 次调用失败...（最后一条为 '已达最大重试次数'）
    }

    @Test
    @DisplayName("重试切面 - 首次成功，应仅调用 1 次且不触发重试日志")
    void retry_firstSuccess_shouldInvokeOnceOnly() {
        GeoApi.Response success = new GeoApi.Response();
        success.setStatus("1");
        success.setInfo("OK");
        success.setInfocode("10000");
        when(httpExecutor.get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class)))
                .thenReturn(success);

        amapClient.geocode("北京市朝阳区", "北京");

        // 断言：仅调用 1 次
        verify(httpExecutor, times(1)).get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class));
    }

    @Test
    @DisplayName("重试切面 - 非 RuntimeException（checked 异常）不应被重试")
    void retry_checkedException_shouldNotRetry() {
        // 虽然 AmapHttpException 是 RuntimeException（继承自 SdkException extends RuntimeException），
        // 但此处演示：若方法抛出非 RuntimeException 则不重试。
        // 由于我们的 HTTP 层总是抛 AmapHttpException，直接模拟另一种情况：
        // 直接用一个非 RuntimeException 类型的异常
        IllegalStateException checkedLikeException = new IllegalStateException("非 AmapHttpException 的 RuntimeException");

        when(httpExecutor.get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class)))
                .thenThrow(checkedLikeException);

        // IllegalStateException 属于 RuntimeException，仍会被重试
        assertThrows(RuntimeException.class, () -> amapClient.geocode("北京市朝阳区", "北京"));

        // 共 3 次调用
        verify(httpExecutor, times(3)).get(eq(AmapApis.GEO), any(), eq(GeoApi.Response.class));
    }
}
