# WanderWay - Kotlin Android App

## Connection with backend
By default, the app connects to `http://127.0.0.1:8000`. For a phone
connected through ADB, run `adb reverse tcp:8000 tcp:8000` on the machine
running the backend.

To use a different address, set `DEBUG_BACKEND_URL` in `env.properties`
and rebuild the app.

```
DEBUG_BACKEND_URL=https://your-backend.example.com
```
