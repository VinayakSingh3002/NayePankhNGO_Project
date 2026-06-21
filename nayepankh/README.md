# NayePankh Foundation — NGO Management System
### Java Development Internship — Option 2 (Java Project)

A desktop Java application (Swing GUI) built for NayePankh Foundation that manages
beneficiaries, donors, volunteers, and outreach events — with data storage, search,
and report generation, as required by the internship brief.

---

## ✅ Checklist coverage

| Requirement        | How it's implemented                                                              |
|---------------------|-------------------------------------------------------------------------------------|
| **Store Data**      | Every record is saved to CSV files on disk (`data/*.csv`) via a generic `Repository<T>` class. Data persists between runs — close the app and reopen it, nothing is lost. |
| **Create a GUI**    | A full Java Swing desktop app: sidebar navigation, data tables, modal add/edit forms, and a dashboard. No command line needed. |
| **Add Search Features** | Free-text search box on every module (Beneficiaries, Donors, Volunteers, Events) plus a category filter dropdown for Beneficiaries. |
| **Generate Reports**   | A Reports tab builds a live summary (totals, breakdowns by category/city/type/role) and can export it to a timestamped `.txt` file in `reports/`. |

---

## 🗂️ Project structure

```
NayePankhNGO/
├── src/com/nayepankh/
│   ├── Main.java                  → application entry point
│   ├── model/                     → Beneficiary, Donor, Volunteer, FoundationEvent, Searchable
│   ├── storage/Repository.java    → generic CSV-backed data storage layer
│   ├── service/                   → business logic: CRUD, search, aggregation, report generation
│   └── ui/                        → Swing GUI: MainFrame + one panel per module
├── dist/NayePankhNGO.jar          → ready-to-run compiled application
└── README.md
```

This follows a standard layered Java architecture:
**Model → Storage (Repository) → Service (business logic) → UI (Swing)**

---

## ▶️ How to run

### Option A — Run the pre-built JAR (fastest)
You need Java installed (Java 17 or newer). Then from the project folder:

```
java -jar dist/NayePankhNGO.jar
```

A desktop window will open. That's it.

### Option B — Compile from source
If you'd rather build it yourself (or need to after editing the code):

```
cd NayePankhNGO
javac -d build $(find src -name "*.java")
java -cp build com.nayepankh.Main
```

### Option C — Open in an IDE
Import the `src/` folder into IntelliJ IDEA, Eclipse, or NetBeans as a Java project,
and run `com.nayepankh.Main`.

---

## 💾 Where your data goes

On first run, the app creates two folders next to wherever you launched it from:
- `data/` — CSV files for beneficiaries, donors, volunteers, and events (this is your database)
- `reports/` — exported `.txt` reports, timestamped by when you generated them

Demo/seed data is included so the app isn't empty on first launch. Feel free to delete
everything in `data/` if you want to start from a blank slate — the app will recreate
empty files automatically.

---

## 🖥️ Using the app

- **Dashboard** — overview stats, aid category chart, and a short note about the foundation.
- **Beneficiaries / Donors / Volunteers / Events** — each has:
  - A **search box** (matches name, city, category, status, etc.)
  - **+ Add** to create a new record via a form dialog
  - **Edit Selected** — click a table row first, then click this
  - **Delete Selected** — click a table row first, then click this
- **Reports** — view the live summary report; click **Export to File** to save it as `.txt`.

---

## 🛠️ Notes on the design

- Data is stored as CSV rather than a database (e.g. MySQL) to keep the project
  dependency-free and runnable anywhere with just a JDK — no server setup required.
  The `Repository<T>` class is written generically, so swapping in a real database later
  (e.g. via JDBC) would only mean changing that one class, not the rest of the app.
- IDs auto-increment per module, similar to a primary key.
- All input is validated before saving (e.g. age and hours must be valid numbers).
