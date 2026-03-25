import { test, expect } from "@playwright/test";

const routes = ["/", "/login", "/learn/settings", "/problem"] as const;

function attachPageIssueCollectors(page: import("@playwright/test").Page) {
	const consoleErrors: string[] = [];
	const pageErrors: string[] = [];
	const requestFailed: string[] = [];

	page.on("console", (msg) => {
		if (msg.type() === "error") consoleErrors.push(msg.text());
	});
	page.on("pageerror", (err) => pageErrors.push(err.message));
	page.on("requestfailed", (req) => {
		requestFailed.push(`${req.method()} ${req.url()} — ${req.failure()?.errorText ?? "unknown"}`);
	});

	return { consoleErrors, pageErrors, requestFailed };
}

for (const path of routes) {
	test.describe(`route ${path}`, () => {
		test("no console errors, page errors, or failed navigations", async ({ page }) => {
			const issues = attachPageIssueCollectors(page);
			const response = await page.goto(path, { waitUntil: "load", timeout: 30_000 });
			expect(response, `navigation to ${path}`).not.toBeNull();
			expect(response!.ok(), `HTTP ${response!.status()} for ${path}`).toBeTruthy();
			await page.waitForTimeout(800);

			expect.soft(issues.consoleErrors, `console errors on ${path}:\n${issues.consoleErrors.join("\n")}`).toEqual([]);
			expect.soft(issues.pageErrors, `page errors on ${path}:\n${issues.pageErrors.join("\n")}`).toEqual([]);
			// Next.js / Turbopack may prefetch; only fail on same-origin hard failures if any
			const criticalFails = issues.requestFailed.filter((l) => {
				const sameOrigin =
					l.includes("localhost:3001") ||
					l.includes("127.0.0.1:3001") ||
					l.includes("localhost:3000") ||
					l.includes("127.0.0.1:3000");
				return sameOrigin && !l.includes("favicon");
			});
			expect.soft(criticalFails, `failed same-origin requests on ${path}`).toEqual([]);
		});
	});
}
