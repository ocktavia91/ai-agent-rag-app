"use client";

import { useEffect, useState } from "react";

/** 브라우저 → 동일 출처 `/api/health` → 서버에서 백엔드 actuator 호출 (CORS·프론트 포트 무관) */
export function ApiHealthProbe() {
	const [state, setState] = useState<"idle" | "loading" | "ok" | "error">("idle");
	const [message, setMessage] = useState("");

	useEffect(() => {
		setState("loading");
		fetch("/api/health", { method: "GET", credentials: "same-origin" })
			.then(async (res) => {
				const text = await res.text();
				if (!res.ok) {
					setState("error");
					setMessage(`${res.status} ${text.slice(0, 200)}`);
					return;
				}
				setState("ok");
				setMessage(text.slice(0, 500));
			})
			.catch((e: Error) => {
				setState("error");
				setMessage(e.message);
			});
	}, []);

	if (state === "idle" || state === "loading") {
		return <p className="text-zinc-500">확인 중…</p>;
	}
	if (state === "error") {
		return (
			<p className="text-red-600 dark:text-red-400">
				실패: {message} (백엔드 기동·CORS·<code>.env.local</code> 를 확인)
			</p>
		);
	}
	return (
		<pre className="max-h-40 overflow-auto rounded bg-zinc-100 p-2 text-xs dark:bg-zinc-800">
			{message}
		</pre>
	);
}
