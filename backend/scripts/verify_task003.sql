-- Task 003 적재 검증 (Flyway V2 적용 후)
-- psql -U rag -d mathmate -h localhost -f scripts/verify_task003.sql

SELECT COUNT(*) AS problem_rows FROM tb_math_problem_template;

SELECT COUNT(*) AS with_embedding
FROM tb_math_problem_template
WHERE embedding IS NOT NULL;

SELECT id, source_data_name, grade, semester, unit_code
FROM tb_math_problem_template
WHERE grade = '5'
ORDER BY id
LIMIT 5;

SELECT COUNT(*) AS achievement_rows FROM tb_achievement_ref;

-- HNSW는 Task 004에서 데이터 규모·쿼리 패턴에 맞춰 생성 권장. 예시:
-- CREATE INDEX CONCURRENTLY idx_math_problem_template_embedding_hnsw
--   ON tb_math_problem_template USING hnsw (embedding vector_cosine_ops);
