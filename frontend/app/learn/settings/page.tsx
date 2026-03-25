import Link from "next/link";
import { ApiHealthProbe } from "./ApiHealthProbe";

export default function LearnSettingsPage() {
	return (
		<main className="mx-auto max-w-3xl px-4 py-12">
			<h1 className="text-xl font-semibold">학습 조건 설정</h1>
			<p className="mt-2 text-sm text-zinc-600 dark:text-zinc-400">
				학년·학기·단원·난이도 선택 후 RAG API 호출 (F001, Task 007에서 구현).
			</p>
			<section className="mt-8 rounded-lg border border-zinc-200 bg-white p-4 text-sm dark:border-zinc-800 dark:bg-zinc-900">
				<h2 className="font-medium text-zinc-800 dark:text-zinc-200">백엔드 헬스 (CORS 스모크)</h2>
				<p className="mt-1 text-zinc-600 dark:text-zinc-400">
					동일 출처 <code className="rounded bg-zinc-100 px-1 dark:bg-zinc-800">/api/health</code> 가 서버에서
					백엔드 <code className="rounded bg-zinc-100 px-1 dark:bg-zinc-800">/actuator/health</code> 를
					프록시합니다. (
					<code className="rounded bg-zinc-100 px-1 dark:bg-zinc-800">NEXT_PUBLIC_API_BASE_URL</code> /{" "}
					<code className="rounded bg-zinc-100 px-1 dark:bg-zinc-800">API_INTERNAL_BASE_URL</code>)
				</p>
				<div className="mt-3">
					<ApiHealthProbe />
				</div>
			</section>
			<p className="mt-8 text-sm">
				<Link href="/problem" className="text-blue-600 underline dark:text-blue-400">
					다음: 문제 풀이 →
				</Link>
			</p>
		</main>
	);
}
