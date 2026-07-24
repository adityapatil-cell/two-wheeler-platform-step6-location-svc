package com.twowheeler.location.dto;

public record PingAckDto(boolean accepted, int nextPingIntervalSecs) {}
