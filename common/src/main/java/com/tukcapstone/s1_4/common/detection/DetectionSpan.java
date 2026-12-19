package com.tukcapstone.s1_4.common.detection;

// 탐지 구간, start 포함 end 미포함
// 위치는 코드포인트 기준 -> String.length()나 charAt()의 UTF-16 위치와 다를 수 있음
public record DetectionSpan(
		DetectionType type,
		int start,
		int end,
		String text,
		double score,
		DetectionSource source
) {
}
