# QN6-Wazalendo-Registration

Java Swing desktop application for **Question Six: Wazalendo SACCO member registration**.
Uses JDBC with the UCanAccess driver to write to an MS Access (`.accdb`) database.

## Project structure

```
QN6-Wazalendo-Registration/
├── pom.xml
├── README.md
└── src/main/java/com/wazalendo/registration/
    ├── Main.java                    -> entry point, launches the GUI
    ├── MemberRegistrationFrame.java -> Part (a) & (b): the GUI + event handling
    ├── DatabaseConnection.java      -> Part (c): JDBC connection via UCanAccess
    ├── MemberDAO.java               -> Part (d): the actual INSERT
    ├── ValidationUtils.java         -> Part (d): input validation rules
    └── Member.java                  -> simple data holder
```

---

## Part (a): registering an event listener & handling `actionPerformed`

A `JButton` is an **event source**. On its own it does nothing when clicked — something has to be told to react. The process is:

1. **Register a listener.** Call `button.addActionListener(listener)`, where `listener` is any object implementing the `ActionListener` interface (which declares one method: `actionPerformed(ActionEvent e)`). This can be a separate class, an anonymous inner class, or — since `ActionListener` has exactly one abstract method — a lambda expression, e.g. `registerButton.addActionListener(e -> handleRegister());`.
2. **Swing keeps a list of listeners** for that button internally; registering just adds your listener to that list. Multiple listeners can be attached to the same button if needed.
3. **When the clerk clicks the button**, the operating system reports it to the JVM, and Swing's **Event Dispatch Thread (EDT)** — a dedicated background thread that handles all GUI events — constructs an `ActionEvent` object describing what happened (source, command, timestamp) and calls `actionPerformed(event)` on every registered listener, in the order they were added.
4. **Inside `actionPerformed`**, your code runs — reading field values, validating them, and reacting accordingly. This all happens on the EDT, so it should be fast; a long-running task (e.g. a slow network call) should be moved off the EDT (e.g. with `SwingWorker`) to avoid freezing the UI, though for a single local-database insert like this one it's fine directly in the listener.

This is the standard **observer / event-delegation model**: the button (subject) doesn't know or care what its listener does — it simply notifies whoever registered interest. In `MemberRegistrationFrame.java`, the `Register`, `Clear`, and `Exit` buttons each have their own listener registered this way (see the comment above `registerButton.addActionListener(...)`).

---

## Part (b): the GUI

`MemberRegistrationFrame` (Swing, `JFrame`) provides:
- Labelled text fields for **Member ID**, **Full Name**, **National ID (NIN)**, **Phone Number**, and **Initial Deposit (UGX)**, laid out with `GridBagLayout` for clean label/field alignment.
- Three buttons at the bottom: **Register**, **Clear**, **Exit**.

---

## Part (c): the `Members` table + JDBC connection

```sql
CREATE TABLE IF NOT EXISTS Members (
    MemberID       VARCHAR(20)  PRIMARY KEY,
    FullName       VARCHAR(100) NOT NULL,
    NIN            VARCHAR(14)  NOT NULL,
    PhoneNumber    VARCHAR(10)  NOT NULL,
    InitialDeposit DOUBLE       NOT NULL
);
```

`DatabaseConnection.java` connects using the **UCanAccess** JDBC driver (declared as a Maven dependency in `pom.xml`, `net.sf.ucanaccess:ucanaccess`):

```java
Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
Connection connection = DriverManager.getConnection(
    "jdbc:ucanaccess://WazalendoSACCO.accdb;newDatabaseVersion=V2010");
```

UCanAccess is a **pure-Java** JDBC driver — it reads and writes the `.accdb` file format directly, so the clerk's machine needs neither MS Access nor an ODBC driver installed, only the JAR on the classpath. The `newDatabaseVersion=V2010` option tells it to **create** `WazalendoSACCO.accdb` automatically the first time the app runs, if the file doesn't already exist. `ensureMembersTableExists(...)` then runs the `CREATE TABLE IF NOT EXISTS` statement above so the table is always ready before any insert is attempted.

---

## Part (d): the `Register` button — validation and data integrity

`handleRegister()` in `MemberRegistrationFrame.java`:

1. Reads all five text fields.
2. Passes them to `ValidationUtils.validate(...)`, which checks, **in one pass**:
   - No field is empty (`No empty fields`)
   - NIN is exactly 14 characters
   - Phone number matches `\d{10}` — numeric and exactly 10 digits
   - Initial Deposit parses as a number **and** is `> 0`
3. **If any rule fails**, every problem found is collected into a list and shown together in one `JOptionPane` error dialog — the clerk sees all mistakes at once instead of discovering them one at a time — and **the method returns immediately without touching the database.**
4. **Only if the input is completely valid** is a `Member` object built and passed to `MemberDAO.insertMember(...)`, which uses a `PreparedStatement` with bound parameters (`?` placeholders) rather than string-concatenated SQL — this both prevents SQL injection and correctly handles special characters (e.g. an apostrophe in a name).
5. The database schema itself is a **second line of defence**: `MemberID` is the primary key (rejects duplicate registrations) and every column is `NOT NULL`, so even if GUI validation were somehow bypassed, the database would still refuse an incomplete or duplicate record.
6. Any failure at the database level (e.g. a duplicate `MemberID`, or the DB file being locked) is caught as a `SQLException` and shown to the clerk in a clear dialog rather than crashing the application or failing silently.

Together, these two layers — strict client-side validation before any DB call, plus DB-level constraints as a backstop — are what keep Wazalendo SACCO's member records complete, correctly formatted, and free of duplicates.

---

## How to open in Apache NetBeans

1. Unzip the project (e.g. to `Documents/QN6-Wazalendo-Registration`).
2. In NetBeans: **File → Open Project…**, select the `QN6-Wazalendo-Registration` folder (the one with `pom.xml`) → **Open Project**. NetBeans will download the UCanAccess dependency (and its transitive dependencies) via Maven automatically — an internet connection is needed the first time.
3. Right-click the project → **Run** (or `F6`). This launches `Main.java`, which opens the registration window.
4. On first run, `WazalendoSACCO.accdb` is created automatically in the project's working directory, along with the `Members` table.
5. Fill in the form and click **Register**. Try leaving a field blank, a 13-character NIN, a 9-digit phone number, or a negative deposit to see the validation dialog; then fill everything correctly to see a successful insert.

## How to run from the command line (optional)

```bash
mvn compile exec:java
```
or build a runnable jar with all dependencies bundled:
```bash
mvn package
java -jar target/QN6-Wazalendo-Registration.jar
```

## Pushing to GitHub

```bash
cd QN6-Wazalendo-Registration
git init
git add .
git commit -m "Question 6: Wazalendo SACCO member registration GUI + JDBC"
git branch -M main
git remote add origin https://github.com/<your-username>/QN6-Wazalendo-Registration.git
git push -u origin main
```

Then attach the repository link and screenshots (the registration form, a validation-error dialog, and a success dialog) to your answer sheet.
