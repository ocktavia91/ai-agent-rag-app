import { NextResponse } from "next/server";

const defaultBackend = "http://localhost:8080";

export const dynamic = "force-dynamic";

export async function GET() {
	const base =
		process.env.API_INTERNAL_BASE_URL ??
		process.env.NEXT_PUBLIC_API_BASE_URL ??
		defaultBackend;
	const url = `${base.replace(/\/$/, "")}/actuator/health`;
	try {
		const res = await fetch(url, {
			method: "GET",
			cache: "no-store",
			signal: AbortSignal.timeout(10_000),
		});
		const text = await res.text();
		return new NextResponse(text, {
			status: res.status,
			headers: {
				"Content-Type": res.headers.get("content-type") ?? "application/json",
			},
		});
	} catch (e) {
		const message = e instanceof Error ? e.message : String(e);
		return NextResponse.json({ error: message }, { status: 502 });
	}
}
