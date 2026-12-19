package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Break;

import java.time.LocalTime;
import java.util.List;

public record BreakResponse(
        int id,
        LocalTime startTime,
        LocalTime endTime
) {
    public static BreakResponse from(Break workBreak) {
        if (workBreak == null) return null;

        return new BreakResponse(
                workBreak.getId(),
                workBreak.getStartTime(),
                workBreak.getEndTime()
        );
    }

    public static List<BreakResponse> from(List<Break> breaks) {
        if (breaks == null) return null;

        return breaks.stream()
                .map(BreakResponse::from)
                .toList();
    }
}
