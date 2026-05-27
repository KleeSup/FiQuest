# FI Quest

**FI Quest** is a browser-based serious game built for [Finanz Informatik GmbH & Co. KG](https://www.f-i.de/) to be used at career fairs and recruitment events. Prospective trainees and students play through four interactive IT-themed rooms where each represents one of FI's training tracks and get a hands-on feel for what working in IT at FI actually looks like.

The game runs entirely in the browser, is optimised for mobile (touch controls, auto-fullscreen, portrait/landscape lock), and fits into a 5-10 minute session, which makes it ideal for a trade fair kiosk setup.

This project was developed as the practical artifact for a Bachelor's thesis at [Hochschule Weserbergland](https://www.hsw-hameln.de/), in cooperation with Finanz Informatik (2025/2026). 

DISCLAIMER: This project is a prototype and was build under high time pressure. Therefore, there is no guarantee that the code in this repository is particularly clean or optimised. Assets are mostly downloaded from [itch.io](https://www.itch.io/) or other free-asset platforms or generated using AI.

The game itself is only playable in german.

---

## What's in the game

Players enter a futuristic IT center and complete three tasks per room:

| Room | Track | Task |
|---|---|---|
| 🖥️ Application Development | Software Engineering | Fix or extend a code snippet |
| 🔌 System Integration | Infrastructure | Assemble a server rack; patch network cables |
| 💼 IT Consulting | Business IT | Evaluate and choose the right tech solution |
| 🔐 Cybersecurity (NOT INCLUDED) | IT Security | Identify threats and make incident response calls |

Time is tracked while solving tasks, functioning as a high-score at the end of the game. Furthermore, instant feedback keeps players engaged throughout.

---

## Screenshots

![Lobby](docs/screenshots/lobby.png)
![NPC Dialog](docs/screenshots/npc_dialog.png)
![Office](docs/screenshots/office.png)
![Task example](docs/screenshots/task_example.png)
![Certificate](docs/screenshots/certificate.png)


---

## Tech Stack

| | |
|---|---|
| Language | Kotlin |
| Game Engine | [LibGDX](https://libgdx.com/) |
| UI Framework | LibGDX Scene2D + [KTX](https://libktx.github.io/) |
| Browser Export | [gdx-teavm](https://github.com/xpenatan/gdx-teavm) (Kotlin & JavaScript via TeaVM) |
| Build Tool | Gradle (Groovy) |
| Target | Any modern browser (although there are problems on iOS devices) |

---

## Running locally

### Prerequisites

- JDK 11 or higher
- No other dependencies
- Gradle is included via the wrapper

### Desktop (development & testing)

```bash
git clone https://github.com/<your-username>/FiQuest.git
cd fi-quest
./gradlew desktop:run
```

### Browser build

```bash
./gradlew teavm:buildJavaScript
```

Output lands in `teavm/build/dist/webapp/`. Serve it with any static file server, however the game cannot be opened as a plain `file://` URL due to browser security restrictions.

Quick local test:

```bash
cd teavm/build/dist/webapp
python3 -m http.server 8080
# then open http://localhost:8080
```

---

## Deployment

The output of `teavm:buildJavaScript` is a self-contained static site (`index.html` + `app.js` + assets). It can be deployed anywhere that serves static files:

**Static hosting (recommended)**

```
Netlify / Vercel / GitHub Pages / any CDN
-> just drop the contents of teavm/build/dist/webapp/
```

**Nginx example**

```nginx
server {
    listen 80;
    root /var/www/fi-quest;
    index index.html;
    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

**Release build**: before deploying, switch `DEBUG = false` in `teavm/src/main/kotlin/.../TeaVMBuilder.kt` for an optimised and obfuscated JS bundle.

---

## Contact

Built by **Benjamin "KleeSup" Leidolph**
- ✉️ Email: kleesup@web.de
- 💼 [LinkedIn](https://www.linkedin.com/in/benjamin-leidolph-823a3b294)

Developed in cooperation with **Finanz Informatik GmbH & Co. KG** as part of a Bachelor's thesis at Hochschule Weserbergland.
