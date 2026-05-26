package com.civictn.platform.analytics.dto;

/**
 * One point on the "posts over time" line chart. Serialised as
 * {@code {"date":"2026-05-26","count":3}}.
 */
public record DayCount(String date, long count) {}
