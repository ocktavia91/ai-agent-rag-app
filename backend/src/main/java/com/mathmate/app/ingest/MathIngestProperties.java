package com.mathmate.app.ingest;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 라벨 JSON 일괄 적재 설정. 경로는 레포 외부(저작권) — 환경변수로만 지정.
 */
@ConfigurationProperties(prefix = "math.ingest")
@Getter
@Setter
public class MathIngestProperties {

	/**
	 * TL_03 등 라벨 *.json 이 있는 디렉터리 절대/상대 경로.
	 */
	private String sourceDir = "";

	/**
	 * 비우면 전체. "1" 또는 "2" 이면 정규화된 학기가 일치하는 파일만 적재.
	 */
	private String semesterFilter = "";

	private boolean dryRun = false;
}
