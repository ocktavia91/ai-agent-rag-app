# AI 수학 메이트 RAG (MVP 스켈레톤)

교육과정 메타데이터 + RAG 기반 초등 수학 학습 서비스. 상세 요구는 `docs/PRD_RAG.md`, `docs/ROADMAP_RAG.md` 참고.

## 구성

| 경로 | 설명 |
|------|------|
| `compose.yaml` | PostgreSQL + pgvector (로컬) |
| `backend/` | Spring Boot 3.4 API, JWT, JPA |
| `frontend/` | Next.js 15 App Router |

## 한 번에 띄우기

1. **DB**: 레포 루트에서 `docker compose up -d` (WSL 권장, `.env`는 `.env.example` 참고)
2. **API**: `cd backend` 후 `mvn spring-boot:run` (JDK 21, `HELP.md` 참고)
3. **웹**: `cd frontend` 후 `cp .env.local.example .env.local` → `npm run dev` → http://localhost:3000

## 스모크 체크

- API: `GET http://localhost:8080/actuator/health` → `status` UP, DB 연결 시 `db` UP
- CORS: 프론트 **학습 조건 설정** 페이지에서 백엔드 헬스 호출 결과 확인 (백엔드·`.env.local` 필요)
- JWT: `POST http://localhost:8080/api/auth/login` + JSON `{"username":"demo","password":"demo"}` → `accessToken`

## 환경 변수 (참고)

- 백엔드: `JWT_SECRET_BASE64`, `CORS_ALLOWED_ORIGINS`(쉼표 구분, 기본 `http://localhost:3000`)
- 프론트: `NEXT_PUBLIC_API_BASE_URL`(기본 스크립트는 `http://localhost:8080`)

에이전트 규칙: `shrimp-rules.md`
