# Contributing to Evernight Wallet

> [!IMPORTANT]
> The original Ivy Wallet project was archived on **Nov 5th, 2024**.
> Evernight Wallet is an independently maintained, modified fork. Contributions
> to this repository remain subject to the [GPL-3.0 License](LICENSE).


## 1. Clone the fork
Evernight Wallet is maintained at [albiyandc/evernight-wallet](https://github.com/albiyandc/evernight-wallet). It is derived from the archived [Ivy-Apps/ivy-wallet](https://github.com/Ivy-Apps/ivy-wallet) project and remains GPL-3.0 licensed.

**[Forking - GitHub tutorial](https://docs.github.com/en/get-started/quickstart/fork-a-repo)**


## 2. Pick an issue
### Workflow:
1. Browse **[Evernight Wallet Issues](https://github.com/albiyandc/evernight-wallet/issues)**.
2. Choose an issue that you understand and like.
> Didn't find anything fitting? Try **[creating a new issue](https://github.com/albiyandc/evernight-wallet/issues/new/choose)**.
3. Describe the problem or proposal clearly, including reproduction steps where applicable.

### Contributing rules:
1. Do **not** work on already assigned issues without coordinating with the assignee.
2. Keep changes focused and avoid including personal financial data, credentials, or signing keys.
3. You can only work on one issue at a time.


## 3. Create a feature branch in your fork
Open your cloned `evernight-wallet` folder in the terminal and create a branch:
```
git checkout -b fix-issue-{YOUR_ISSUE_NUMBER}
```
> Replace {YOUR_ISSUE_NUMBER} with the ID/number of your issue.


## 4. Time to work
### ⚠️ Very important - read the [Developer Guidelines 🏗️](docs/Guidelines.md) before you begin.

### Workflow:
- Make commits.
- Refactor your code.
- Verify that your implementation works.
- Build often and test that you haven't broken existing features.

### Tips:
- Make sure that you don't break anything with your changes.
- Keep it simple.
- "Don't walk away from complexity, run!"

### Ask Yourself:
- Is that the simplest solution?
- Can I do it with less code and changes?
- Does it work in all cases?


## 5. Submit a pull request to `main` branch
So far, you should have tested your work locally. The final step is to [open a pull request](https://github.com/albiyandc/evernight-wallet/pulls) to the `main` branch of this fork.

**[Submitting a PR - GitHub tutorial](https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/proposing-changes-to-your-work-with-pull-requests/creating-a-pull-request-from-a-fork)**

### IMPORTANT:
- Make sure the base repository is set to `albiyandc/evernight-wallet` and its base is set to `main`.
- Pull requests to other branches will be rejected.
- Please test your implementation carefully and include the commands you ran in the pull request.

### Questions?
Open a discussion or issue in the [Evernight Wallet repository](https://github.com/albiyandc/evernight-wallet/issues).
