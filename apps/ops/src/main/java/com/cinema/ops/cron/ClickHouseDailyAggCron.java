package com.cinema.ops.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * ClickHouse 日聚合 Cron - 每天凌晨 3:00 跑前一天数据
 * SQL: SELECT screening_id, COUNT(*) tickets, SUM(amount) revenue FROM ticket t
 *      JOIN orders o ON t.order_id = o.id WHERE DATE(o.create_time) = #{yesterday}
 *      GROUP BY screening_id → INSERT INTO daily_agg
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClickHouseDailyAggCron {

    private final JdbcTemplate clickHouseJdbcTemplate; // 需 ops 模块配 clickhouse 数据源

    @Scheduled(cron = "0 0 3 * * ?")
    public void aggregateDaily() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String dateStr = yesterday.format(DateTimeFormatter.ISO_LOCAL_DATE);
        log.info("[DailyAgg] start for {}", dateStr);

        try {
            // 1) 清空当日已聚合数据 (幂等)
            clickHouseJdbcTemplate.update(
                "ALTER TABLE daily_agg DELETE WHERE stat_date = ?", yesterday);

            // 2) 聚合
            String sql = """
                INSERT INTO daily_agg (stat_date, cinema_id, hall_id, movie_id, screening_id, tickets, revenue, inserted_at)
                SELECT ?::Date AS stat_date,
                       NULL AS cinema_id,
                       NULL AS hall_id,
                       m.id AS movie_id,
                       t.screening_id,
                       COUNT(*) AS tickets,
                       SUM(o.pay_amount) AS revenue,
                       today() AS inserted_at
                FROM ticket t
                JOIN orders o ON t.order_id = o.id
                LEFT JOIN screening s ON t.screening_id = s.id
                LEFT JOIN movie m ON s.movie_id = m.id
                WHERE DATE(o.create_time) = ?
                  AND o.order_status = 'TICKETED'
                GROUP BY m.id, t.screening_id
                """;
            int rows = clickHouseJdbcTemplate.update(sql, yesterday, yesterday);
            log.info("[DailyAgg] {} rows inserted for {}", rows, dateStr);
        } catch (Exception ex) {
            log.error("[DailyAgg] failed for {}", dateStr, ex);
        }
    }
}
