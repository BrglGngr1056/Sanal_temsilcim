package com.sanaltemsilcim.gorev4_academic.catalog;

import static com.sanaltemsilcim.common.ApiProblem.missing;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CatalogRepository {
    private final JdbcTemplate jdbc;

    public CatalogRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> rows(String sql, Object... args) {
        return jdbc.queryForList(sql, args);
    }

    public Map<String, Object> row(String sql, Object... args) {
        List<Map<String, Object>> rows = rows(sql, args);
        if (rows.isEmpty()) {
            throw missing();
        }
        return rows.get(0);
    }

    public <T> List<T> mapped(Class<T> type, String sql, Object... args) {
        return jdbc.query(
                sql, new org.springframework.jdbc.core.BeanPropertyRowMapper<>(type), args);
    }

    public <T> T mappedRow(Class<T> type, String sql, Object... args) {
        List<T> results = mapped(type, sql, args);
        if (results.isEmpty()) {
            throw missing();
        }
        return results.get(0);
    }

    public long id(String sql, Object... args) {
        List<Long> ids = jdbc.queryForList(sql, Long.class, args);
        if (ids.isEmpty()) {
            throw missing();
        }
        return ids.get(0);
    }

    public int update(String sql, Object... args) {
        return jdbc.update(sql, args);
    }

    public boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("select exists (" + sql + ")", Boolean.class, args));
    }

    public void lockSchedule() {
        jdbc.execute("select pg_advisory_xact_lock(41921)");
    }
}
