# Publish a browser demo

The repository includes a responsive browser client in `web/`. It talks to the existing Spring Boot API; the original JavaFX desktop client remains available. Publish the API and MySQL first, then publish the static web client.

## 1. Put the repository on GitHub

Create a GitHub repository and push this project. Do not commit database passwords, JWT secrets, personal financial data, or a populated local database.

## 2. Deploy the API and MySQL on Railway

Create a Railway project with a MySQL service, then add this repository as a service. Use the repository root as the service root so `railway.toml` can select `backend/Dockerfile`.

Set these API service variables in Railway. Replace `MySQL` in Railway's variable references with the actual name of the MySQL service if it differs:

```text
DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC
DB_USERNAME=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
JWT_SECRET=<base64-encoded random key with at least 32 bytes>
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173
```

Generate a secret locally in PowerShell, and paste only the printed result into Railway's private variable settings:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Generate a public Railway domain for the API. The health check is `/actuator/health`.

## 3. Deploy the web client on Vercel

Import the same GitHub repository in Vercel and set the project root to `web`. This is a static site: leave the build command empty and use `.` as the output directory if Vercel asks for one. After the API has a public domain, edit `web/config.js` and replace the local URL with the Railway API URL, for example:

```js
window.CLARITY_API_URL = "https://clarity-api.up.railway.app";
```

Deploy the Vercel site and copy its public domain. Update the Railway `CORS_ALLOWED_ORIGINS` variable to that exact HTTPS domain, then redeploy the API. The CORS setting accepts a comma-separated list, so local development origins can be retained if desired.

## 4. Prepare the professor demo

Open the Vercel URL in a private/incognito browser window and create a separate demo account. Add fictitious income, expenses, a budget, a savings goal, and a household to demonstrate the features. Do not use real family financial data. Railway's free plan has usage limits and can sleep when idle; test the link before sending it. The API may take a short time to wake after inactivity.

## Local web preview

Start MySQL and the backend as usual. Then serve `web/` on a local web server at `http://localhost:5173`, and leave `web/config.js` pointed at `http://localhost:8080`. The API already allows both localhost development origins.
