-- Manual check after: docker compose up -d && run Spring Boot (dev) once for Flyway,
-- or: psql ... -f backend/src/main/resources/db/migration/V1__init_schema.sql (not recommended; prefer Flyway).
--
-- meta.pdf ↔ 컬럼 전체 표는 db/migration/V1__init_schema.sql 파일 상단 주석 참고.
--
-- psql -U rag -d mathmate -h localhost -f scripts/verify_task002.sql

INSERT INTO tb_math_problem_template (
    school, grade, semester, subject, revision_year,
    level_of_difficulty, types_of_problems,
    unit_code, unit_label,
    stem,
    embedding
) VALUES (
    '초등학교', '5', '1', '수학', '2022',
    '중', '주관식',
    'VERIFY-502', '검증용 단원',
    '검증용 더미 문항',
    ('[' || array_to_string(array_fill(0::real, ARRAY[1536]), ',') || ']')::vector(1536)
);

SELECT id, grade, semester, unit_label
FROM tb_math_problem_template
WHERE grade = '5' AND semester = '1' AND unit_code = 'VERIFY-502';

DELETE FROM tb_math_problem_template WHERE unit_code = 'VERIFY-502';
