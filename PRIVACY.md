# Evernight Wallet Privacy

Evernight Wallet `0.2.0-alpha` is an independently maintained, GPL-3.0 fork of
Ivy Wallet. Financial records are stored locally on the Android device in the
application database and preferences.

Evernight Wallet does not include the archived upstream Firebase Crashlytics or
Firestore polling integrations. The application does not intentionally send
accounts, balances, transactions, budgets, or backup contents to the Evernight
Wallet maintainer.

Some features may make network requests to third-party services, such as
fetching public GitHub project information or exchange-rate information. Those
providers may receive ordinary connection metadata such as an IP address and
user agent under their own policies. Financial records are not intentionally
included in those requests.

Backup files are created or imported only when the user chooses those actions.
They can contain complete personal financial data and should be stored and
shared securely.

Questions or reports can be submitted through the
[Evernight Wallet issue tracker](https://github.com/albiyandc/evernight-wallet/issues).
