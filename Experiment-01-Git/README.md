# Experiment 1: Implementation of Local Version Control Using Git

## Aim

To initialize a local Git repository, add and commit website files, create a feature branch, and merge changes into the `main` branch.

## Tools Required

- Kali Linux
- Git
- Terminal

## Scenario

Create a personal portfolio website using Git for version control. Create a separate feature branch to implement the Projects section and merge it into the `main` branch.

---

## Downloading and Installation Instructions

Run the following one-time installation commands in your terminal:

```bash
sudo apt update
sudo apt install git -y
git --version
```

> **Note:** Internet access is required for the initial installation of Git, **but Experiment 1 itself can be performed completely offline**.

---

## Step-by-Step Procedure

### Step 1: Configure Git (One-Time Setup)

Set your Git username, email address, and default branch name:

```bash
git config --global user.name "AaYushman"
git config --global user.email "YOUR_GITHUB_EMAIL"
git config --global init.defaultBranch main
git config --list
```

> **Note:** Replace `YOUR_GITHUB_EMAIL` with your actual GitHub email address before running the command.

### Step 2: Create a Project and Initialize Git

Create a dedicated practice directory in your home folder and initialize Git:

```bash
cd ~
mkdir portfolio-website
cd portfolio-website
git init
```

> **Important:** Perform this practical inside a separate practice directory (`~/portfolio-website`), **not** inside your main lab repository (`sakec-devsecops-lab`), to avoid creating nested Git repositories.

### Step 3: Create the Homepage

Create `index.html` and check its contents and repository status:

```bash
echo "<h1>My Portfolio</h1>" > index.html
cat index.html
git status
```

### Step 4: Add and Commit the File

Stage `index.html` and create the initial commit:

```bash
git add index.html
git commit -m "Initial commit: add homepage"
git status
```

### Step 5: Create a Feature Branch

Create and switch to a new branch for the Projects section, then list all branches:

```bash
git checkout -b feature/projects-section
git branch
```

### Step 6: Add the Projects Section

Append the Projects section to `index.html`, stage the updated file, and commit it to the feature branch:

```bash
echo "<section>Projects</section>" >> index.html
cat index.html
git add index.html
git commit -m "Add projects section"
```

### Step 7: Merge the Feature Branch into `main`

Switch back to `main` and merge the changes from `feature/projects-section`:

```bash
git checkout main
git merge feature/projects-section
```

### Step 8: Verify the Final Output

Check the repository status, branches, commit graph, and final file content:

```bash
git status
git branch
git log --oneline --graph --all
cat index.html
```

---

## All Commands Together

You can also copy these commands directly from [`commands.txt`](./commands.txt).

> **Note:** These commands assume a fresh practice directory (`~/portfolio-website`). If `portfolio-website` already exists, inspect its contents (`ls -la`) and Git status (`git status`) before repeating the experiment.

### One-Time Installation and Configuration

```bash
# Installation
sudo apt update
sudo apt install git -y
git --version

# Configuration (replace YOUR_GITHUB_EMAIL with your email)
git config --global user.name "AaYushman"
git config --global user.email "YOUR_GITHUB_EMAIL"
git config --global init.defaultBranch main
```

### Practical Execution (Offline)

```bash
# Create project
cd ~
mkdir portfolio-website
cd portfolio-website
git init

# Create homepage
echo "<h1>My Portfolio</h1>" > index.html
git status
git add index.html
git commit -m "Initial commit: add homepage"

# Create feature branch
git checkout -b feature/projects-section
echo "<section>Projects</section>" >> index.html
git add index.html
git commit -m "Add projects section"

# Merge branches
git checkout main
git merge feature/projects-section

# Verify output
git status
git branch
git log --oneline --graph --all
cat index.html
```

---

## Expected Output

The final [`portfolio-website/index.html`](./portfolio-website/index.html) file should contain:

```html
<h1>My Portfolio</h1>
<section>Projects</section>
```

Additionally:
- `git status` shows `On branch main` and `nothing to commit, working tree clean`.
- `git branch` shows `* main` as the active branch alongside `feature/projects-section`.
- `git log --oneline --graph --all` displays both commits (`Initial commit: add homepage` and `Add projects section`) pointing to `main` and `feature/projects-section`.

---

## Important Commands

| Command | Purpose |
|---|---|
| `git init` | Initialize a Git repository |
| `git add` | Stage changes |
| `git commit` | Record changes |
| `git status` | Check repository status |
| `git branch` | Display branches |
| `git checkout -b` | Create and switch to a branch |
| `git checkout` | Switch branches |
| `git merge` | Merge branches |
| `git log` | Display commit history |
| `cat` | Display file contents |
| `mkdir` | Create a directory |
| `cd` | Change directory |

---

## Troubleshooting

| Issue | Solution |
|---|---|
| **Git command not found** | Install Git using `sudo apt update && sudo apt install git -y`, then verify with `git --version`. |
| **Author identity unknown** | Configure your name and email with `git config --global user.name "Your Name"` and `git config --global user.email "your-email@example.com"`. |
| **Not a Git repository** | Make sure you are inside the project folder (`cd ~/portfolio-website`). If not initialized yet, run `git init`. |
| **Nothing to commit** | Run `git status` to check whether changes were saved and staged. Edit the file if needed, then run `git add index.html` before `git commit`. |
| **Branch already exists** | Switch to the existing branch with `git checkout feature/projects-section` instead of using `-b`, or check existing branches with `git branch`. |
| **Folder already exists** | Inspect the existing folder with `ls -la` and `git status` before proceeding, or practice in a differently named directory (e.g., `mkdir portfolio-website-practice`). |
| **Incorrect default branch** | Rename the current branch to `main` using `git branch -M main`, and set the default for future repos with `git config --global init.defaultBranch main`. |
| **Typing `mian` instead of `main`** | Re-run `git checkout main`. If a branch named `mian` was accidentally created, switch back with `git checkout main` or rename it with `git branch -m mian main`. |

---

## Practical Exam Write-Up

- **Aim:** To implement local version control using Git.
- **Tools:** Kali Linux, Git, and Terminal.
- **Procedure:** Initialize a Git repository, create a website file, stage and commit the file, create a feature branch, modify the website, and merge the branch into `main`.

## Observation

Git maintains the history of changes and allows independent development using branches.

## Result

Local version control, branching, and merging were successfully demonstrated after verifying the expected output.

---

## Viva Questions and Answers

1. **What is Git?**
   - A distributed version control system.

2. **What is a repository?**
   - A project containing files and their version history.

3. **What is `git init`?**
   - Initializes a Git repository.

4. **What is `git add`?**
   - Adds changes to the staging area.

5. **What is `git commit`?**
   - Records staged changes in repository history.

6. **What is a branch?**
   - An independent line of development.

7. **What is `git merge`?**
   - Combines changes from different branches.

8. **What is `git status`?**
   - Displays the current repository status.

9. **What is `git log`?**
   - Displays commit history.

10. **What is the difference between Git and GitHub?**
    - Git is a version control system, while GitHub is an online platform for hosting Git repositories.

11. **What is the staging area?**
    - A temporary area where changes are prepared before committing.

12. **Can Git work without internet?**
    - Yes, local Git operations work offline.
