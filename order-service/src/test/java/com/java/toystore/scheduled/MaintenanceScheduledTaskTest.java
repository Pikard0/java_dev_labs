package com.java.toystore.scheduled;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import static org.assertj.core.api.Assertions.assertThat;

class MaintenanceScheduledTaskTest {

    @Test
    void taskUsesScheduledAndShedLockAnnotations() throws Exception {
        var method = MaintenanceScheduledTask.class.getDeclaredMethod("run");

        assertThat(method.isAnnotationPresent(Scheduled.class)).isTrue();
        assertThat(method.isAnnotationPresent(SchedulerLock.class)).isTrue();
        assertThat(method.getAnnotation(SchedulerLock.class).name()).isEqualTo("toy-store-maintenance");
    }
}
