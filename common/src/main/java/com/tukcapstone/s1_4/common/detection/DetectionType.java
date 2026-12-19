package com.tukcapstone.s1_4.common.detection;

// 탐지 유형, 코드는 API에 쓰고 라벨은 토큰 [라벨_번호]에 씀
public enum DetectionType {

	PERSON("이름"),
	PHONE("전화"),
	RRN("주민번호"),
	EMAIL("이메일"),
	CARD("카드"),
	ACCOUNT("계좌"),
	ADDRESS("주소"),
	ORG("기관"),
	CONFIDENTIAL("기밀");

	private final String tokenLabel;

	DetectionType(String tokenLabel) {
		this.tokenLabel = tokenLabel;
	}

	public String getTokenLabel() {
		return tokenLabel;
	}

}
