package com.mathmate.app.ingest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * {@code --spring.profiles.active=dev,ingest} 및 {@code MATH_LABEL_DATA_DIR} 로 일괄 적재.
 */
@Component
@Profile("ingest")
@Order(10)
@RequiredArgsConstructor
@Slf4j
public class LabelIngestRunner implements ApplicationRunner {

	private final MathIngestProperties ingestProperties;
	private final LabelIngestService labelIngestService;

	@Override
	public void run(ApplicationArguments args) throws Exception {
		String dir = ingestProperties.getSourceDir();
		if (dir == null || dir.isBlank()) {
			log.warn("math.ingest.source-dir 비어 있음 — MATH_LABEL_DATA_DIR 을 설정한 뒤 다시 실행하세요.");
			return;
		}
		Path root = Path.of(dir);
		if (!Files.isDirectory(root)) {
			log.error("라벨 디렉터리가 없습니다: {}", root.toAbsolutePath());
			return;
		}

		AtomicInteger ok = new AtomicInteger();
		AtomicInteger skipSemester = new AtomicInteger();
		AtomicInteger fail = new AtomicInteger();

		try (Stream<Path> stream = Files.walk(root)) {
			stream.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
					.forEach(path -> {
						try {
							boolean done = labelIngestService.ingestFile(path, ingestProperties);
							if (done) {
								ok.incrementAndGet();
							}
							else {
								skipSemester.incrementAndGet();
							}
						}
						catch (Exception e) {
							fail.incrementAndGet();
							log.error("적재 실패 {}: {}", path, e.getMessage(), e);
						}
					});
		}

		log.info("ingest 완료: 처리(또는 dry-run)={}, 학기필터스킵={}, 실패={}", ok.get(), skipSemester.get(), fail.get());
	}
}
