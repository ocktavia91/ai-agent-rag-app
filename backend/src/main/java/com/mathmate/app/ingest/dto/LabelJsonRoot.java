package com.mathmate.app.ingest.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LabelJsonRoot {

	@JsonProperty("raw_data_info")
	private RawDataInfo rawDataInfo;

	@JsonProperty("source_data_info")
	private SourceDataInfo sourceDataInfo;

	@JsonProperty("learning_data_info")
	private List<LearningRow> learningDataInfo;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class RawDataInfo {
		@JsonProperty("raw_data_name")
		private String rawDataName;

		private String date;
		private String publisher;

		@JsonProperty("publication_year")
		private String publicationYear;

		private String school;
		private String grade;
		private String semester;
		private String subject;

		@JsonProperty("revision_year")
		private String revisionYear;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class SourceDataInfo {
		@JsonProperty("source_data_name")
		private String sourceDataName;

		@JsonProperty("2009_achievement_standard")
		private List<String> achievement2009;

		@JsonProperty("2015_achievement_standard")
		private List<String> achievement2015;

		@JsonProperty("2022_achievement_standard")
		private List<String> achievement2022;

		@JsonProperty("level_of_difficulty")
		private String levelOfDifficulty;

		@JsonProperty("types_of_problems")
		private String typesOfProblems;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class LearningRow {
		@JsonProperty("class_num")
		private int classNum;

		@JsonProperty("class_name")
		private String className;

		@JsonProperty("class_info_list")
		private List<ClassInfo> classInfoList;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ClassInfo {
		private String Type;
		private Object Type_value;

		@JsonProperty("text_description")
		private String textDescription;
	}
}
