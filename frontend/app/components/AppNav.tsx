import Link from "next/link";

export function AppNav() {
	return (
		<nav className="border-b border-zinc-200 bg-white/90 backdrop-blur dark:border-zinc-800 dark:bg-zinc-950/90">
			<div className="mx-auto flex max-w-3xl flex-wrap gap-x-6 gap-y-2 px-4 py-3 text-sm font-medium text-zinc-800 dark:text-zinc-200">
				<Link href="/" className="hover:text-zinc-500 dark:hover:text-zinc-400">
					홈
				</Link>
				<Link href="/login" className="hover:text-zinc-500 dark:hover:text-zinc-400">
					로그인
				</Link>
				<Link href="/learn/settings" className="hover:text-zinc-500 dark:hover:text-zinc-400">
					학습 조건 설정
				</Link>
				<Link href="/problem" className="hover:text-zinc-500 dark:hover:text-zinc-400">
					문제 풀이
				</Link>
			</div>
		</nav>
	);
}
