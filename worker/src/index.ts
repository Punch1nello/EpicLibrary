interface Env {
  EPIC_CLIENT_ID?: string;
  EPIC_CLIENT_SECRET: string;
}

const EPIC_TOKEN_URL =
  "https://account-public-service-prod03.ol.epicgames.com/account/api/oauth/token";
const MAX_BODY_BYTES = 8_192;
const ALLOWED_GRANTS = new Set(["authorization_code", "refresh_token"]);

function json(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store, private",
      "Pragma": "no-cache",
      "X-Content-Type-Options": "nosniff",
    },
  });
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/health") {
      return json({ status: "ok" });
    }

    if (request.method !== "POST" || url.pathname !== "/v1/token") {
      return json({ error: "not_found" }, 404);
    }

    if (!env.EPIC_CLIENT_ID || !env.EPIC_CLIENT_SECRET) {
      return json({ error: "auth_service_unavailable" }, 503);
    }

    const contentLength = Number(request.headers.get("content-length") ?? "0");
    if (contentLength > MAX_BODY_BYTES) {
      return json({ error: "request_too_large" }, 413);
    }

    const contentType = request.headers.get("content-type")?.toLowerCase() ?? "";
    if (!contentType.startsWith("application/x-www-form-urlencoded")) {
      return json({ error: "unsupported_content_type" }, 415);
    }

    const rawBody = await request.text();
    if (new TextEncoder().encode(rawBody).byteLength > MAX_BODY_BYTES) {
      return json({ error: "request_too_large" }, 413);
    }

    const fields = new URLSearchParams(rawBody);
    const grantType = fields.get("grant_type") ?? "";
    if (!ALLOWED_GRANTS.has(grantType)) {
      return json({ error: "unsupported_grant_type" }, 400);
    }

    const upstreamFields = new URLSearchParams();
    upstreamFields.set("grant_type", grantType);
    upstreamFields.set("token_type", "eg1");

    if (grantType === "authorization_code") {
      const code = fields.get("code") ?? "";
      if (!code || code.length > 4_096) {
        return json({ error: "invalid_authorization_code" }, 400);
      }
      upstreamFields.set("code", code);
    }
    if (grantType === "refresh_token") {
      const refreshToken = fields.get("refresh_token") ?? "";
      if (!refreshToken || refreshToken.length > 4_096) {
        return json({ error: "invalid_refresh_token" }, 400);
      }
      upstreamFields.set("refresh_token", refreshToken);
    }

    const basic = btoa(`${env.EPIC_CLIENT_ID}:${env.EPIC_CLIENT_SECRET}`);
    let epicResponse: Response;
    try {
      epicResponse = await fetch(EPIC_TOKEN_URL, {
        method: "POST",
        headers: {
          Authorization: `Basic ${basic}`,
          "Content-Type": "application/x-www-form-urlencoded",
          Accept: "application/json",
          "User-Agent": "EpicLibraryAuthProxy/1.0",
        },
        body: upstreamFields,
      });
    } catch {
      return json({ error: "epic_auth_unavailable" }, 502);
    }

    const responseText = await epicResponse.text();
    let epicBody: Record<string, unknown>;
    try {
      epicBody = JSON.parse(responseText) as Record<string, unknown>;
    } catch {
      return json({ error: "invalid_epic_response" }, 502);
    }

    if (!epicResponse.ok) {
      const error = String(epicBody.errorCode ?? epicBody.error ?? "epic_auth_failed");
      return json({ error }, epicResponse.status);
    }

    const accessToken = epicBody.access_token;
    if (typeof accessToken !== "string" || accessToken.length === 0) {
      return json({ error: "invalid_epic_response" }, 502);
    }

    return json({
      access_token: accessToken,
      refresh_token: typeof epicBody.refresh_token === "string" ? epicBody.refresh_token : null,
      expires_in: typeof epicBody.expires_in === "number" ? epicBody.expires_in : 7_200,
    });
  },
};
