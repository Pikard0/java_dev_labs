package com.java.toystore.scheduled;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MaintenanceScheduledTask {

    @Scheduled(fixedDelayString = "${toy-store.maintenance.interval-ms:60000}")
    @SchedulerLock(
            name = "toy-store-maintenance",
            lockAtMostFor = "${toy-store.maintenance.lock-at-most:PT5M}",
            lockAtLeastFor = "${toy-store.maintenance.lock-at-least:PT1S}")
    public void run() {
        log.info("Scheduled toy store maintenance started");
    }
}
