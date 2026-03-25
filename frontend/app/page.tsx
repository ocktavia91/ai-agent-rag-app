import Link from "next/link";

export default function Home() {
	return (
		<main className="mx-auto max-w-3xl px-4 py-12">
			<h1 className="text-2xl font-semibold tracking-tight">AI 수학 메이트</h1>
			<p className="mt-2 text-sm text-zinc-600 dark:text-zinc-400">
				PRD 기준 MVP 플로우: 로그인 → 학습 조건 설정 → 문제 풀이 (현재는 라우트·플레이스홀더만
				연결됨)
			</p>
			<ul className="mt-8 list-inside list-disc space-y-2 text-sm">
				<li>
					<Link href="/login" className="text-blue-600 underline dark:text-blue-400">
						로그인/회원가입
					</Link>
				</li>
				<li>
					<Link
						href="/learn/settings"
						className="text-blue-600 underline dark:text-blue-400"
					>
						학습 조건 설정
					</Link>
				</li>
				<li>
					<Link href="/problem" className="text-blue-600 underline dark:text-blue-400">
						문제 풀이
					</Link>
				</li>
			</ul>
		</main>
	);
}
