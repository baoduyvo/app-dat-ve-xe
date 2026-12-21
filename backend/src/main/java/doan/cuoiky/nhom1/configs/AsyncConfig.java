package doan.cuoiky.nhom1.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

  public static final String EMAIL_EXECUTOR = "emailExecutor";

  /** Luồng riêng để gửi email, hàng đợi có giới hạn để máy chủ email chậm không làm đầy bộ nhớ. */
  @Bean(EMAIL_EXECUTOR)
  public ThreadPoolTaskExecutor emailExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(5);
    executor.setQueueCapacity(200);
    executor.setThreadNamePrefix("vexeviet-email-");
    executor.setWaitForTasksToCompleteOnShutdown(true);
    executor.setAwaitTerminationSeconds(20);
    return executor;
  }
}
