-- 코사인 거리(<=>) + HNSW. 대용량/무중단 배포 시에는 트랜잭션 밖에서
-- CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_math_problem_template_embedding_hnsw ...
-- 를 수동 실행하고 Flyway baseline/생략 전략을 검토할 것.

CREATE INDEX IF NOT EXISTS idx_math_problem_template_embedding_hnsw
    ON tb_math_problem_template
    USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 64);
