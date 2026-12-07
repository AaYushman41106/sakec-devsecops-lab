# Experiment 2: Remote Version Control Using Git and GitHub

## Aim

To conduct version control using GitHub, synchronize local Git repositories, and perform various Git operations.

## Tools Required

- Kali Linux
- Git
- GitHub
- Firefox

## Scenario

Upload the portfolio website created in Experiment 1 to GitHub, synchronize local and remote repositories, create branches, push changes, pull updates, and clone repositories.

---

## Installation and Prerequisites

Git was already installed in Experiment 1. If it is unavailable, install it using:

```bash
sudo apt update
sudo apt install git -y
git --version
```

Configure Git if it is not already configured (replace `YOUR_GITHUB_EMAIL` with your GitHub email address):

```bash
git config --global user.name "AaYushman"
git config --global user.email "YOUR_GITHUB_EMAIL"
git config --global init.defaultBranch main
```

> **Note:** GitHub remote operations (`push`, `pull`, `fetch`, and `clone`) require an active internet connection.

---

## Create a GitHub Practice Repository

1. Open [https://github.com](https://github.com) in Firefox.
2. Sign in to your GitHub account.
3. Click **New Repository** (or the **+** menu -> **New repository**).
4. Set the repository name to `portfolio-website`.
5. Select **Public** or **Private** visibility.
6. **Do not** initialize the repository with a `README`, `.gitignore`, or license when uploading an existing local repository.
7. Click **Create Repository**.
8. Copy the HTTPS repository URL (`https://github.com/YOUR_USERNAME/portfolio-website.git`).

> **Important:** `portfolio-website` is a separate practice repository used to demonstrate GitHub operations. Do not confuse it with the main `sakec-devsecops-lab` documentation repository. If a `portfolio-website` repository already exists on your GitHub account, check its contents first and reuse it if appropriate.

---

## Generate a Personal Access Token (PAT)

GitHub does not support normal account passwords for Git HTTPS authentication. You must generate and use a Personal Access Token:

1. Open GitHub **Settings**.
2. Select **Developer settings** (at the bottom of the left sidebar).
3. Select **Personal access tokens**.
4. Choose **Fine-grained tokens** and click **Generate new token**.
5. Under **Repository access**, select **Only select repositories** and choose `portfolio-website`.
6. Under **Repository permissions**, grant **Contents** **Read and write** permission.
7. Click **Generate token** and securely copy the token immediately.

When Git prompts for credentials in the terminal:
- **Username:** Your GitHub username
- **Password:** Your Personal Access Token (paste the token; characters are hidden as you type)

> **Security Warning:** Never include an actual Personal Access Token in documentation, source code, `commands.txt`, or Git commit history.

---

## Step-by-Step Procedure

### Step 1: Open the Existing Local Portfolio Website

Reuse the `portfolio-website` directory created in Experiment 1:

```bash
cd ~/portfolio-website
ls
git status
git branch
git log --oneline
```

### Step 2: Connect the Local Repository to GitHub

Link your local repository to the GitHub remote repository (replace `YOUR_USERNAME` with your actual GitHub username):

```bash
git remote add origin https://github.com/YOUR_USERNAME/portfolio-website.git
git remote -v
```

If `origin` already exists, inspect it first with `git remote -v`. If it points to the wrong practice repository, update it using:

```bash
git remote set-url origin https://github.com/YOUR_USERNAME/portfolio-website.git
```

### Step 3: Push the `main` Branch

Upload your local `main` branch and set it to track `origin/main`:

```bash
git push -u origin main
```

When prompted, enter your GitHub username and paste your Personal Access Token as the password.

To temporarily cache credentials in memory and avoid repeated authentication prompts during the session:

```bash
git config --global credential.helper 'cache --timeout=86400'
```

> **Note:** Credential caching stores your credentials temporarily in memory only. On shared examination computers, avoid long-lived credential caching and clear the cache as soon as you finish:

```bash
git credential-cache exit
```

### Step 4: Push the Existing Feature Branch

Switch to the `feature/projects-section` branch from Experiment 1, push it to GitHub, and return to `main`:

```bash
git checkout feature/projects-section
git push -u origin feature/projects-section
git checkout main
```

**Verify on GitHub:** Refresh your `portfolio-website` repository page on GitHub and click the branch dropdown (currently showing `main`). Confirm that both `main` and `feature/projects-section` appear in the branch list.

### Step 5: Create a New Contact Page

Create a new `feature/contact` branch, add `contact.html`, commit the change, and push the branch to GitHub:

```bash
git checkout -b feature/contact
echo "<h1>Contact Me</h1>" > contact.html
git add contact.html
git commit -m "Add contact page"
git push -u origin feature/contact
```

### Step 6: Merge the Contact Feature

Switch back to `main`, merge `feature/contact`, and push the updated `main` branch to GitHub:

```bash
git checkout main
git merge feature/contact
git push origin main
```

### Step 7: Perform `git pull`

First, make a change directly on GitHub:

1. Open the `portfolio-website` repository on GitHub.
2. Open `index.html` on the `main` branch.
3. Click the **Edit** (pencil) button.
4. Add the following line at the bottom of the file:

```html
<p>Updated from GitHub</p>
```

5. Commit the changes directly to `main`.

Now return to Kali Linux and pull the remote update into your local `main` branch:

```bash
git pull origin main
cat index.html
```

`git pull` downloads remote commits and automatically integrates (merges) them into your current local branch.

### Step 8: Perform `git fetch`

Download remote metadata and updates without modifying your current working files:

```bash
git fetch origin
git branch -a
git log --oneline --graph --all
```

`git fetch` downloads remote updates from GitHub without automatically merging them into your active local branch, letting you inspect changes safely first.

### Step 9: Clone the Repository

Create a separate local copy of the GitHub repository in `~/portfolio-clone`:

```bash
cd ~
git clone https://github.com/YOUR_USERNAME/portfolio-website.git portfolio-clone
cd portfolio-clone
ls
git status
git remote -v
git log --oneline
```

`portfolio-clone` is an independent local copy of the remote repository, complete with all committed files and full Git history.

### Step 10: Verify the Original Repository

Return to `~/portfolio-website` and verify the final repository state and files:

```bash
cd ~/portfolio-website
git status
git branch -a
git remote -v
git log --oneline --graph --all
cat index.html
cat contact.html
```

---

## All Commands Together

You can copy all commands in execution order from [`commands.txt`](./commands.txt).

> **Important:** Creating the `portfolio-website` repository on GitHub, generating the Personal Access Token, and editing `index.html` online on GitHub are **manual browser steps** that must be performed at the appropriate stages below.

### One-Time Installation and Configuration

```bash
# Installation
sudo apt update
sudo apt install git -y
git --version

# Configuration (replace YOUR_GITHUB_EMAIL with your GitHub email)
git config --global user.name "AaYushman"
git config --global user.email "YOUR_GITHUB_EMAIL"
git config --global init.defaultBranch main
```

### Practical Execution

```bash
# Open existing project
cd ~/portfolio-website
ls
git status
git branch

# Connect remote repository (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/portfolio-website.git
git remote -v

# Optional credential caching
git config --global credential.helper 'cache --timeout=86400'

# Push main branch
git push -u origin main

# Push existing feature branch
git checkout feature/projects-section
git push -u origin feature/projects-section
git checkout main

# Create contact feature
git checkout -b feature/contact
echo "<h1>Contact Me</h1>" > contact.html
git add contact.html
git commit -m "Add contact page"
git push -u origin feature/contact

# Merge feature branch
git checkout main
git merge feature/contact
git push origin main

# Edit index.html on GitHub (add "<p>Updated from GitHub</p>") before executing pull
git pull origin main
cat index.html

# Fetch remote updates
git fetch origin
git branch -a
git log --oneline --graph --all

# Clone repository
cd ~
git clone https://github.com/YOUR_USERNAME/portfolio-website.git portfolio-clone
cd portfolio-clone
ls
git status
git remote -v
git log --oneline

# Final verification
cd ~/portfolio-website
git status
git branch -a
git remote -v
git log --oneline --graph --all
cat index.html
cat contact.html

# Clear cached credentials when finished
git credential-cache exit
```

---

## Expected Outputs

### [`portfolio-website/index.html`](./portfolio-website/index.html)

```html
<h1>My Portfolio</h1>
<section>Projects</section>
<p>Updated from GitHub</p>
```

### [`portfolio-website/contact.html`](./portfolio-website/contact.html)

```html
<h1>Contact Me</h1>
```

### Repository State
- `git status` shows `On branch main`, `Your branch is up to date with 'origin/main'`, and `nothing to commit, working tree clean`.
- `git branch -a` lists local branches (`main`, `feature/projects-section`, `feature/contact`) and remote-tracking branches (`remotes/origin/main`, `remotes/origin/feature/projects-section`, `remotes/origin/feature/contact`).
- `git remote -v` displays the `origin` fetch and push URLs pointing to your GitHub `portfolio-website` repository.
- Both `~/portfolio-website` and `~/portfolio-clone` contain identical `index.html` and `contact.html` files.

---

## Important Commands

| Command | Purpose |
|---|---|
| `git remote add` | Connect a remote repository |
| `git remote -v` | Display remote URLs |
| `git remote set-url` | Change remote URL |
| `git push` | Upload commits |
| `git pull` | Download and integrate changes |
| `git fetch` | Download remote updates |
| `git clone` | Create a local copy |
| `git branch -a` | Display local and remote-tracking branches |
| `git merge` | Combine branches |
| `git log` | Display commit history |
| `git credential-cache exit` | Clear cached credentials |

---

## Troubleshooting

| Issue | Solution |
|---|---|
| **Password authentication is not supported** | GitHub removed password auth for Git HTTPS. Generate a Fine-Grained Personal Access Token and paste the token when Git asks for your password. |
| **Authentication failed** | Ensure you entered your GitHub username (not email) and a valid, unexpired Personal Access Token with **Contents: Read and write** permission for `portfolio-website`. |
| **GitHub repeatedly asks for credentials** | Enable temporary in-memory caching with `git config --global credential.helper 'cache --timeout=86400'`, and run `git credential-cache exit` after the lab on shared machines. |
| **Remote `origin` already exists** | Inspect the current URL with `git remote -v`. If it points to the wrong repository, update it safely using `git remote set-url origin https://github.com/YOUR_USERNAME/portfolio-website.git`. |
| **Repository not found** | Verify the repository name (`portfolio-website`) and your GitHub username in the URL. If the repository is private, ensure your PAT has access to it. |
| **Permission denied** | Confirm your Personal Access Token includes **Contents (Read and write)** permission on the `portfolio-website` repository and that you are pushing to your own repository. |
| **Branch already exists** | Switch to the existing branch with `git checkout <branch-name>` instead of `git checkout -b`, or check existing branches with `git branch -a`. |
| **Destination path already exists** | During `git clone`, if `portfolio-clone` already exists, inspect it first (`ls -la portfolio-clone`) or clone into a new folder name such as `portfolio-clone-2`. |
| **Push rejected due to remote changes** | Do **not** force-push. Run `git fetch origin` or `git pull origin main` to inspect and integrate the remote commits into your local branch first, then run `git push origin main`. |
| **Incorrect GitHub username or repository URL** | Check `git remote -v` and fix the URL using `git remote set-url origin https://github.com/YOUR_USERNAME/portfolio-website.git`. |
| **Internet connection unavailable** | Verify network connectivity in Kali Linux (e.g., check browser access to `https://github.com`). Local commits still work offline, and you can push once connectivity returns. |

---

## Practical Exam Write-Up

- **Aim:** To implement remote version control using Git and GitHub.
- **Tools:** Kali Linux, Git, GitHub, and Firefox.
- **Procedure:** Create a GitHub repository, connect the local repository, push branches, create and merge a feature branch, pull remote changes, fetch updates, and clone the repository.

## Observation

GitHub enables synchronization between local and remote repositories and supports collaborative version control.

## Result

Remote version control operations were successfully demonstrated after verifying the expected outputs.

---

## Viva Questions and Answers

1. **What is GitHub?**
   - An online platform for hosting Git repositories.

2. **What is a remote repository?**
   - A repository hosted on another system or server.

3. **What is `git push`?**
   - Uploads local commits to a remote repository.

4. **What is `git pull`?**
   - Downloads and integrates remote changes.

5. **What is `git fetch`?**
   - Downloads remote updates without automatically merging them.

6. **What is `git clone`?**
   - Creates a local copy of a repository.

7. **What is `origin`?**
   - The conventional name of a remote repository.

8. **What is a Personal Access Token?**
   - A credential used for authenticated access to GitHub.

9. **What does `-u` mean in `git push`?**
   - Sets the upstream tracking branch.

10. **What is the difference between `pull` and `fetch`?**
    - `pull` downloads and integrates changes, while `fetch` only downloads updates.

11. **Can GitHub push and pull work without internet?**
    - Not when accessing GitHub remotely.

12. **What is credential caching?**
    - Temporarily storing authentication credentials to avoid repeated prompts.
