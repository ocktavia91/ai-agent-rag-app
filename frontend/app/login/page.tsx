import Link from "next/link";

export default function LoginPage() {
	return (
		<main className="mx-auto max-w-md px-4 py-12">
			<h1 className="text-xl font-semibold">로그인 / 회원가입</h1>
			<p className="mt-2 text-sm text-zinc-600 dark:text-zinc-400">
				Task 007에서 JWT·폼 UI를 연동합니다. 백엔드 스텁:{" "}
				<code className="rounded bg-zinc-200 px-1 dark:bg-zinc-800">POST /api/auth/login</code>
			</p>
			<p className="mt-6 text-sm">
				<Link href="/learn/settings" className="text-blue-600 underline dark:text-blue-400">
					다음: 학습 조건 설정 →
				</Link>
			</p>
		</main>
	);
}
