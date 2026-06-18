package io.atipera.task;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.StopWatch;

import java.time.Duration;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

@UtilityClass
class TimerUtils {
    @SneakyThrows
    static RestTestClient.ResponseSpec assertThatApiCallDurationBetween(
            final Callable< RestTestClient.ResponseSpec> callable,
            final Duration minDuration,
            final Duration maxDuration
    ) {
        final var stopWatch = new StopWatch();
        final var apiResponse = measureTime(stopWatch, callable);
        assertThat(fetchDuration(stopWatch)).isBetween(minDuration, maxDuration);
        return apiResponse;
    }

    @SneakyThrows
    static <T> T measureTime(
            final StopWatch stopWatch,
            final Callable<T> callable
    ) {
        stopWatch.start();
        final var result = callable.call();
        stopWatch.stop();
        return result;
    }

    static Duration fetchDuration(final StopWatch stopWatch) {
        final var totalTime = stopWatch.getTotalTimeMillis();
        return Duration.ofMillis(totalTime);
    }
}
