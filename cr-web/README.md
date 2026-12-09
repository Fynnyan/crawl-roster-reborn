# Crawl Roster web frontend

## Local development

Configure and start the backend with ``./gradlew :cr-be:bootRun``. See `cr-be/README.md`.

The backend will be available on `http://localhost:8080`

Install and run the frontend with: 
```powershell
pnpm install
pnpm dev
```

Vite serves the frontend on `http://localhost:5173` and proxies
* `/api`
* `/login` 
to the backend. 

This keeps the OAuth session cookie and browser requests on one origin.