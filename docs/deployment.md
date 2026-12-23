# Deployment

How the hosted version of PathFinder runs and how to update it. To run it on your
own computer, see [how-to-run.md](how-to-run.md). The reasons for this setup are
in [ADR 0012](Architecture%20Decision%20Record/0012-deployment.md).

| Part | Host | Address |
|---|---|---|
| Frontend | Vercel | https://pathfinder-viz.vercel.app |
| Backend | Google Cloud Run | https://pathfinder-api-264638491943.northamerica-northeast2.run.app |

The browser only talks to the Vercel address. `frontend/vercel.json` forwards
`/api` requests to Cloud Run.

## Frontend

The Vercel project is `pathfinder-visualizer`, with `frontend` as its root
directory. It deploys automatically: `main` updates the live site, and other
branches get a preview address that requires a Vercel login.

## Backend

The Cloud Run service is `pathfinder-api` in `northamerica-northeast2`.

### Redeploy

Redeploy after any change under `backend/`. You need the
[Google Cloud CLI](https://cloud.google.com/sdk/docs/install), signed in with
access to the project. From the root of an up-to-date `main`:

```bash
gcloud run deploy pathfinder-api --source backend --region northamerica-northeast2 --project <PROJECT_ID>
```

Replace `<PROJECT_ID>` with the Google Cloud project's ID. Cloud Build builds the
image from `backend/Dockerfile`.

### Settings

- **Port:** Cloud Run sets `PORT`, and the app reads it.
- **Access:** the service is public, with no sign-in or rate limit.
- **Maximum instances:** this caps the cost and is not set by the repository. To
  limit the service to 3 instances:

```bash
gcloud run services update pathfinder-api --max 3 --region northamerica-northeast2 --project <PROJECT_ID>
```

## Check a deployment

1. Open https://pathfinder-viz.vercel.app. A message under the playback controls
   should report the path found.
2. Click **Generate Maze**. A new maze should appear and be searched.

## Try the container locally

With Docker installed and port 8080 free, from the root of the repository:

```bash
docker build -t pathfinder-api backend
docker run --rm -p 8080:8080 pathfinder-api
```

## Troubleshooting

| Problem | Likely cause |
|---|---|
| "Request failed (404)" on the live site | The deployed frontend has no `vercel.json` rewrite |
| The first search is slow | The backend was idle and is starting |
| New frontend features fail against the server | The backend has not been redeployed |
