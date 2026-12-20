# Student Submission Details

- **Student:** Jayaprakash S
- **Register number:** 2117230020077
- **College:** Rajalakshmi Institute of Technology, Kuthambakkam, Chennai-600124
- **Department:** Computer Science and Engineering
- **Year:** 4th Year
- **Email:** jp7217945@gmail.com
- **Git author name:** Jayaprakash_S_18
- **Git author email:** jp7217945@gmail.com
- **GitLab account:** Not yet created
- **GitLab username / repository URL:** To be filled after account and project creation

# Day 20 – Version Control with Git
## Set 1: Payments Service Repository

**Objective:** Demonstrate repository setup, logical commits, feature branching, peer review, merge-conflict resolution, stash, and reflog recovery.

> Replace `YOUR-USERNAME` and `YOUR-GITLAB-URL` with your own GitLab details. A local repository can demonstrate Git commands, but creating a real GitLab merge request and obtaining screenshots requires access to a GitLab account.

## 1. Initialise repository and make five meaningful commits

Open PowerShell in the project folder:

```powershell
git init
git config user.name "Your Name"
git config user.email "your.email@example.com"
git branch -M main
```

Create `.gitignore` first, then commit in logical steps. If you are using the supplied project folder, the files are already present; stage them in groups:

```powershell
git add .gitignore
git commit -m "chore: add Java project gitignore"

git add README.md
git commit -m "docs: add payments service project overview"

git add src/main/java/com/example/payments/Payment.java
git commit -m "feat: add payment domain model"

git add src/main/java/com/example/payments/RefundValidator.java
git commit -m "feat: add refund validation rules"

git add src/main/java/com/example/payments/PaymentService.java
git commit -m "feat: add payment refund service"

git add src/test/java/com/example/payments/RefundValidatorTest.java
git commit -m "test: add refund validator checks"
```

Check the result:

```powershell
git status
git log --oneline --graph --decorate
```

Expected: a clean working tree and at least six commits (six meaningful commits are provided above).

## 2. Create and push the refund-validation feature branch

```powershell
git switch -c feature/refund-validation
```

Make a small change, for example add a comment or an additional validation rule to `RefundValidator.java`, then:

```powershell
git add src/main/java/com/example/payments/RefundValidator.java
git commit -m "feat: validate refund eligibility"
```

Connect your GitLab repository and push:

```powershell
git remote add origin https://gitlab.com/YOUR-USERNAME/payments-service.git
git push -u origin main
git push -u origin feature/refund-validation
```

In GitLab, open **Merge requests → New merge request**. Select source `feature/refund-validation` and target `main`.

### Suggested merge-request title
`Add refund validation`

### Suggested description
**Summary**
- Adds validation for refund eligibility.
- Rejects null payments and payments that are not completed.
- Rejects zero, negative, and over-payment refund amounts.

**Testing**
- Compiled the Java source.
- Ran `RefundValidatorTest`.
- Confirmed valid partial refunds are accepted and invalid requests are rejected.

**Reviewer focus**
- Check boundary conditions and error handling.
- Confirm test coverage for invalid payment states.

Take screenshots of the merge-request overview, changed files, and review discussion for submission.

## 3. Review a peer's merge request – five written comments

Open a peer's merge request and inspect the diff. Use comments such as these only where they apply to the actual code:

1. **Naming:** “Could we rename `amt` to `refundAmount`? The longer name makes the purpose clear and follows the project's naming style.”
2. **Logic:** “Please confirm that the refund amount cannot exceed the original captured payment amount. This boundary condition should be enforced before accepting the refund.”
3. **Error handling:** “What should happen when the payment object is null or the payment is still pending? Please return a clear validation failure or throw the documented exception.”
4. **Tests:** “Please add tests for zero, negative, over-payment, and pending-payment cases so the important boundaries are covered.”
5. **Readability:** “Consider extracting the eligibility check into a small method. This will make the refund flow easier to read and maintain.”

Record the actual reviewer, merge-request ID, date, comments, and whether each comment was resolved. Do not claim to have reviewed a real peer request unless you did so in GitLab.

## 4. Create and resolve a conflict across three files

Use two branches that both edit the same lines in three files. Start from a clean `main` branch:

```powershell
git switch main
git switch -c feature/branch-a
```

In each of these files, change the same existing line:
- `README.md`
- `src/main/java/com/example/payments/PaymentService.java`
- `src/main/java/com/example/payments/RefundValidator.java`

Commit branch A:

```powershell
git add README.md src/main/java/com/example/payments/PaymentService.java src/main/java/com/example/payments/RefundValidator.java
git commit -m "feat: update payment rules from branch a"
```

Create branch B from the original main branch (not from A):

```powershell
git switch main
git switch -c feature/branch-b
```

Change those exact same lines to different values in all three files, then commit:

```powershell
git add README.md src/main/java/com/example/payments/PaymentService.java src/main/java/com/example/payments/RefundValidator.java
git commit -m "feat: update payment rules from branch b"
```

Merge A into main, then attempt to merge B:

```powershell
git switch main
git merge feature/branch-a
git merge feature/branch-b
```

Git should report conflicts in the three edited files. Open each file and locate conflict markers:

```text
<<<<<<< HEAD
content from branch A
=======
content from branch B
>>>>>>> feature/branch-b
```

Choose the correct final content for each file, remove all conflict markers, save, then stage and commit:

```powershell
git add README.md src/main/java/com/example/payments/PaymentService.java src/main/java/com/example/payments/RefundValidator.java
git commit -m "merge: resolve three-file payment conflict"
```

**Resolution record**
- `README.md`: retained the final project instructions and removed duplicate/conflicting wording.
- `PaymentService.java`: retained the refund flow consistent with the validator API.
- `RefundValidator.java`: retained the eligibility checks for completed payments and valid refund amounts.

Run the Java tests after resolution.

## 5. Stash unfinished work, apply urgent hotfix, restore stash

Create an unfinished local change:

```powershell
git switch main
```

Edit `README.md` and add an unfinished note, then:

```powershell
git stash push -m "WIP: unfinished refund documentation"
git stash list
```

Make an urgent hotfix on main (example: correct a clear error message in `PaymentService.java`):

```powershell
git add src/main/java/com/example/payments/PaymentService.java
git commit -m "fix: clarify invalid refund error"
```

Restore the unfinished work:

```powershell
git stash pop
```

Check the working tree:

```powershell
git status
```

If the stashed change conflicts with the hotfix, resolve the file, stage it, and continue. The stash is removed by `pop` only when it applies successfully; otherwise inspect `git stash list` before dropping anything.

## 6. Recover a commit after an incorrect reset using reflog

First create a commit that can be recovered:

```powershell
"Temporary recovery demonstration" | Out-File recovery-note.txt
git add recovery-note.txt
git commit -m "docs: add temporary recovery note"
git log --oneline -3
```

Simulate the accidental reset:

```powershell
git reset --hard HEAD~1
```

Find the previous commit:

```powershell
git reflog
```

Identify the hash beside the entry showing the commit before the reset, then recover it:

```powershell
git reset --hard <RECOVERY-COMMIT-HASH>
```

Verify:

```powershell
git log --oneline -5
git status
```

**Important:** `git reset --hard` discards uncommitted working-tree changes. Reflog recovery is for reachable recent commit references, not a guarantee that uncommitted work can be restored. Copy the hash from your own reflog; do not type the placeholder literally.

## 7. Final deliverables

Run and capture:

```powershell
git log --oneline --graph --decorate --all
git status
git branch -a
git remote -v
git stash list
git reflog -10
```

Submit:
1. GitLab repository URL after creating the remote repository.
2. `git log --oneline --graph --decorate --all` screenshot or text output.
3. GitLab merge-request screenshots: overview, changed files, and review discussion.
4. Five peer-review comments and their outcomes.
5. Three-file conflict-resolution notes.
6. Stash and reflog command evidence.

## Command reference – short notes

| Command | Purpose |
|---|---|
| `git init` | Creates a new local Git repository. |
| `git config user.name` | Sets the author name for commits. |
| `git config user.email` | Sets the author email for commits. |
| `git add` | Stages selected file changes. |
| `git commit` | Saves staged changes as a commit. |
| `git status` | Shows staged, unstaged, and untracked changes. |
| `git log --oneline --graph` | Displays compact commit history and branch graph. |
| `git switch -c` | Creates and switches to a new branch. |
| `git remote add` | Adds a remote repository address. |
| `git push -u` | Pushes a branch and sets its upstream tracking branch. |
| `git merge` | Integrates another branch into the current branch. |
| `git stash push` | Temporarily shelves working changes. |
| `git stash list` | Lists saved stashes. |
| `git stash pop` | Applies the latest stash and removes it if successful. |
| `git reflog` | Shows recent movements of local HEAD and branch references. |
| `git reset --hard` | Moves the current branch and resets the working tree; use with care. |

## Conclusion

This practical demonstrates the core Git workflow used by a four-developer payments team: small commits, short-lived feature branches, peer review, conflict resolution, temporary work preservation, and recovery of an accidentally removed commit. A real GitLab merge request and peer review must be completed in the team's GitLab workspace to produce authentic online evidence.



## GitLab account creation and final remote steps

1. Visit https://gitlab.com/users/sign_up and create your GitLab account.
2. Verify your email address and sign in.
3. Select **New project → Create blank project**.
4. Set project name to `payments-service`. Choose the visibility required by your lecturer.
5. Do **not** select the option to initialize with a README, because this local project already has one.
6. Copy the HTTPS clone URL shown by GitLab. It will look like `https://gitlab.com/YOUR-USERNAME/payments-service.git`.
7. In PowerShell, change directory to the extracted `payments-service` folder and run:

```powershell
git config user.name "Jayaprakash_S_18"
git config user.email "jp7217945@gmail.com"
git remote add origin https://gitlab.com/YOUR-USERNAME/payments-service.git
git push -u origin main
git push -u origin feature/refund-validation
```

Replace `YOUR-USERNAME` with the actual GitLab username. If `origin` already exists, use:

```powershell
git remote set-url origin https://gitlab.com/YOUR-USERNAME/payments-service.git
```

8. In GitLab, select **Merge requests → New merge request**. Set source branch to `feature/refund-validation` and target branch to `main`.
9. Use the title and description from Task 2. Submit the merge request.
10. Capture genuine screenshots of the merge request overview, changed files, and review discussion. A peer must review the request for the peer-review evidence.

**Do not submit placeholders as real evidence.** Fill in the GitLab username, repository URL, merge-request URL, and screenshots after completing these steps.


## Generated local repository evidence

The ZIP includes a local `.git` history configured with the supplied Git author identity.
The following output was captured from this generated repository:

```text
* d11877c (feature/refund-validation) feat: document refund validation entry point
| * 3dcef59 (HEAD -> main) chore: remove temporary recovery demonstration
| * 766ecb4 docs: add temporary recovery note
| * 757eaa6 fix: clarify invalid refund error
| *   28cc737 merge: resolve three-file payment conflict
| |\  
| | * ce6e9b9 (feature/branch-b) feat: update payment rules from branch b
| |/  
|/|   
| * b649aae (feature/branch-a) feat: update payment rules from branch a
|/  
* cfa3640 test: add refund validator checks
* 44cedb9 feat: add payment refund service
* 830c95d feat: add refund validation rules
* 48d4ad3 feat: add payment domain model
* f5e3d0e docs: add payments service project overview
* bd3cb2b chore: add Java project gitignore
```

Working tree status:

```text
## main
?? PRACTICAL_GUIDE.md
```

Local branches:

```text
feature/branch-a
  feature/branch-b
  feature/refund-validation
* main
```

This is local Git evidence. The remote GitLab repository, merge request, peer review, and screenshots remain pending until the student creates and uses a GitLab account.
