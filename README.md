# 🎓 Campus Lost & Found — Android Application

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Language](https://img.shields.io/badge/Language-Java-orange?logo=java)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-37-blue)
![UI Framework](https://img.shields.io/badge/UI-Material%203-purple)

**Campus Lost & Found** is a modern, feature-rich native Android application designed to help university students, faculty, and staff report, browse, and recover lost or found belongings across campus.

---

## 📱 Application Screens & Features

### 1. Authentication & User Management
- **Splash Screen** (`SplashActivity`): Brand splash landing screen with automatic session detection and animated loading.
- **Sign In** (`LoginActivity`): Credential input with password visibility toggles and input validation.
- **Create Account** (`RegisterActivity`): Form validation including name checks, email regex format (`Patterns.EMAIL_ADDRESS`), password length ($\ge 6$ chars), and password confirmation parity.
- **Forgot Password** (`ForgotPasswordActivity`): Recovers account access via email verification and recovery link instructions.
- **Reset Password** (`ResetPasswordActivity`): Password reset with validation and session clearing.
- **User Profile** (`ProfileActivity`): Displays user identity, student ID, department, item statistics (Reported & Recovered items), and a Sign Out feature.
- **Session Manager** (`UserSessionManager`): Manages local login state and account data using Android `SharedPreferences`.

### 2. Main Dashboard & Exploration
- **Home Dashboard** (`HomeActivity`): Displays personalized welcome banner, quick search bar, and module cards arranged in a **`GridLayout`**:
  - *Report Lost Item*, *Report Found Item*, *Browse Items*, *My Claims*, *Campus Drop Points*, *User Profile*.

### 3. Data Source Integration & Adapters (SQLite Database)
- **SQLite Database** (`LostFoundDbHelper`): Internal relational database managing lost and found records with full CRUD support:
  - **Create**: Add new lost/found item reports via modal dialog.
  - **Read**: Fetch all items, filter by type (*LOST* / *FOUND*), filter by category, and search keyword.
  - **Update**: Edit existing item reports and mark items as *Claimed/Resolved*.
  - **Delete**: Delete records from database with confirmation dialogs.
  - **Pre-populated Seed Data**: Initial seed dataset pre-loaded into SQLite on database creation.
- **Custom Adapter** (`ItemAdapter`): Extends `RecyclerView.Adapter` to render styled item cards ([`item_lost_found.xml`](file:///C:/Users/User/AndroidStudioProjects/CampusLostFound/app/src/main/res/layout/item_lost_found.xml)) with category-specific icon backgrounds, status indicators, and overflow buttons.

### 4. Menus & Interactive Controls
- **Options Menu** ([`options_menu.xml`](file:///C:/Users/User/AndroidStudioProjects/CampusLostFound/app/src/main/res/menu/options_menu.xml)): Integrated into the `MaterialToolbar` with actions:
  - ➕ *Add Item*
  - 🔄 *Refresh Database*
  - 🔍 *Filter Category*
  - 🌓 *Toggle Light/Dark Theme*
  - ℹ️ *About Application*
- **Context Menu** ([`context_menu.xml`](file:///C:/Users/User/AndroidStudioProjects/CampusLostFound/app/src/main/res/menu/context_menu.xml)): Triggered by long-pressing any item card:
  - *View Details*, *Mark as Claimed*, *Edit Report*, *Delete Report*.
- **Popup Menu** ([`popup_menu.xml`](file:///C:/Users/User/AndroidStudioProjects/CampusLostFound/app/src/main/res/menu/popup_menu.xml)): Anchored to the 3-dots overflow button on each item card:
  - *View Details*, *Claim / Resolve*, *Edit Item*, *Delete Item*.

### 5. Navigation Patterns
- **Tab Navigation** (`TabLayout`): Provides quick tab filtering (**ALL ITEMS**, **LOST ITEMS**, **FOUND ITEMS**) on the main Browse screen (`BrowseActivity`).
- **Navigation Drawer** (`DrawerLayout` + `NavigationView`): Drawer menu with header (`nav_header.xml`) and items ([`drawer_menu.xml`](file:///C:/Users/User/AndroidStudioProjects/CampusLostFound/app/src/main/res/menu/drawer_menu.xml)):
  - *Dashboard Home*, *Browse Lost & Found*, *Report Lost Item*, *Report Found Item*, *My Claims*, *Campus Drop Points*, *User Profile*, *Sign Out*.

---

## 🛠️ Tech Stack & Requirements

- **Language**: Java
- **UI & Layouts**: XML (`ConstraintLayout`, `LinearLayout`, `GridLayout`, `DrawerLayout`, `CoordinatorLayout`)
- **Components**: Material 3 (`MaterialToolbar`, `TabLayout`, `RecyclerView`, `NavigationView`, `MaterialCardView`, `FloatingActionButton`, `TextInputLayout`)
- **Database**: SQLite (`SQLiteOpenHelper`)
- **Persistence**: `SharedPreferences`
- **Compatibility**: Android 7.0 (API 24) to Android 15 (API 37)

---

## 📂 Project Directory Structure

```
CampusLostFound/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/eman/campuslostfound/
│   │       │   ├── SplashActivity.java
│   │       │   ├── LoginActivity.java
│   │       │   ├── RegisterActivity.java
│   │       │   ├── ForgotPasswordActivity.java
│   │       │   ├── ResetPasswordActivity.java
│   │       │   ├── HomeActivity.java
│   │       │   ├── BrowseActivity.java
│   │       │   ├── ProfileActivity.java
│   │       │   ├── ItemAdapter.java
│   │       │   ├── ItemModel.java
│   │       │   ├── LostFoundDbHelper.java
│   │       │   └── UserSessionManager.java
│   │       ├── res/
│   │       │   ├── drawable/       # Custom vector icons & background shapes
│   │       │   ├── layout/         # XML UI layout definitions
│   │       │   ├── menu/           # Options, Context, Popup, & Drawer menus
│   │       │   ├── values/         # strings.xml, colors.xml, dimens.xml, themes.xml
│   │       │   └── values-night/   # Night-mode adaptive dark color palette
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚀 How to Run the Application

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/syeda-emanh/campus-lost-found.git
   ```
2. **Open in Android Studio**:
   - Open Android Studio $\rightarrow$ **File** $\rightarrow$ **Open...** $\rightarrow$ Select `CampusLostFound` folder.
3. **Build & Sync**:
   - Wait for Gradle sync to complete automatically.
4. **Run on Emulator / Device**:
   - Select an Android Virtual Device (API 24+) or connect a physical device.
   - Click **Run** (`Shift + F10`).

---

## 📄 License & Credits
Developed as part of the Mobile Application Development Course coursework at Campus.
