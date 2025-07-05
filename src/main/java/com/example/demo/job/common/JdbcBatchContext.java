package com.example.demo.job.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@RequiredArgsConstructor
public class JdbcBatchContext implements BatchContext {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void put(String key, Object value) {
        if (value instanceof String str)
            putString(key, str);
        else if (value instanceof Integer i)
            putInt(key, i);
        else if (value instanceof Long l)
            putLong(key, l);
        else if (value instanceof Double d)
            putDouble(key, d);
        else if (value instanceof Boolean b)
            putBoolean(key, b);
        else
            putJson(key, value);
    }

    @Override
    public void putString(String key, String value) {
        save(key, "string", value);
    }

    @Override
    public void putInt(String key, int value) {
        save(key, "int", String.valueOf(value));
    }

    @Override
    public void putLong(String key, long value) {
        save(key, "long", String.valueOf(value));
    }

    @Override
    public void putDouble(String key, double value) {
        save(key, "double", String.valueOf(value));
    }

    @Override
    public void putBoolean(String key, boolean value) {
        save(key, "boolean", String.valueOf(value));
    }

    @Override
    public void putJson(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            save(key, "json", json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize JSON for key: " + key, e);
        }
    }

    private void save(String key, String type, String value) {
        jdbcTemplate.update("""
                    INSERT INTO batch_context (context_key, context_type, context_value)
                    VALUES (?, ?, ?)
                    ON CONFLICT (context_key) DO UPDATE
                    SET context_type = EXCLUDED.context_type,
                        context_value = EXCLUDED.context_value,
                        updated_at = now()
                """, key, type, value);
    }

    @Override
    public Object get(String key) {
        String json = getRawValue(key, null);
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize Object for key: " + key, e);
        }
    }

    @Override
    public String getString(String key) {
        return parse(getRawValue(key, "string"), String.class);
    }

    @Override
    public Integer getInt(String key) {
        return parse(getRawValue(key, "int"), Integer.class);
    }

    @Override
    public Long getLong(String key) {
        return parse(getRawValue(key, "long"), Long.class);
    }

    @Override
    public Double getDouble(String key) {
        return parse(getRawValue(key, "double"), Double.class);
    }

    @Override
    public Boolean getBoolean(String key) {
        return parse(getRawValue(key, "boolean"), Boolean.class);
    }

    @Override
    public <T> T getJson(String key, Class<T> clazz) {
        return parse(getRawValue(key, "json"), clazz);
    }

    private String getRawValue(String key, String expectedType) {
        return jdbcTemplate.query("""
                    SELECT context_type, context_value FROM batch_context WHERE context_key = ?
                """, rs -> {
            if (!rs.next())
                throw new NoSuchElementException("No value found for key: " + key);
            String actualType = rs.getString("context_type");
            if (expectedType != null && !actualType.equals(expectedType)) {
                throw new IllegalStateException(
                        "Type mismatch: key=" + key + ", expected=" + expectedType + ", actual=" + actualType);
            }
            return rs.getString("context_value");
        }, key);
    }

    private <T> T parse(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse JSON for type: " + clazz.getSimpleName(), e);
        }
    }

    @Override
    public boolean containsKey(String key) {
        Integer count = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM batch_context WHERE context_key = ?
                """, Integer.class, key);
        return count != null && count > 0;
    }

    @Override
    public void remove(String key) {
        jdbcTemplate.update("DELETE FROM batch_context WHERE context_key = ?", key);
    }

    @Override
    public void clear() {
        jdbcTemplate.update("DELETE FROM batch_context");
    }

    @Override
    public Set<String> keySet() {
        return new HashSet<>(jdbcTemplate.queryForList("""
                    SELECT context_key FROM batch_context
                """, String.class));
    }
}
