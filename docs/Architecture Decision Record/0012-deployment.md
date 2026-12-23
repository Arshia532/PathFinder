# 0012: Deployment to Vercel and Cloud Run

Status: Implemented. The frontend is hosted on Vercel and the backend on Google
Cloud Run. Vercel forwards `/api` requests to the backend.

## Context

PathFinder ran only on a developer's own computer. The two parts have different
hosting needs: the frontend builds to static files, while the backend is a Java 26
server that must be running to answer requests (see [0006](0006-http-api.md)).

In development, the Vite server forwards `/api` to the backend, so the browser
sees a single address. The hosted app should work the same way.

## Decision

- Host the frontend on Vercel, with `frontend/` as the project's root directory.
- Host the backend on Cloud Run in `northamerica-northeast2`, as a container
  built from `backend/Dockerfile`. The first stage builds the jar with JDK 26.
  The second holds only the Java runtime and the jar, and lets the heap use up to
  75% of the container's memory.
- Read the server port from `PORT`, which Cloud Run sets, and keep `8080` as the
  default for local runs.
- Forward `/api` requests to Cloud Run with a rewrite in `frontend/vercel.json`.
  The browser still sees one address, so the backend needs no CORS settings and
  the frontend code needs no backend address. Calling Cloud Run directly from
  the browser would need both.
- While the first search is pending, tell the user that the server may be waking
  up.

The steps to redeploy and the service settings are in
[deployment.md](../deployment.md).

## Consequences

- Vercel deploys the frontend on every push. The repository does not deploy the
  backend, so after a change to the API it must be redeployed, or the two parts
  will disagree.
- When the backend has been idle, Cloud Run may stop it, and the next request
  waits for Java to start again.
- Preview deployments of every branch call the same backend. A branch that
  changes the API cannot be fully tried in its preview.
- The backend is public and can also be called without going through Vercel.
  It has no rate limit. Map sizes from 10 to 50 bound the cost of a search, and
  Cloud Run's maximum number of instances bounds the total cost.
- The backend's address is written in `frontend/vercel.json`. A new Cloud Run
  service means updating it.
- The image build skips the tests, which continuous integration runs on every
  pull request.

## Verification

Checked on 2026-12-23, before the deployment was merged:

- `clean verify` passed on JDK 26 in continuous integration, and the frontend
  passed `npm run build` and `npm run lint`.
- The image built from the Dockerfile listened on the port given in `PORT` and,
  limited to 512 MB of memory, generated a maze and ran all four algorithms.
- The Cloud Run service generated a maze and ran a bidirectional A* search.
