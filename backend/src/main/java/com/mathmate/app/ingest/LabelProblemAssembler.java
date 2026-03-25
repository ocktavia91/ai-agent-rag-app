package com.mathmate.app.ingest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.mathmate.app.domain.AchievementRef;
import com.mathmate.app.domain.MathProblemTemplate;
import com.mathmate.app.ingest.dto.LabelJsonRoot;

@Component
public class LabelProblemAssembler {

	private static final Pattern CODE_BRACKET = Pattern.compile("\\[([^\\]]+)\\]");

	/**
	 * 라벨 "5학년" → DB CHECK 값 "5".
	 */
	public static String normalizeGrade(String grade) {
		if (grade == null || grade.isBlank()) {
			return "5";
		}
		String g = grade.replace(" ", "").replace("학년", "");
		return g.matches("[1-6]") ? g : grade.trim().replace("학년", "").trim();
	}

	/**
	 * "1학기" → "1", "2학기" → "2", 그 외 "공통" 등.
	 */
	public static String normalizeSemester(String semester) {
		if (semester == null || semester.isBlank()) {
			return "공통";
		}
		String s = semester.replace(" ", "");
		if (s.contains("1학기")) {
			return "1";
		}
		if (s.contains("2학기")) {
			return "2";
		}
		if ("공통".equals(s)) {
			return "공통";
		}
		String digits = s.replaceAll("[^12]", "");
		if ("1".equals(digits) || "2".equals(digits)) {
			return digits;
		}
		return "공통";
	}

	public MathProblemTemplate buildTemplate(LabelJsonRoot root) {
		if (root.getRawDataInfo() == null || root.getSourceDataInfo() == null) {
			throw new IllegalArgumentException("raw_data_info / source_data_info required");
		}
		var raw = root.getRawDataInfo();
		var src = root.getSourceDataInfo();

		MathProblemTemplate t = new MathProblemTemplate();
		t.setRawDataName(raw.getRawDataName());
		t.setAcquiredDate(parseDate(raw.getDate()));
		t.setPublisher(raw.getPublisher());
		t.setPublicationYear(raw.getPublicationYear());
		t.setSchool(raw.getSchool());
		t.setGrade(normalizeGrade(raw.getGrade()));
		t.setSemester(normalizeSemester(raw.getSemester()));
		t.setSubject(raw.getSubject());
		t.setRevisionYear(raw.getRevisionYear());

		t.setSourceDataName(src.getSourceDataName());
		t.setLevelOfDifficulty(src.getLevelOfDifficulty());
		t.setTypesOfProblems(src.getTypesOfProblems());

		Map<String, List<String>> byClass = collectByClassName(root);
		String stem = joinClassTexts(byClass, "문항(텍스트)", "문항(이미지)");
		String answer = joinClassTexts(byClass, "정답(텍스트)", "정답(이미지)");
		String wrong = joinClassTexts(byClass, "오답(텍스트)", "오답(이미지)");
		String explanation = joinClassTexts(byClass, "해설(텍스트)", "해설(이미지)");

		if (stem.isBlank()) {
			stem = "(문항 텍스트 없음)";
		}
		t.setStem(stem);
		t.setAnswerText(answer.isBlank() ? null : answer);
		t.setWrongOptionsText(wrong.isBlank() ? null : wrong);
		t.setExplanationText(explanation.isBlank() ? null : explanation);

		parseUnitFromStandards(t, src.getAchievement2022());

		addAchievementRefs(t, src.getAchievement2009(), "2009");
		addAchievementRefs(t, src.getAchievement2015(), "2015");
		addAchievementRefs(t, src.getAchievement2022(), "2022");

		Map<String, Object> ann = new LinkedHashMap<>();
		ann.put("learning_data_info", root.getLearningDataInfo());
		t.setAnnotationJson(ann);

		return t;
	}

	public String buildEmbeddingText(MathProblemTemplate t, LabelJsonRoot root) {
		StringBuilder sb = new StringBuilder();
		sb.append(t.getStem());
		if (root.getSourceDataInfo() != null && root.getSourceDataInfo().getAchievement2022() != null) {
			for (String line : root.getSourceDataInfo().getAchievement2022()) {
				if (line != null && line.trim().length() > 2) {
					sb.append('\n').append(line.trim());
					break;
				}
			}
		}
		if (t.getExplanationText() != null && !t.getExplanationText().isBlank()) {
			String ex = t.getExplanationText();
			sb.append('\n').append(ex.length() > 1500 ? ex.substring(0, 1500) : ex);
		}
		String out = sb.toString();
		return out.length() > 8000 ? out.substring(0, 8000) : out;
	}

	private static LocalDate parseDate(String date) {
		if (date == null || date.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(date.trim());
		}
		catch (DateTimeParseException e) {
			return null;
		}
	}

	private static Map<String, List<String>> collectByClassName(LabelJsonRoot root) {
		Map<String, List<String>> map = new LinkedHashMap<>();
		if (root.getLearningDataInfo() == null) {
			return map;
		}
		for (var row : root.getLearningDataInfo()) {
			if (row.getClassInfoList() == null) {
				continue;
			}
			String cn = row.getClassName();
			for (var info : row.getClassInfoList()) {
				if (info.getTextDescription() == null || info.getTextDescription().isBlank()) {
					continue;
				}
				map.computeIfAbsent(cn, k -> new ArrayList<>()).add(info.getTextDescription().trim());
			}
		}
		return map;
	}

	private static String joinClassTexts(Map<String, List<String>> byClass, String... classNames) {
		StringBuilder sb = new StringBuilder();
		for (String key : classNames) {
			List<String> parts = byClass.get(key);
			if (parts == null) {
				continue;
			}
			for (String p : parts) {
				if (p == null || p.isBlank()) {
					continue;
				}
				if (sb.length() > 0) {
					sb.append('\n');
				}
				sb.append(p);
			}
		}
		return sb.toString();
	}

	private static void parseUnitFromStandards(MathProblemTemplate t, List<String> lines2022) {
		if (lines2022 == null) {
			return;
		}
		for (String line : lines2022) {
			if (line == null) {
				continue;
			}
			Matcher m = CODE_BRACKET.matcher(line);
			if (m.find()) {
				t.setUnitCode(m.group(1).trim());
				String rest = line.replaceFirst("\\[[^\\]]+\\]\\s*", "").trim();
				t.setUnitLabel(rest.length() > 200 ? rest.substring(0, 200) : rest);
				return;
			}
		}
	}

	private static void addAchievementRefs(MathProblemTemplate t, List<String> lines, String year) {
		if (lines == null) {
			return;
		}
		for (String line : lines) {
			if (line == null) {
				continue;
			}
			String s = line.trim();
			if (s.length() <= 1) {
				continue;
			}
			AchievementRef r = new AchievementRef();
			r.setProblemTemplate(t);
			r.setCurriculumYear(year);
			r.setStandardText(s);
			t.getAchievementRefs().add(r);
		}
	}
}
