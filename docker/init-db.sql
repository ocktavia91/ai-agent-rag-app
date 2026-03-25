-- 최초 DB 초기화 시에만 실행됨 (/docker-entrypoint-initdb.d)
-- WSL/Linux에서 줄바꿈은 LF 유지 권장(CRLF 시 init 스크립트 오류 가능)
CREATE EXTENSION IF NOT EXISTS vector;
