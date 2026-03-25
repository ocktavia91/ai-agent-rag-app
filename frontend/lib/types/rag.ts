/**
 * 백엔드 contract.rag 와 동일 필드 (JSON camelCase).
 * meta.pdf: school~revisionYear ≈ raw_data_info; level/types ≈ source_data_info; unit* = UI 단원 키.
 */
export type LearnFilterPayload = {
  school: string;
  grade: string;
  semester: string;
  subject: string;
  revisionYear: string;
  unitCode?: string | null;
  unitLabel?: string | null;
  levelOfDifficulty?: string | null;
  typesOfProblems?: string | null;
};

/** 임베딩 제외 검색 결과 카드 */
export type ProblemTemplateCard = {
  id: number;
  school: string;
  grade: string;
  semester: string;
  subject: string;
  revisionYear: string;
  unitCode?: string | null;
  unitLabel?: string | null;
  levelOfDifficulty: string;
  typesOfProblems: string;
  stem: string;
  /** pgvector 코사인 거리(<=>). 작을수록 유사 */
  cosineDistance?: number | null;
};

/** POST /api/rag/retrieval 요청 (F001) */
export type RetrievalRequest = {
  query: string;
  filter: LearnFilterPayload;
  topK?: number | null;
};

export type RetrievalResponse = {
  results: ProblemTemplateCard[];
};

export type UserLearnEventPayload = {
  problemTemplateId?: number | null;
  generationSessionId?: string | null;
  submittedAnswer?: string | null;
  correct?: boolean | null;
  hintCount: number;
};
