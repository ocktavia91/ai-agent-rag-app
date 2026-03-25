-- 멱등 적재: 동일 source_data_name 중복 방지
CREATE UNIQUE INDEX IF NOT EXISTS uq_math_problem_template_source_data_name
    ON tb_math_problem_template (source_data_name)
    WHERE source_data_name IS NOT NULL;
