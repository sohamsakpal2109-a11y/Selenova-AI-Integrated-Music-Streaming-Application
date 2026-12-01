# Publish Selenova on GitHub — Windows CMD guide

This guide assumes you have extracted `Selenova_GitHub_Ready.zip` to `C:\Selenova`. Use the cleaned folder, not the original project archive. All paths and source files should be preserved. No remote repository is created automatically.

## 1. Install Git and create a GitHub account

1. Install [Git for Windows](https://git-scm.com/download/win); select Git Credential Manager during installation if offered.
2. Visit [GitHub](https://github.com/) and sign in or create an account. Verify your email and set up two-factor authentication.
3. Open Windows Command Prompt and run:

```bat
git --version
git config --global user.name "YOUR_NAME"
git config --global user.email "YOUR_GITHUB_EMAIL"
```

Use your verified GitHub email or the GitHub-provided `noreply` address shown under **Settings → Emails** if you prefer email privacy. This is commit identity, not your GitHub password.

## 2. Extract and verify the project root

```bat
cd /d C:\Selenova
dir /a
```

You should see `README.md`, `.gitignore`, `.github`, `app`, `core`, `gradle`, `gradlew.bat`, `LICENSE` and `docs`. If instead there is another `Selenova` folder, enter that directory. Do not initialize Git inside `app` or the parent containing the ZIP.

## 3. Replace screenshots before making the repo public

Open `C:\Selenova\docs\screenshots\`. Replace the ten PNGs with genuine screenshots from your app (five supplied references and five pending cards are included). Keep filenames exact: `dashboard.png`, `media-player.png`, `chatbot.png`, `search-results.png`, `settings.png`, `history.png`, `listen-together.png`, `library.png`, `stats.png`, `search-bar.png`. See [capture instructions](screenshots/README.md). Update the temporary screenshot notice when all ten are replaced. Review all images for personal information, account identifiers, lyrics/artwork rights and notification data.

## 4. Initialize Git and review the staging area

```bat
git init -b main
git status --short
git add .
git status --short
git diff --cached --stat
git ls-files
```

Check that files like `local.properties`, `app/google-services.json`, `*.keystore`, `*.jks`, `.env`, `build/`, `.gradle/` and `.idea/` are not staged. `gradle.properties` (safe shared defaults), `gradle/wrapper/gradle-wrapper.jar`, Room schemas and the native source archive are intentionally kept. To test ignore rules, even if a file is not present:

```bat
git check-ignore -v local.properties app/google-services.json keystore.jks app/build/example.apk .env
```

Review text changes, credential-like literals and configuration before pushing. Rotate/revoke credentials from the original archive that you control. `.gitignore` is not a secret scanner. Do not run `git add -f` for ignored secrets. If a sensitive file is staged but not yet committed, run `git rm --cached -- "PATH_TO_FILE"` and update `.gitignore` if needed. If it has been committed, do not push; remove it from history and rotate any exposed credential.

```bat
git commit -m "Initial import: Selenova Android application"
```

If you get `Author identity unknown`, finish Step 1 and retry. Git may print LF/CRLF warnings on Windows; `.gitattributes` provides consistent line endings.

## 5. Create an empty GitHub repository

1. Open [github.com/new](https://github.com/new).
2. Select your owner/account and enter repository name `Selenova`.
3. Suggested description: `Native Android music client with Jetpack Compose, Media3 playback, Room persistence and Gemini AI chat; adapted from Echo Music.`
4. Select **Private** initially. Review licensing, artwork, privacy and secrets before making it public.
5. Leave **Add a README file**, **Add .gitignore**, and **Choose a license** unselected / None. The cleaned project already includes these files and its existing GPL-3.0 license. Initializing the remote separately creates an unrelated commit.
6. Click **Create repository**, then copy the HTTPS URL under Quick setup. It will look like `https://github.com/YOUR_USERNAME/Selenova.git`.

## 6. Connect and push the project

Replace `YOUR_USERNAME` with your actual GitHub username. Use the URL copied from GitHub if the repository name differs.

```bat
cd /d C:\Selenova
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/Selenova.git
git remote -v
git push -u origin main
```

Git Credential Manager may open a browser authentication window. Sign in and authorize the request. GitHub does not accept the normal account password for Git over HTTPS; use Git Credential Manager, an appropriately scoped token where necessary, or SSH. Never put a personal access token inside the remote URL or commit it into a file.

If `remote origin already exists` appears, inspect `git remote -v` and only if it points to the wrong repository use `git remote set-url origin https://github.com/YOUR_USERNAME/Selenova.git`. If the remote has commits because you initialized it with a README, do not blindly force push. For a new empty project, create a truly empty repo or reconcile the existing history carefully.

## 7. Verify the repository

Refresh the GitHub repository page and confirm root files appear, rather than only one ZIP or nested folder. Scroll below the file list: GitHub renders `README.md` automatically. Open `docs/screenshots/` to confirm all ten PNGs. Click the linked guides; verify the diagrams render. Open **Actions** to inspect the actual Android CI run and review failures. The workflow definition is not a passing build. GitHub's browser uploader has file-count/size limits; CMD push is preferable for this multi-module project.

Under **About**, set a description and relevant topics such as `android`, `kotlin`, `jetpack-compose`, `media3`, `room`, `gemini`, `music-player`, `android-development`. Enable applicable repository security features and configure branch protections if collaborating. Keep the repository private until you have the rights and confidence to publish the code and screenshots.

## 8. Update screenshots or source in the future

Replace your PNG files directly in `docs/screenshots`. Then:

```bat
cd /d C:\Selenova
git status
git add docs/screenshots README.md
git diff --cached --stat
git commit -m "docs: update Selenova screenshots"
git push
```

For code changes, use `git add` with the files you changed, review, commit and push. Do not replace the repo with a ZIP on every update. Use branches and pull requests for larger changes. `git pull --ff-only` is appropriate before editing when your local branch is clean and the remote has updates.

## 9. Optional: GitHub Releases and portfolio

After a real build/test and a license/privacy review, tag your own version and publish release notes. A debug APK is not a production release; do not include APKs containing private keys in BuildConfig. Follow the GPL's corresponding-source obligations and applicable third-party terms. For a portfolio, explain the inherited Echo Music foundation, your actual modifications (for example, the Selenova branding or integrated AI assistant if those are your contributions), your verification results and the engineering choices you can demonstrate. Do not claim unverified test metrics or authorship of upstream code.

## Common mistakes

| Problem | Prevention |
|---|---|
| README does not appear | Push `README.md` at repository root |
| Broken screenshot links | Use exact lowercase path and `.png` format; commit images |
| Uploading only a ZIP | Extract and push the actual source tree |
| Accidentally publishing secrets | Review staged files and history before push; use private config and rotate exposed keys |
| Non-fast-forward push | Do not force push without understanding the remote history |
| Files rejected for size | Do not upload caches/APKs; GitHub blocks ordinary Git files larger than 100 MiB |
| APK release or CI badge claimed without a build | Verify Actions / local device builds and record actual results |

## Official references

- [GitHub: Adding locally hosted code](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)
- [GitHub: About large files](https://docs.github.com/en/repositories/working-with-files/managing-large-files/about-large-files-on-github)
- [GitHub: Managing remotes](https://docs.github.com/en/get-started/git-basics/managing-remote-repositories)
