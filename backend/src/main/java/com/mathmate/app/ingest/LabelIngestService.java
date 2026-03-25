package com.mathmate.app.ingest;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathmate.app.domain.AchievementRef;
import com.mathmate.app.domain.EmbeddingDimensions;
import com.mathmate.app.domain.MathProblemTemplate;
import com.mathmate.app.ingest.dto.LabelJsonRoot;
import com.mathmate.app.repo.MathProblemTemplateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabelIngestService {

	private final ObjectMapper objectMapper;
	private final MathProblemTemplateRepository templateRepository;
	private final LabelProblemAssembler assembler;
	private final ObjectProvider<EmbeddingModel> embeddingModelProvider;

	/**
	 * @return true 처리(또는 dry-run), false 학기 필터로 스킵
	 */
	@Transactional
	public boolean ingestFile(Path path, MathIngestProperties props) throws IOException {
		LabelJsonRoot root = objectMapper.readValue(path.toFile(), LabelJsonRoot.class);
		MathProblemTemplate staged = assembler.buildTemplate(root);

		if (!props.getSemesterFilter().isBlank()
				&& !props.getSemesterFilter().equals(staged.getSemester())) {
			return false;
		}

		if (props.isDryRun()) {
			log.info("[dry-run] {} grade={} semester={} src={}",
					path.getFileName(), staged.getGrade(), staged.getSemester(), staged.getSourceDataName());
			return true;
		}

		String key = staged.getSourceDataName();
		if (key == null || key.isBlank()) {
			throw new IllegalArgumentException("source_data_name missing: " + path);
		}

		MathProblemTemplate entity = templateRepository.findBySourceDataName(key).orElseGet(MathProblemTemplate::new);
		copyScalars(entity, staged);

		entity.getAchievementRefs().clear();
		templateRepository.flush();

		for (AchievementRef r : new ArrayList<>(staged.getAchievementRefs())) {
			AchievementRef copy = new AchievementRef();
			copy.setProblemTemplate(entity);
			copy.setCurriculumYear(r.getCurriculumYear());
			copy.setStandardText(r.getStandardText());
			entity.getAchievementRefs().add(copy);
		}
		staged.getAchievementRefs().clear();

		EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
		if (embeddingModel == null) {
			throw new IllegalStateException("EmbeddingModel 빈이 없습니다. OPENAI_API_KEY 와 spring.ai.openai 설정을 확인하세요.");
		}
		String embedText = assembler.buildEmbeddingText(entity, root);
		float[] vector = embeddingModel.embed(embedText);
		if (vector.length != EmbeddingDimensions.DIMENSION) {
			throw new IllegalStateException("임베딩 차원 불일치: 기대 " + EmbeddingDimensions.DIMENSION + " 실제 " + vector.length);
		}
		entity.setEmbedding(vector);

		templateRepository.save(entity);
		return true;
	}

	private static void copyScalars(MathProblemTemplate target, MathProblemTemplate source) {
		target.setRawDataName(source.getRawDataName());
		target.setSourceDataName(source.getSourceDataName());
		target.setAcquiredDate(source.getAcquiredDate());
		target.setPublisher(source.getPublisher());
		target.setPublicationYear(source.getPublicationYear());
		target.setSchool(source.getSchool());
		target.setGrade(source.getGrade());
		target.setSemester(source.getSemester());
		target.setSubject(source.getSubject());
		target.setRevisionYear(source.getRevisionYear());
		target.setLevelOfDifficulty(source.getLevelOfDifficulty());
		target.setTypesOfProblems(source.getTypesOfProblems());
		target.setUnitCode(source.getUnitCode());
		target.setUnitLabel(source.getUnitLabel());
		target.setStem(source.getStem());
		target.setAnswerText(source.getAnswerText());
		target.setExplanationText(source.getExplanationText());
		target.setWrongOptionsText(source.getWrongOptionsText());
		target.setAnnotationJson(source.getAnnotationJson());
	}
}
