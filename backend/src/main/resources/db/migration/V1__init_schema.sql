-- Math Mate RAG — initial schema (meta.pdf label JSON → relational)
-- Line endings: LF (avoid CRLF in Flyway on Linux/WSL)
--
-- meta.pdf 라벨 키 → 컬럼 (상세):
--   raw_data_info.raw_data_name        → tb_math_problem_template.raw_data_name
--   raw_data_info.date                 → tb_math_problem_template.acquired_date
--   raw_data_info.publisher            → tb_math_problem_template.publisher
--   raw_data_info.publication_year     → tb_math_problem_template.publication_year
--   raw_data_info.school               → tb_math_problem_template.school
--   raw_data_info.grade                → tb_math_problem_template.grade
--   raw_data_info.semester             → tb_math_problem_template.semester
--   raw_data_info.subject              → tb_math_problem_template.subject
--   raw_data_info.revision_year        → tb_math_problem_template.revision_year
--   source_data_info.source_data_name  → tb_math_problem_template.source_data_name
--   source_data_info.level_of_difficulty   → tb_math_problem_template.level_of_difficulty
--   source_data_info.types_of_problems     → tb_math_problem_template.types_of_problems
--   source_data_info.2009_achievement_standard[] → tb_achievement_ref (curriculum_year='2009', standard_text)
--   source_data_info.2015_achievement_standard[] → tb_achievement_ref (curriculum_year='2015', standard_text)
--   source_data_info.2022_achievement_standard[] → tb_achievement_ref (curriculum_year='2022', standard_text)
--   learning_data_info[].class_name + class_info_list (Polygon/Bounding_Box, text_description)
--                                      → stem, answer_text, explanation_text, wrong_options_text (정규화 텍스트) +
--                                        annotation_json (원본 class_info_list JSONB 보존)
--   (PRD UI 단원)                       → unit_code, unit_label (필터·표시용; 성취기준 코드와 별도 가능)
--
-- HNSW on embedding: add after baseline data; tune m/ef_construction in Task 004. Example:
--   CREATE INDEX CONCURRENTLY idx_math_problem_template_embedding_hnsw
--     ON tb_math_problem_template USING hnsw (embedding vector_cosine_ops);

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE tb_app_user (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE tb_math_problem_template (
    id                      BIGSERIAL PRIMARY KEY,
    raw_data_name           VARCHAR(512),
    source_data_name        VARCHAR(512),
    acquired_date           DATE,
    publisher               VARCHAR(128),
    publication_year        VARCHAR(32),
    school                  VARCHAR(32) NOT NULL,
    grade                   VARCHAR(8) NOT NULL,
    semester                VARCHAR(8) NOT NULL,
    subject                 VARCHAR(64) NOT NULL,
    revision_year           VARCHAR(8) NOT NULL,
    level_of_difficulty     VARCHAR(8) NOT NULL,
    types_of_problems       VARCHAR(16) NOT NULL,
    unit_code               VARCHAR(64),
    unit_label              VARCHAR(256),
    stem                    TEXT NOT NULL,
    answer_text             TEXT,
    explanation_text        TEXT,
    wrong_options_text      TEXT,
    embedding               vector(1536),
    annotation_json         JSONB,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_math_problem_school
        CHECK (school IN ('초등학교', '중학교', '고등학교')),
    CONSTRAINT chk_math_problem_grade
        CHECK (grade IN ('1', '2', '3', '4', '5', '6')),
    CONSTRAINT chk_math_problem_semester
        CHECK (semester IN ('1', '2', '공통')),
    CONSTRAINT chk_math_problem_revision_year
        CHECK (revision_year IN ('2009', '2015', '2022')),
    CONSTRAINT chk_math_problem_difficulty
        CHECK (level_of_difficulty IN ('상', '중', '하')),
    CONSTRAINT chk_math_problem_types
        CHECK (types_of_problems IN ('주관식', '객관식'))
);

CREATE TABLE tb_achievement_ref (
    id                      BIGSERIAL PRIMARY KEY,
    problem_template_id     BIGINT NOT NULL REFERENCES tb_math_problem_template (id) ON DELETE CASCADE,
    curriculum_year         VARCHAR(8) NOT NULL,
    standard_text           TEXT NOT NULL,
    CONSTRAINT chk_achievement_curriculum_year
        CHECK (curriculum_year IN ('2009', '2015', '2022'))
);

CREATE TABLE tb_user_learn_hist (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL REFERENCES tb_app_user (id) ON DELETE CASCADE,
    problem_template_id     BIGINT REFERENCES tb_math_problem_template (id) ON DELETE SET NULL,
    generation_session_id   UUID,
    submitted_answer        TEXT,
    is_correct              BOOLEAN,
    hint_count              INT NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_math_problem_template_filter ON tb_math_problem_template (grade, semester, school, revision_year);
CREATE INDEX idx_math_problem_template_unit_code ON tb_math_problem_template (unit_code) WHERE unit_code IS NOT NULL;
CREATE INDEX idx_achievement_ref_template ON tb_achievement_ref (problem_template_id);
CREATE INDEX idx_user_learn_hist_user ON tb_user_learn_hist (user_id);
CREATE INDEX idx_user_learn_hist_template ON tb_user_learn_hist (problem_template_id);
