import Link from "next/link";

export default function ProblemPage() {
	return (
		<main className="mx-auto max-w-3xl px-4 py-12">
			<h1 className="text-xl font-semibold">문제 풀이</h1>
			<p className="mt-2 text-sm text-zinc-600 dark:text-zinc-400">
				SSE·LaTeX 렌더링·튜터 피드백은 Task 008에서 연동합니다.
			</p>
			<p className="mt-8 text-sm">
				<Link href="/login" className="text-blue-600 underline dark:text-blue-400">
					← 로그인으로
				</Link>
			</p>
		</main>
	);
}
