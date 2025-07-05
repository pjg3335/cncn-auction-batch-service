package com.example.demo.job.common;

import java.util.Set;

public interface BatchContext {
  void put(String key, Object value);

  void putString(String key, String value);

  void putInt(String key, int value);

  void putLong(String key, long value);

  void putDouble(String key, double value);

  void putBoolean(String key, boolean value);

  void putJson(String key, Object value);

  Object get(String key);

  String getString(String key);

  Integer getInt(String key);

  Long getLong(String key);

  Double getDouble(String key);

  Boolean getBoolean(String key);

  <T> T getJson(String key, Class<T> clazz);

  boolean containsKey(String key);

  void remove(String key);

  void clear();

  Set<String> keySet();
}
